package com.minimc.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.minimc.block.Block;
import com.minimc.block.Blocks;
import com.minimc.entity.Animal;
import com.minimc.entity.EntityManager;
import com.minimc.inventory.Inventory;
import com.minimc.inventory.Item;
import com.minimc.inventory.ItemStack;
import com.minimc.inventory.Items;
import com.minimc.player.Player;
import com.minimc.player.PlayerController;
import com.minimc.rendering.TextureAtlasBuilder;
import com.minimc.rendering.WorldRenderer;
import com.minimc.save.SaveManager;
import com.minimc.ui.Hud;
import com.minimc.ui.InventoryUI;
import com.minimc.utils.Vec3f;
import com.minimc.world.Raycaster;
import com.minimc.world.World;

import java.nio.file.Path;

/**
 * The gameplay screen. Orchestrates the world, player, entities, renderer,
 * HUD, input, saving and menu overlays. This is intentionally the only class
 * that wires the major systems together (spec section 6: modular systems,
 * clear integration point).
 */
public class GameScreen extends ScreenAdapter implements InputProcessor {

    private static final float REACH = 5.5f;
    private static final float AUTOSAVE_INTERVAL = 120f;

    private final MiniMinecraftGame game;
    private final World world;
    private final SaveManager saveManager;
    private final Player player = new Player();
    private final PlayerController controller = new PlayerController(player);
    private final EntityManager entities = new EntityManager();
    private final WorldRenderer renderer;
    private final Hud hud;
    private final InventoryUI inventoryUI;
    private final PerspectiveCamera camera;

    private final Vec3f tmpLook = new Vec3f();
    private final Vector3 tmpVec = new Vector3();

    private boolean paused;
    private boolean cursorCaught;
    private boolean wasInventoryOpen;
    private float autosaveTimer = AUTOSAVE_INTERVAL;

    // Block breaking state
    private int breakingX, breakingY, breakingZ;
    private boolean breaking;
    private float breakProgress;
    private int crackStage;

    // Smoke-test state
    private int smokeFrame;
    private boolean initialBuildDone;

    public GameScreen(MiniMinecraftGame game, long seed, String saveName, boolean loading) {
        this.game = game;

        Path saveDir = game.getSavesRoot().resolve(saveName);
        this.saveManager = new SaveManager(game.getSavesRoot(), saveName);

        if (loading) {
            long loadedSeed;
            try {
                loadedSeed = saveManager.loadWorld(player, entities);
            } catch (Exception e) {
                System.err.println("[GameScreen] Save load failed: " + e + ". Starting fresh world.");
                loadedSeed = seed;
                player.setSpawnPoint(256, 80, 256);
                player.respawn();
                entities.getAnimals().clear();
                entities.getDrops().clear();
            }
            this.world = new World(loadedSeed);
        } else {
            this.world = new World(seed);
            findSpawn();
        }

        this.world.setChunkIO(saveManager);
        this.world.setViewDistance(game.getRenderDistance());

        this.renderer = new WorldRenderer();
        this.hud = new Hud();
        this.inventoryUI = new InventoryUI(player);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        this.camera = new PerspectiveCamera(70, w, h);
        this.camera.near = 0.05f;
        this.camera.far = 400f;
        resize((int) w, (int) h);
    }

    private void findSpawn() {
        int cx = 256, cz = 256;
        for (int r = 0; r <= 48; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) {
                        continue;
                    }
                    if (world.getGenerator().heightAt(cx + dx, cz + dz) > World.SEA_LEVEL + 1) {
                        cx += dx;
                        cz += dz;
                        r = 999; // break outer loops
                        break;
                    }
                }
                if (r == 999) {
                    break;
                }
            }
        }
        world.updateStreaming(cx, cz);
        int y = world.findSpawnY(cx, cz);
        player.setSpawnPoint(cx, y, cz);
        player.respawn();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(this);
        updateCursorMode();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void render(float delta) {
        if (delta > 0.05f) {
            delta = 0.05f; // avoid huge physics steps on stutter
        }

        handleTopLevelInput();
        updateCursorMode();

        if (!paused) {
            if (!inventoryUI.isOpen() && !player.dead) {
                controller.update(delta);
            }
            player.update(world, delta);
            entities.update(world, player.pos.x, player.pos.y, player.pos.z,
                    player.inventory, delta);
            world.updateStreaming(player.pos.x, player.pos.z);
            renderer.update(world);
            if (!inventoryUI.isOpen() && !player.dead) {
                updateInteraction(delta);
            } else {
                resetBreaking();
            }
        }

        updateCamera();
        renderer.render(world, camera);
        renderer.renderEntities(entities, camera);
        renderCrack();

        hud.draw(player, renderer.getAtlas());
        inventoryUI.render(hud.getBatch(), hud.getShapes(), hud.getFont(), renderer.getAtlas());
        if (paused) {
            drawPauseMenu();
        }
        if (player.dead) {
            drawDeathScreen();
        }
        if (!initialBuildDone && !renderer.isBuilding()) {
            initialBuildDone = true;
        }
        if (!initialBuildDone) {
            drawCenteredText("Generating world...", 0.85f);
        }

        autosaveTimer -= delta;
        if (autosaveTimer <= 0 && !game.smokeTest) {
            autosaveTimer = AUTOSAVE_INTERVAL;
            saveManager.saveWorld(world, player, entities);
        }

        if (game.smokeTest) {
            runSmokeCheck();
        }
    }

    private void handleTopLevelInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (inventoryUI.isOpen()) {
                inventoryUI.close(this::dropItemsAtPlayer);
            } else if (!paused && !player.dead) {
                inventoryUI.open(InventoryUI.Mode.PLAYER);
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (inventoryUI.isOpen()) {
                inventoryUI.close(this::dropItemsAtPlayer);
            } else {
                paused = !paused;
            }
        }
        if (inventoryUI.isOpen() && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            inventoryUI.handleClick(Input.Buttons.LEFT);
        }
        if (inventoryUI.isOpen() && Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            inventoryUI.handleClick(Input.Buttons.RIGHT);
        }
    }

    private void updateCursorMode() {
        boolean want = !paused && !inventoryUI.isOpen() && !player.dead && !game.smokeTest;
        if (want != cursorCaught) {
            cursorCaught = want;
            Gdx.input.setCursorCatched(cursorCaught);
        }
    }

    private void updateCamera() {
        tmpLook.set(0, 0, 0);
        player.lookVector(tmpLook);
        camera.position.set(player.eyeX(), player.eyeY(), player.eyeZ());
        camera.direction.set(tmpLook.x, tmpLook.y, tmpLook.z);
        camera.up.set(0, 1, 0);
        camera.update();
    }

    // ------------------------------------------------------------ interaction

    private void updateInteraction(float delta) {
        Vec3f look = player.lookVector(tmpLook);
        float eyeX = player.eyeX();
        float eyeY = player.eyeY();
        float eyeZ = player.eyeZ();

        Raycaster.Hit hit = Raycaster.raycast(world, eyeX, eyeY, eyeZ,
                look.x, look.y, look.z, REACH);

        Animal animal = entities.raycastAnimal(eyeX, eyeY, eyeZ,
                look.x, look.y, look.z, REACH);
        float animalDist = animal == null ? Float.MAX_VALUE
                : distanceTo(eyeX, eyeY, eyeZ, animal.pos);

        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (animal != null && (hit == null || animalDist < hit.distance)) {
                if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                    animal.damage(1, player.pos.x, player.pos.z);
                }
                resetBreaking();
            } else if (hit != null) {
                updateBreaking(delta, hit);
            } else {
                resetBreaking();
            }
        } else {
            resetBreaking();
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            handleRightClick(hit);
        }
    }

    private static float distanceTo(float x, float y, float z, Vec3f p) {
        float dx = x - p.x, dy = y - p.y, dz = z - p.z;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private void handleRightClick(Raycaster.Hit hit) {
        ItemStack held = player.inventory.getSelectedStack();
        if (hit != null && world.getBlockId(hit.x, hit.y, hit.z) == Blocks.CRAFTING_TABLE_ID) {
            inventoryUI.open(InventoryUI.Mode.TABLE);
            return;
        }
        if (held == null || held.isEmpty()) {
            return;
        }
        Item item = held.item();
        if (item.food > 0) {
            player.eat(item.food);
            player.inventory.consumeSelected();
            return;
        }
        if (item.blockId < 0 || hit == null) {
            return;
        }
        int tx = hit.x + hit.face.dx;
        int ty = hit.y + hit.face.dy;
        int tz = hit.z + hit.face.dz;
        int existing = world.getBlockId(tx, ty, tz);
        if (existing != Blocks.AIR_ID && existing != Blocks.WATER_ID) {
            return;
        }
        Block placeBlock = Blocks.byId(item.blockId);
        if (placeBlock.solid && intersectsPlayer(tx, ty, tz)) {
            return;
        }
        world.setBlock(tx, ty, tz, item.blockId);
        player.inventory.consumeSelected();
    }

    private boolean intersectsPlayer(int bx, int by, int bz) {
        float minX = bx;
        float maxX = bx + 1;
        float minY = by;
        float maxY = by + 1;
        float minZ = bz;
        float maxZ = bz + 1;
        return maxX > player.pos.x - Player.HALF_WIDTH && minX < player.pos.x + Player.HALF_WIDTH
                && maxY > player.pos.y && minY < player.pos.y + Player.HEIGHT
                && maxZ > player.pos.z - Player.HALF_WIDTH && minZ < player.pos.z + Player.HALF_WIDTH;
    }

    private void updateBreaking(float delta, Raycaster.Hit hit) {
        int id = world.getBlockId(hit.x, hit.y, hit.z);
        Block block = Blocks.byId(id);
        if (block.hardness < 0) {
            resetBreaking();
            return;
        }
        if (!breaking || breakingX != hit.x || breakingY != hit.y || breakingZ != hit.z) {
            breaking = true;
            breakingX = hit.x;
            breakingY = hit.y;
            breakingZ = hit.z;
            breakProgress = 0;
        }
        float speed = breakSpeed(block);
        breakProgress += delta * speed / block.hardness;
        crackStage = Math.min(3, Math.max(0, (int) (breakProgress * 4)));
        if (breakProgress >= 1f) {
            breakBlock(hit);
            resetBreaking();
        }
    }

    private float breakSpeed(Block block) {
        ItemStack held = player.inventory.getSelectedStack();
        if (held == null || held.isEmpty()) {
            return 1f;
        }
        Item item = held.item();
        boolean mineable = block.id == Blocks.STONE_ID
                || block.id == Blocks.COAL_ORE_ID
                || block.id == Blocks.IRON_ORE_ID;
        if (mineable && item.toolType == Item.ToolType.PICKAXE) {
            return item.toolSpeed();
        }
        return 1f;
    }

    private void breakBlock(Raycaster.Hit hit) {
        int id = world.getBlockId(hit.x, hit.y, hit.z);
        Block block = Blocks.byId(id);
        ItemStack held = player.inventory.getSelectedStack();
        int drop = effectiveDrop(block, held);
        world.setBlock(hit.x, hit.y, hit.z, Blocks.AIR_ID);
        if (drop > 0) {
            entities.spawnDrop(drop, 1, hit.x, hit.y, hit.z);
        }
    }

    private int effectiveDrop(Block block, ItemStack held) {
        if (block.dropItemId < 0) {
            return -1;
        }
        Item item = held == null || held.isEmpty() ? null : held.item();
        int tier = item != null ? item.toolTier : 0;
        boolean isPickaxe = item != null && item.toolType == Item.ToolType.PICKAXE;

        if (block.id == Blocks.STONE_ID || block.id == Blocks.COAL_ORE_ID) {
            return (isPickaxe && tier >= 1) ? block.dropItemId : -1;
        }
        if (block.id == Blocks.IRON_ORE_ID) {
            return (isPickaxe && tier >= 2) ? block.dropItemId : -1;
        }
        return block.dropItemId;
    }

    private void resetBreaking() {
        breaking = false;
        breakProgress = 0;
        crackStage = -1;
    }

    private void renderCrack() {
        if (breaking && crackStage >= 0) {
            renderer.renderCrack(breakingX, breakingY, breakingZ, crackStage);
        }
    }

    private void dropItemsAtPlayer(int itemId, int count) {
        entities.spawnDrop(itemId, count, player.pos.x - 0.5f, player.pos.y, player.pos.z - 0.5f);
    }

    // ------------------------------------------------------------ overlays

    private void drawPauseMenu() {
        ShapeRenderer s = hud.getShapes();
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.setColor(0, 0, 0, 0.55f);
        s.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        s.end();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        String[] labels = {"Resume", "Save & Quit"};
        if (drawButtons(s, labels, w / 2f, h / 2f + 60, 220, 40)) {
            return;
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mx = Gdx.input.getX();
            float my = Gdx.graphics.getHeight() - Gdx.input.getY();
            for (int i = 0; i < labels.length; i++) {
                float y = h / 2f + 60 - i * 54;
                if (hitButton(w / 2f - 110, y - 40, 220, 40, mx, my)) {
                    if (i == 0) {
                        paused = false;
                    } else {
                        saveManager.saveWorld(world, player, entities);
                        game.returnToMenu();
                    }
                }
            }
        }
    }

    private void drawDeathScreen() {
        ShapeRenderer s = hud.getShapes();
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.setColor(0.6f, 0.1f, 0.1f, 0.4f);
        s.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        s.end();
        drawCenteredText("YOU DIED", 0.6f);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        String[] labels = {"Respawn", "Quit"};
        if (drawButtons(s, labels, w / 2f, h / 2f - 20, 220, 40)) {
            return;
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            float mx = Gdx.input.getX();
            float my = Gdx.graphics.getHeight() - Gdx.input.getY();
            for (int i = 0; i < labels.length; i++) {
                float y = h / 2f - 20 - i * 54;
                if (hitButton(w / 2f - 110, y - 40, 220, 40, mx, my)) {
                    if (i == 0) {
                        player.respawn();
                    } else {
                        saveManager.saveWorld(world, player, entities);
                        game.returnToMenu();
                    }
                }
            }
        }
    }

    private boolean drawButtons(ShapeRenderer s, String[] labels, float cx, float startY,
                                float bw, float bh) {
        s.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < labels.length; i++) {
            float y = startY - i * 54;
            s.setColor(0.25f, 0.25f, 0.28f, 1f);
            s.rect(cx - bw / 2f, y - bh, bw, bh);
        }
        s.end();

        SpriteBatch b = hud.getBatch();
        BitmapFont f = hud.getFont();
        b.begin();
        f.setColor(Color.WHITE);
        for (int i = 0; i < labels.length; i++) {
            float y = startY - i * 54;
            com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
            layout.setText(f, labels[i]);
            f.draw(b, labels[i], cx - layout.width / 2f, y - bh / 2f + layout.height / 2f);
        }
        b.end();
        return false;
    }

    private static boolean hitButton(float x, float y, float w, float h, float mx, float my) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void drawCenteredText(String text, float alpha) {
        SpriteBatch batch = hud.getBatch();
        BitmapFont font = hud.getFont();
        font.setColor(1, 1, 1, alpha);
        batch.begin();
        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, text);
        font.draw(batch, text,
                Gdx.graphics.getWidth() / 2f - layout.width / 2f,
                Gdx.graphics.getHeight() / 2f + layout.height / 2f);
        batch.end();
        font.setColor(1, 1, 1, 1);
    }

    // ------------------------------------------------------------ smoke test

    private void runSmokeCheck() {
        smokeFrame++;
        if (smokeFrame == 240) {
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
            Gdx.app.log("SMOKE", "SMOKE TEST PASSED " +
                    "fps=" + Gdx.graphics.getFramesPerSecond() +
                    " chunks=" + world.getLoadedChunks().size() +
                    " memMB=" + usedMb);
            Gdx.app.exit();
        }
    }

    // ------------------------------------------------------------ InputProcessor

    @Override
    public boolean keyDown(int keycode) {
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        if (!inventoryUI.isOpen()) {
            player.inventory.setSelected(player.inventory.getSelected() + (amountY > 0 ? 1 : -1));
        }
        return true;
    }

    @Override
    public void dispose() {
        if (!game.smokeTest) {
            saveManager.saveWorld(world, player, entities);
        }
        renderer.dispose();
        hud.dispose();
    }
}
