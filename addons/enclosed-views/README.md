# Enclosed views · 0.1.0

This optional Fabric add-on passed a local play test on Batocera. It runs with the Lab 3 setup, Minecraft 26.3, CouchcraftOmegaIris 0.2.0+lab.3, Iris 1.12.3 lab.2, Sodium 0.9.4 lab.2 and Complementary Unbound 5.10.1 HIGH. The test log recorded Vulkan on XWayland after OpenGL initialization failed. The earlier automated tests used native Vulkan on Wayland and OpenGL via XWayland.

## Install after the first launch

1. Close the game. Keep the original shader archive and back up your settings.
2. Run `python3 /path/to/create_pack.py` from the directory containing `game/`. It verifies the original Complementary archive and creates `game/shaderpacks/Cave-TEST.zip` locally. Keep this exact filename. A different name disables the optimization.
3. Copy `cave-preview.jar` into `game/mods/` once. Select **Cave-TEST.zip** in the Iris shader menu and apply it.
4. To revert, select the original shader. To uninstall, close the game and move the add-on JAR and generated pack outside the game directory.

The original pack is never overwritten. This variant stays pinned to 5.10.1 when the launcher updates the original. Switch back to the original before testing other pack versions. Neither Minecraft nor the shader archive is distributed here.

## Rendering

Each of the four cameras checks reachable space in the Overworld. A visible skylight path, missing chunk, uncertain origin, 16-block boundary or exhausted 4,096-cell queue keeps normal rendering. Camera block changes, level changes and nearby block updates invalidate the cached decision. A stationary camera checks at least every 150 ms while rendering.

Enclosed cameras skip selected sky effects, solar shadow sampling and shadow-map rendering. Surface cameras retain their own shadows. This differs from sharing shadow maps between players, which slowed down the test route. The add-on does not control players, edit blocks, change weather or switch game modes.

The [scene measurements](../../docs/uncapped/targeted.md) use a separate instrumented build. Manual validation checked playability. The pack still reports an unresolved ice cave uniform. Other packs, ice caves and all possible lighting transitions have not been exhaustively checked.

## Rebuild

Run `bash /path/to/addons/enclosed-views/build.sh` from the completed Bato Minecraft Lab 3 build directory. It compiles the add-on and runs ten isolated detector tests. Only production classes and Fabric metadata enter `out/cave-preview.jar`.
