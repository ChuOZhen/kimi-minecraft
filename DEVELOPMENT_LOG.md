# Development Log

## 2026-07-17 — Initial implementation

### Environment
- Downloaded Gradle 9.1.0 to `.tools/gradle-9.1.0` (runs on JDK 25).
- Created single-module Gradle + LibGDX 1.14.2 project targeting Java 17
  bytecode.
- Added JVM flag `--enable-native-access=ALL-UNNAMED` for Java 25/LWJGL3
  compatibility.

### Core systems implemented
- **Utils**: seeded Simplex noise (2D/3D), deterministic position hashes,
  axis-aligned physics, 3D vector helper.
- **Blocks & items**: registries with stable ids, block attributes
  (hardness, transparency, light level, drops), item tool tiers and food
  values.
- **Chunks & world**: 16×16×128 chunk storage, chunk streaming with
  load/unload, RLE save codec.
- **World generation**: seed-consistent terrain, rivers, lakes, trees,
  caves, coal/iron ores.
- **Player**: first-person controller, AABB physics, jump/sprint, health,
  hunger, fall damage, starvation, death/respawn.
- **Interaction**: voxel raycast, block breaking with crack stages, block
  placement, tool-effective drops, food eating.
- **Inventory**: 9 hotbar + 27 backpack slots, stacking, add/remove, hotbar
  selection.
- **Crafting**: shaped recipe matcher, 2×2 player grid + 3×3 crafting table,
  recipes for planks, sticks, table, torches, wooden/stone pickaxes.
- **Entities**: cow, pig, sheep, chicken with simple wander AI, collision,
  drops; item drops with player magnet and pickup.
- **Rendering**: procedural texture atlas, visible-face-culled chunk mesher,
  transparent water pass, animal/drop box models, crack overlay, HUD.
- **UI**: programmatic scene2d skin, main menu (new/load/settings/exit),
  inventory/crafting overlay with mouse-driven slot interactions, pause and
  death overlays.
- **Save/load**: binary world.dat + RLE chunk files, player/entity
  serialization, save listing.
- **Audio**: optional music manager stub.
- **Packaging**: shadow JAR + jpackage app-image and Windows installer.

### Testing
- Unit tests: world seed consistency, RLE round-trip, inventory stacking,
  recipe matching, save/load modified block + inventory.
- Smoke test: launches a fixed-seed world, renders 240 frames, reports FPS,
  loaded chunks and memory usage, then exits cleanly.

### Verification
- `compileJava`: SUCCESSFUL
- `test`: 13/13 tests PASSED
- `run -Pargs=--smoke`: SMOKE TEST PASSED (fps≈61, chunks=169, mem≈70 MB)
- `jpackageImage`: SUCCESSFUL
- `jpackageInstaller`: SUCCESSFUL (produced `MiniMinecraftSetup.exe`)

### Notes
- WiX Toolset v3.11 was downloaded to `.tools` so jpackage can produce the
  `.exe` installer on this machine.
- The project contains no binary assets; all textures are generated at
  runtime from code.
