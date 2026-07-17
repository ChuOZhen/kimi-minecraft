package com.minimc.save;

import com.minimc.entity.EntityManager;
import com.minimc.inventory.Inventory;
import com.minimc.inventory.ItemStack;
import com.minimc.player.Player;
import com.minimc.world.World;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Save system (spec section 24).
 *
 * Format decision: binary, not JSON. Chunk data is tens of megabytes of byte
 * values; JSON would inflate it ~4x and require slow text parsing. Instead:
 * - world.dat: small binary header (seed, player, entities) via Data*Stream
 * - chunks/&lt;cx&gt;_&lt;cz&gt;.dat: RLE-compressed chunk bytes, written
 *   incrementally whenever a modified chunk unloads
 *
 * Only modified chunks are ever written; everything else regenerates
 * deterministically from the seed.
 */
public class SaveManager implements World.ChunkIO {

    private static final int MAGIC = 0x4D4D4331; // "MMC1"
    private static final int VERSION = 1;

    private final Path saveDir;
    private final Path chunksDir;

    public SaveManager(Path savesRoot, String saveName) {
        this.saveDir = savesRoot.resolve(saveName);
        this.chunksDir = saveDir.resolve("chunks");
    }

    public Path getSaveDir() {
        return saveDir;
    }

    // ------------------------------------------------------------ ChunkIO

    @Override
    public byte[] loadChunk(int cx, int cz) {
        Path file = chunksDir.resolve(cx + "_" + cz + ".dat");
        if (!Files.exists(file)) {
            return null;
        }
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            System.err.println("[SaveManager] Failed to read chunk " + file + ": " + e);
            return null;
        }
    }

    @Override
    public void saveChunk(int cx, int cz, byte[] rleData) {
        try {
            Files.createDirectories(chunksDir);
            Path file = chunksDir.resolve(cx + "_" + cz + ".dat");
            // Write-then-move keeps saves consistent after a crash mid-write.
            Path tmp = chunksDir.resolve(cx + "_" + cz + ".tmp");
            Files.write(tmp, rleData);
            Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // Never silently ignore persistence errors (spec section 28).
            System.err.println("[SaveManager] Failed to save chunk " + cx + "," + cz + ": " + e);
        }
    }

    // --------------------------------------------------------- world state

    /** Persists world meta (seed), player state, inventory and entities. */
    public void saveWorld(World world, Player player, EntityManager entities) {
        world.saveAllModified();
        try {
            Files.createDirectories(saveDir);
            Path tmp = saveDir.resolve("world.tmp");
            try (OutputStream fos = Files.newOutputStream(tmp);
                 DataOutputStream out = new DataOutputStream(fos)) {
                out.writeInt(MAGIC);
                out.writeInt(VERSION);
                out.writeLong(world.getSeed());
                // Player
                out.writeFloat(player.pos.x);
                out.writeFloat(player.pos.y);
                out.writeFloat(player.pos.z);
                out.writeFloat(player.yaw);
                out.writeFloat(player.pitch);
                out.writeInt(player.health);
                out.writeInt(player.hunger);
                out.writeInt(player.inventory.getSelected());
                Inventory inv = player.inventory;
                for (int i = 0; i < Inventory.SIZE; i++) {
                    ItemStack s = inv.get(i);
                    if (s == null || s.isEmpty()) {
                        out.writeInt(-1);
                        out.writeInt(0);
                    } else {
                        out.writeInt(s.itemId);
                        out.writeInt(s.count);
                    }
                }
                entities.writeTo(out);
            }
            Files.move(tmp, saveDir.resolve("world.dat"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[SaveManager] Failed to save world: " + e);
        }
    }

    /** Loads player state and entities. @return the world's seed. */
    public long loadWorld(Player player, EntityManager entities) throws IOException {
        Path file = saveDir.resolve("world.dat");
        try (InputStream fis = Files.newInputStream(file);
             DataInputStream in = new DataInputStream(fis)) {
            if (in.readInt() != MAGIC) {
                throw new IOException("Not a Mini Minecraft save: " + file);
            }
            int version = in.readInt();
            if (version != VERSION) {
                throw new IOException("Unsupported save version " + version);
            }
            long seed = in.readLong();
            player.pos.set(in.readFloat(), in.readFloat(), in.readFloat());
            player.yaw = in.readFloat();
            player.pitch = in.readFloat();
            player.health = in.readInt();
            player.hunger = in.readInt();
            player.inventory.setSelected(in.readInt());
            for (int i = 0; i < Inventory.SIZE; i++) {
                int id = in.readInt();
                int count = in.readInt();
                player.inventory.set(i, id >= 0 ? new ItemStack(id, count) : null);
            }
            entities.readFrom(in);
            return seed;
        }
    }

    public boolean hasWorldFile() {
        return Files.exists(saveDir.resolve("world.dat"));
    }

    // ------------------------------------------------------------ listing

    /** Lists all saves under the root, newest first. */
    public static List<SaveInfo> listSaves(Path savesRoot) {
        List<SaveInfo> result = new ArrayList<>();
        if (!Files.isDirectory(savesRoot)) {
            return result;
        }
        try (Stream<Path> stream = Files.list(savesRoot)) {
            for (Path dir : (Iterable<Path>) stream::iterator) {
                Path worldFile = dir.resolve("world.dat");
                if (!Files.exists(worldFile)) {
                    continue;
                }
                long seed = 0;
                long modified = 0;
                try (InputStream fis = Files.newInputStream(worldFile);
                     DataInputStream in = new DataInputStream(fis)) {
                    if (in.readInt() == MAGIC) {
                        in.readInt(); // version
                        seed = in.readLong();
                    }
                    modified = Files.getLastModifiedTime(worldFile).toMillis();
                } catch (IOException e) {
                    System.err.println("[SaveManager] Corrupt save " + dir + ": " + e);
                    continue;
                }
                result.add(new SaveInfo(dir.getFileName().toString(), seed, modified));
            }
        } catch (IOException e) {
            System.err.println("[SaveManager] Failed to list saves: " + e);
        }
        result.sort(Comparator.comparingLong((SaveInfo s) -> s.lastModified).reversed());
        return result;
    }
}
