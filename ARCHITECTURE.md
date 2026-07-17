# Architecture

This document describes the high-level design of Mini Minecraft Demo.

## Design principles

- **Single responsibility**: each package owns one major system (world,
  rendering, player, inventory, ...).
- **Clear interfaces**: systems communicate through small public APIs, not
  by reaching into each other's internals.
- **Minimal dependencies**: core game logic (`world`, `chunk`, `block`,
  `inventory`, `crafting`, `save`) has no dependency on LibGDX and can be
  unit-tested headlessly.
- **Data-driven blocks and items**: numeric ids, registries and plain data
  classes keep the code easy to extend.

## Package overview

```
src/main/java/com/minimc/
├── core/          Application root, screens and main loop wiring
├── world/         Voxel world, chunk streaming, terrain generator, raycaster
├── chunk/         Chunk storage (16 × 16 × 128 byte array)
├── block/         Block types and block registry
├── entity/        Animals and item drops
├── player/        Player state, physics and first-person input
├── inventory/     Items, stacks and inventory
├── crafting/      Recipe matching
├── rendering/     Texture atlas, chunk mesher, world/entity renderer, shaders
├── ui/            Skin factory, HUD, inventory/crafting UI, main menu
├── save/          Binary save format and save listing
├── audio/         Optional music manager
└── utils/         Shared helpers (noise, hash, vectors, physics)
```

## Data flow

```
MainMenuScreen / DesktopLauncher
        │
        ▼
GameScreen  ──owns──►  World, Player, EntityManager, WorldRenderer, HUD
        │
        ├──► World.updateStreaming(px, pz)  ──► loads/generates/saves chunks
        │
        ├──► Player.update()  ──► BlockPhysics.step()
        │
        ├──► EntityManager.update()  ──► Animal AI, item drop magnet/pickup
        │
        ├──► WorldRenderer.update()  ──► rebuilds dirty chunk meshes
        │
        └──► WorldRenderer.render() + HUD.render()
```

## Chunk system

- World size: 512 × 128 × 512 blocks.
- Chunk size: 16 × 16 × 128 blocks → 32 × 32 chunks total.
- Block storage: one byte per block (32 KB per chunk).
- Only chunks around the player are loaded (configurable view distance 2–12).
- Dirty chunks are saved incrementally on unload; untouched chunks regenerate
  deterministically from the seed.

## World generation

All generation is stateless and deterministic:

- Base terrain from 2D FBM simplex noise.
- Lakes from a second 2D noise: depressions below sea level become water.
- Rivers from a noise ridge: terrain is carved toward a river bed.
- Trees are placed on a deterministic 5 × 5 jittered grid.
- Caves are carved with 3D simplex noise below the surface.
- Coal and iron ores use depth-dependent position hashes.

## Rendering

- Procedural texture atlas generated at startup (no external assets).
- Chunk meshes use visible-face culling only.
- Opaque geometry is rendered first, then blended water geometry.
- Entities (animals and item drops) are simple colored/textured box meshes.
- Block breaking shows a staged crack overlay.

## Save format

Binary, chosen over JSON for size and speed:

- `world.dat`: header, seed, player position/health/hunger/inventory, entities.
- `chunks/<cx>_<cz>.dat`: RLE-compressed chunk byte arrays.

Only modified chunks are written. The same format is exercised by the
save/load unit test.

## Threading and memory

- All logic runs on the LibGDX main thread.
- Mesh rebuilds are budgeted per frame to keep frame times stable.
- Memory usage stays well below 4 GB (smoke test uses ~70 MB for the default
  view distance).
