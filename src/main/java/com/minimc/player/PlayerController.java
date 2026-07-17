package com.minimc.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/**
 * First-person input: WASD movement, mouse look, jump, sprint, hotbar
 * selection. Block interaction input is handled by the GameScreen so this
 * class stays focused on movement/camera (spec section 6: single
 * responsibility).
 */
public class PlayerController {

    public static final float WALK_SPEED = 4.3f;
    public static final float SPRINT_SPEED = 5.6f;
    public static final float JUMP_SPEED = 8.5f;
    private static final float MOUSE_SENSITIVITY = 0.15f;

    private final Player player;
    private boolean inputEnabled = true;

    public PlayerController(Player player) {
        this.player = player;
    }

    public void setInputEnabled(boolean inputEnabled) {
        this.inputEnabled = inputEnabled;
    }

    /** Polls input and updates the player's velocity and view angles. */
    public void update(float dt) {
        if (!inputEnabled || player.dead) {
            player.vel.x = 0;
            player.vel.z = 0;
            return;
        }

        // Mouse look.
        float dx = Gdx.input.getDeltaX();
        float dy = Gdx.input.getDeltaY();
        player.yaw += dx * MOUSE_SENSITIVITY;
        player.pitch -= dy * MOUSE_SENSITIVITY;
        player.pitch = Math.max(-89f, Math.min(89f, player.pitch));

        // Movement relative to view yaw.
        float forward = 0;
        float strafe = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) forward += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) forward -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) strafe -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) strafe += 1;

        float speed = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
                ? SPRINT_SPEED : WALK_SPEED;

        double rad = Math.toRadians(player.yaw);
        float fx = (float) -Math.sin(rad);
        float fz = (float) Math.cos(rad);
        float sx = -fz;
        float sz = fx;
        float mx = fx * forward + sx * strafe;
        float mz = fz * forward + sz * strafe;
        float len = (float) Math.sqrt(mx * mx + mz * mz);
        if (len > 0) {
            player.vel.x = mx / len * speed;
            player.vel.z = mz / len * speed;
        } else {
            player.vel.x = 0;
            player.vel.z = 0;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && player.onGround) {
            player.vel.y = JUMP_SPEED;
        }

        // Hotbar selection: number keys + scroll wheel.
        for (int i = 0; i < 9; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                player.inventory.setSelected(i);
            }
        }
        // LibGDX does not expose scroll via polling; GameScreen handles it
        // through an InputProcessor.
    }
}
