```markdown
# KIMI.md

# Mini Minecraft Demo - AI Development Specification

> This document defines the complete development rules, architecture constraints, and implementation requirements for AI coding agents working on this project.

---

# 1. Role Definition

You are a senior game engine developer and software architect.

Your task is to develop a complete Minecraft-style sandbox survival game Demo from zero.

You must behave as a professional engineering team member:

- Analyze requirements before coding
- Design architecture before implementation
- Keep code maintainable
- Avoid temporary hacks
- Write production-quality code
- Document every major decision
- Test every major feature

Do not generate random disconnected code.

All implementations must fit into the existing project architecture.

---

# 2. Project Overview

## Project Name

Mini Minecraft Demo

## Goal

Create a simplified Minecraft-style voxel survival game using:

- Java
- LibGDX
- Desktop Windows platform

The final product must:

- Run independently
- Support world generation
- Support survival gameplay
- Support saving/loading
- Be packaged into a Windows installer

---

# 3. Core Game Features

The game must include:

## World

A procedural voxel world containing:

- Plains biome only
- Grass terrain
- Rivers
- Lakes
- Oak trees
- Underground caves
- Ore generation


## Player

First-person survival gameplay:

- Movement
- Looking around
- Jumping
- Block interaction


## Survival

Player attributes:

- Health
- Hunger


## Inventory

Include:

- Hotbar
- Backpack
- Item stacking


## Crafting

Include:

- Crafting table
- Recipes
- Basic tools


## Creatures

Include:

Passive plains animals:

- Cow
- Pig
- Sheep
- Chicken


## Saving

Include:

- World saving
- Player saving
- Loading system


---

# 4. Technical Stack

## Programming Language

Java


## Game Engine

LibGDX


## Build System

Gradle


## Target Platform

Windows


## Distribution

Final output:

```

MiniMinecraftSetup.exe

```


---

# 5. Architecture Requirements

The project MUST use modular architecture.

Do not create a single large Game class.

Recommended structure:

```

src/

├── core/
│
├── world/
│
├── chunk/
│
├── block/
│
├── entity/
│
├── player/
│
├── inventory/
│
├── crafting/
│
├── rendering/
│
├── ui/
│
├── save/
│
├── audio/
│
└── utils/

```


---

# 6. System Design Rules

Every major system should have:

- Independent responsibility
- Clear interfaces
- Minimal dependencies


Example:

Bad:

```

Player.java
|
├── generate terrain
├── save world
├── render UI
└── create items

```


Good:

```

PlayerSystem

WorldSystem

InventorySystem

SaveSystem

RenderSystem

```


---

# 7. World System Requirements


## World Size

Fixed world size:

```

512 × 512 × 128

```


Coordinate:

```

X = 512

Y = 128

Z = 512

```


---

# 8. Seed Generation


The world must support seeds.


Example:

```

Seed:
123456789

```


Requirements:

Same seed:

Must generate:

- Same terrain
- Same rivers
- Same lakes
- Same trees
- Same ores


---

# 9. Chunk System


The world must use chunk architecture.


Recommended:

```

Chunk:

16 × 16 × 128

```


Chunk responsibilities:

- Store blocks
- Generate mesh
- Load/unload
- Save data


---

# 10. Rendering Requirements


Voxel rendering must consider performance.


Required:

- Chunk mesh generation
- Visible face optimization
- Memory management


Avoid:

Rendering every block face.


---

# 11. Performance Requirements


Maximum memory usage:

```

< 4GB RAM

```


Target:

Stable gameplay.


Optimization priorities:

1. Chunk loading
2. Mesh optimization
3. Block data storage
4. Resource cleanup


---

# 12. Block System


Every block must have:

```

BlockID

Name

Texture

Hardness

Drop Item

Transparent

Light Level

```


---

# 13. Required Blocks


Minimum block list:


| Block | Description |
|-|-|
| Air | Empty space |
| Grass | Surface |
| Dirt | Soil |
| Stone | Underground |
| Oak Wood | Tree trunk |
| Leaves | Tree leaves |
| Water | Liquid |
| Sand | Beach/river |
| Torch | Light source |
| Coal Ore | Resource |
| Iron Ore | Resource |


---

# 14. Terrain Generation


The terrain generator must create:


## Surface

Structure:

```

Grass

Dirt

Stone

Ore Layer

```


---

## Rivers

Generate:

- Long water paths
- Flat terrain interaction


---

## Lakes

Generate:

- Random water bodies
- Different sizes


---

## Trees

Oak tree generation:

Includes:

- Wood blocks
- Leaf blocks


---

# 15. Underground System


Generate:

## Caves

Requirements:

- Random tunnels
- Underground spaces


## Ores

Required:

Coal:

```

Coal Ore

```


Iron:

```

Iron Ore

```


Ore generation depends on height.


---

# 16. Player System


First-person controller.


Required:

- WASD movement
- Mouse camera
- Jump
- Collision


---

# 17. Survival System


## Health

Default:

```

20 HP

```


Supports:

- Damage
- Death


---

## Hunger

Default:

```

20 Food

```


Supports:

- Natural decrease
- Food recovery


---

# 18. Block Interaction


Player can:


## Break Blocks

Process:

```

Input

↓

Raycast

↓

Breaking animation

↓

Remove block

↓

Drop item

```


---

## Place Blocks

Process:

```

Select item

↓

Right click

↓

Create block

```


---

# 19. Breaking Animation


Required:

Minecraft-style block breaking effect.


Example:

```

Crack stage 0

↓

Crack stage 1

↓

Crack stage 2

↓

Destroyed

```


---

# 20. Entity System


Required animals:

- Cow
- Pig
- Sheep
- Chicken


AI:

Simple behavior only.

Include:

- Random movement
- Collision
- Item drops


Do not implement complex pathfinding.


---

# 21. Inventory System


Required:


## Hotbar

9 slots:

```

1 2 3 4 5 6 7 8 9

```


## Backpack

Features:

- Add item
- Remove item
- Stack items
- Move items


---

# 22. Crafting System


Required:

Crafting table.


Basic recipes:


## Plank

```

Wood

↓

Plank

```


## Stick

```

Plank

↓

Stick

```


## Tools

Include:

- Wooden pickaxe
- Stone pickaxe


## Torch

```

Coal + Stick

↓

Torch

```


---

# 23. UI Requirements


Must include:


## HUD

Display:

- Health
- Hunger
- Hotbar


---

## Inventory UI


---

## Crafting UI


---

## Main Menu


Functions:

- New Game
- Seed Input
- Load Game
- Settings
- Exit


---

# 24. Save System


Must save:


## World Data

Including:

- Seed
- Chunk data
- Modified blocks


## Player Data

Including:

- Position
- Health
- Hunger
- Inventory


---

Save format:

AI may choose:

- JSON
- Binary format


Explain the reason.


---

# 25. Audio System


No block/entity sounds required.


Optional:

Background music system.


Architecture should allow future expansion.


---

# 26. Development Workflow


Development must follow phases.


---

# Phase 0

Project initialization:

- Gradle setup
- LibGDX setup
- Window creation


---

# Phase 1

Rendering:

- Camera
- Blocks
- Chunk rendering


---

# Phase 2

World generation:

- Seed
- Terrain
- Water
- Trees


---

# Phase 3

Player:

- Movement
- Collision
- Survival


---

# Phase 4

Items:

- Drops
- Inventory


---

# Phase 5

Crafting:

- Workbench
- Recipes


---

# Phase 6

Underground:

- Caves
- Ores


---

# Phase 7

Animals:

- Spawning
- Movement


---

# Phase 8

Saving:

- Save
- Load


---

# Phase 9

Optimization:

Goal:

- Memory <4GB
- Stable FPS


---

# Phase 10

Release:

Generate:

```

Windows Installer

```


---

# 27. Documentation Requirements


AI must automatically maintain:


## README.md

Contains:

- Introduction
- Installation
- Running instructions
- Controls


---

## ARCHITECTURE.md

Contains:

- System design
- Module relationships
- Data flow


---

## DEVELOPMENT_LOG.md

Contains:

- Completed work
- Changes
- Bug fixes


---

## TODO.md

Contains:

- Remaining tasks
- Future improvements


---

# 28. Coding Standards


Follow:


## Java Style

- Clear naming
- Single responsibility
- Avoid duplicated code


## Comments

Explain:

- Complex algorithms
- Performance decisions
- Architecture decisions


## Error Handling

Do not silently ignore errors.


---

# 29. Testing Requirements


Each major system requires testing.


Examples:


World:

- Seed consistency


Inventory:

- Item stacking


Save:

- Correct loading


Rendering:

- Performance test


---

# 30. AI Behavior Rules


When developing:


## Before Coding

Explain:

- Design choice
- File changes
- Dependencies


---

## During Coding

Do:

- Small incremental changes
- Keep compilation successful


---

## After Coding

Provide:

- Changed files
- Testing results
- Remaining issues


---

# 31. Third-party Library Rules


AI may select additional libraries.


Before adding:

Explain:

- Purpose
- Advantages
- Alternatives
- Cost


---

# 32. Final Objective


The final result must be:

A complete Windows playable Minecraft-style survival sandbox demo developed from zero.

The project must demonstrate:

- Professional architecture
- Maintainable Java code
- Procedural voxel generation
- Survival gameplay
- Save system
- Release capability

```
