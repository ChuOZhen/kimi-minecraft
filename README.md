# Mini Minecraft Demo

A simplified Minecraft-style voxel survival sandbox for Windows, built from
zero with **Java**, **LibGDX** and **Gradle**.

> This project is a playable demo implementing the requirements of `kimi.md`:
> procedural world generation, first-person movement, block interaction,
> inventory, crafting, passive animals, save/load and a Windows installer.

## Features

- **Procedural voxel world** (512 × 128 × 512) with seed-based generation
- Plains biome: grass, dirt, stone, sand, water, oak trees, rivers, lakes
- Underground caves, coal ore and iron ore
- First-person player with WASD movement, mouse look, jumping, sprinting and collision
- Block breaking with Minecraft-style crack stages, block placing and item drops
- Survival: health (20 HP), hunger (20 food), fall damage and starvation
- 9-slot hotbar + 27-slot backpack with item stacking
- Crafting: 2×2 player grid and 3×3 crafting table
- Recipes: planks, sticks, crafting table, torches, wooden pickaxe, stone pickaxe
- Passive animals: cow, pig, sheep, chicken
- Save/load: world seed, modified chunks, player state, inventory and entities
- Main menu: New Game, Load Game, Settings, Exit
- HUD: crosshair, health hearts, hunger icons, hotbar
- Packaged Windows installer: `build/installer/MiniMinecraftSetup.exe`

## Requirements

- Windows 10/11
- Java 17 or newer (the build uses JDK 25 if present and compiles to Java 17 bytecode)

## Running from source

A standard Gradle wrapper and a local Gradle copy are both included, so you
do not need a system Gradle installation.

```powershell
# Run the game (wrapper will download Gradle once)
.\gradlew.bat run

# Or use the bundled Gradle directly
.tools\gradle-9.1.0\bin\gradle.bat run

# Run the headless smoke test (creates a world, renders frames, exits)
.\gradlew.bat run -Pargs=--smoke

# Run unit tests
.\gradlew.bat test
```

## Controls

| Action              | Input                                   |
|---------------------|-----------------------------------------|
| Move                | WASD                                    |
| Look                | Mouse                                   |
| Jump                | Space                                   |
| Sprint              | Left Shift                              |
| Break block         | Left mouse button (hold)                |
| Place / use / eat   | Right mouse button                      |
| Select hotbar slot  | 1-9 keys or scroll wheel                |
| Open inventory      | E                                       |
| Pause / menu        | Esc                                     |

To use the crafting table, place it in the world, look at it and right-click.

## Building the Windows installer

```powershell
# Put WiX v3 binaries on PATH (only needed for the .exe installer).
$env:PATH = "$PWD\.tools;$env:PATH"

# Build the installer
.\gradlew.bat jpackageInstaller
```

The installer is produced at:

```
build/installer/MiniMinecraftSetup.exe
```

An app-image (runnable folder with `MiniMinecraftDemo.exe`) is also built:

```
build/jpackage/MiniMinecraftDemo/MiniMinecraftDemo.exe
```

## Project documentation

- `ARCHITECTURE.md` — system design, module relationships and data flow
- `DEVELOPMENT_LOG.md` — completed work, changes and bug fixes
- `TODO.md` — remaining tasks and future improvements
- `kimi.md` — original AI development specification
