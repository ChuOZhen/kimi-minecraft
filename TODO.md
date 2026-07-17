# TODO / Future Improvements

This demo fulfills the `kimi.md` specification. The items below are optional
next steps that would push it closer to a full game.

## Short-term polish

- [ ] Add block/entity sound effects (placeholders already supported by the
      audio manager architecture).
- [ ] Add walking bob, view sway and a simple hand/item model in first person.
- [ ] Show block-breaking progress indicator as a small bar/crosshair change.
- [ ] Save settings (render distance, volume) automatically and surface them
      in the pause menu.
- [ ] Add a death inventory drop / keep-inventory option.

## Medium-term gameplay

- [ ] More biomes (forest, desert, mountains) with distinct surface blocks.
- [ ] Crafting recipes: furnace, swords, axes, shovels, armor, chests, doors.
- [ ] Furnace smelting (iron ore → iron ingots, food → cooked food).
- [ ] Day/night cycle and hostile mobs (zombies, skeletons, spiders).
- [ ] Block lighting engine (torch light affects neighboring blocks).
- [ ] Swimming / drowning mechanics.
- [ ] Sprint-jump and hunger cost for sprinting.

## Technical improvements

- [ ] Greedy meshing or face merging to reduce vertex count further.
- [ ] Multithreaded chunk generation/meshing on a background thread.
- [ ] Frustum/occlusion culling refinements.
- [ ] Region-based chunk files instead of one file per chunk.
- [ ] Cross-platform macOS/Linux launchers (LWJGL3 already supports them).
- [ ] Code-sign the Windows installer for distribution.
