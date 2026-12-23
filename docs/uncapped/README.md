# Four cameras with the frame limit removed

[Playable enclosed views](../../addons/enclosed-views/README.md) passed manual validation after this benchmark. The following measurements remain the original instrumented results.

**Read every pair as OpenGL / Vulkan.** The client used SDL x11 through XWayland for OpenGL and native SDL Wayland for Vulkan. The figures compare the complete display paths a player can use on this machine. They do not isolate graphics APIs from the window system.

## Joins

![FPS during each player join](joins.png)

Average FPS during each join, including profile selection. Higher is better.

|Stage|P1|P2|P3|P4|
|---|---:|---:|---:|---:|
|1 · Iris baseline|54.21 / 36.99|29.34 / 34.84|7.08 / 9.95|4.44 / 6.41|
|2 · Scoped reloads + CPU limits|52.82 / 21.12|48.51 / 42.96|36.76 / 35.52|28.41 / 25.66|
|3 · Progressive terrain|51.2 / 45.97|48.38 / 83.53|34.29 / 60.7|20.02 / 44.49|
|4 · Weighted queues|32.47 / 58.22|41.77 / 49.51|27.9 / 31.64|25.36 / 30.13|
|5 · Guest preparation|55.86 / 60.44|41.72 / 72.97|30.12 / 51.59|27.74 / 42.92|
|6 · Shared meshes|59.34 / 51.61|51.95 / 47.77|35.95 / 29.58|33.93 / 26.86|
|7 · Faster cache checks|58.35 / 60.74|49.05 / 74.06|30.2 / 44.54|31.61 / 40.24|
|8 · Adaptive CPU budget|55.86 / 57.2|54.44 / 79.82|41.33 / 49.32|34.62 / 45.27|
|9 · Staged shader setup|64.83 / 29.98|72.05 / 57.99|46.46 / 43.51|39.8 / 39.61|
|10 · Shared textures|39.88 / 52.34|64.65 / 62.32|45.95 / 47.36|40.72 / 43.66|
|11 · Binding reuse|31.1 / 75.19|51.8 / 76.47|39.46 / 54.67|33.24 / 45.85|
|12 · RC with menus closed|56.21 / 70.85|54.21 / 63.47|38.98 / 47.7|33.53 / 43.98|

## Four moving players

![Walking and slow frames](walk.png)

All four cameras moved simultaneously. Lower P99 and fewer frames longer than 50 ms indicate smoother movement. P99 is the 99th percentile of the interval between consecutive client frames.

|Stage|Mean FPS|Final 30 s|P99 ms|Frames > 50 ms|
|---|---:|---:|---:|---:|
|1 · Iris baseline|49.5 / 58.87|55.29 / 63.95|39.27 / 35.03|23 / 14|
|2 · Scoped reloads + CPU limits|52.61 / 56.51|56.04 / 60.84|40.48 / 39.68|5 / 10|
|3 · Progressive terrain|50.89 / 62.75|54.5 / 65.52|41.96 / 26.1|9 / 4|
|4 · Weighted queues|53.13 / 57.65|58.07 / 62.51|43.26 / 36.79|9 / 1|
|5 · Guest preparation|51.44 / 62.88|56.0 / 65.67|48.03 / 25.97|22 / 0|
|6 · Shared meshes|55.58 / 58.65|58.07 / 62.43|33.53 / 35.7|1 / 3|
|7 · Faster cache checks|54.13 / 62.49|57.31 / 64.9|34.82 / 26.45|1 / 0|
|8 · Adaptive CPU budget|51.38 / 62.73|56.37 / 65.62|34.43 / 29.4|0 / 0|
|9 · Staged shader setup|55.9 / 60.36|59.15 / 64.38|30.48 / 29.99|0 / 0|
|10 · Shared textures|54.65 / 60.26|57.31 / 64.65|30.0 / 30.57|0 / 1|
|11 · Binding reuse|49.37 / 64.06|55.79 / 66.58|35.57 / 25.83|0 / 0|
|12 · RC with menus closed|51.31 / 61.09|57.25 / 64.55|36.37 / 29.21|2 / 0|

## How to read the measurements

- One fresh launch per build and backend on Batocera, RX 9070 XT, Minecraft 26.3, Iris 1.12.3, Sodium 0.9.4 and Complementary Unbound 5.10.1 HIGH. Fullscreen, 32 chunks for render and simulation, VSync off, unlimited setting (260). The first backend alternated by stage. The first accepted Vulkan run had an explicit Wayland session hint. Subsequent runs used the compositor socket and display environment without an explicit session type.
- Rebuilt combinations follow the [historical stages](../progression/README.md). Stages 1–11 use the archived builds. Stage 12 uses the release candidate with its menus closed. Consult [measurements.csv](measurements.csv) for actual SDL drivers, P95, P99, worst frame, distance, GPU utilization and VRAM.
- Each launch used a new disposable copy of Test. P1 covers about eight seconds and each guest about nine. Walking began nine seconds after setting up the same four dry routes. Frame count divided by elapsed time includes stalls and terrain loading. The last 30 seconds give a second view of steady movement. Device-wide GPU and memory readings were sampled about four times per second.
- The first requested OpenGL run fell back to Vulkan on X11. It was rejected before analysis. Each retained run had to match both the actual backend and SDL driver in its log. Peak HUD samples above 60 verify headroom in parts of a run. Sustained performance with four views can still be lower.
- World time, compilation, caching and scheduling can vary. A single pass cannot establish the effect of small changes. Preserve earlier capped and X11 trials as historical controls. Do not mix them into these tables.

Run `python3 chart.py` here with Matplotlib to regenerate the charts. No game files, player profiles or world data are included.

## Provenance and targeted work

[Targeted trials](targeted.md) · [42 build combinations](builds.csv) · [Input SHA-256 values](inputs.sha256)

Names in the build manifest refer to local file stems. The 24 primary launches used the same route instrument. Eighteen additional client launches tested menus, underground work, CPU policies, shadow sharing and EntityCulling. A rejected OpenGL request that ran Vulkan on X11 is excluded. Its replacement used OpenGL 4.6. A helper import failed on the initial Vulkan control, so that client was closed manually after WALK_FINISH. Its full timed sample and route checks passed.

No automatic choice of graphics API was changed on the player's installation. These are isolated runs, with a launcher validation gap when the requested graphics backend fails to initialize. The experiment cannot determine whether the session hint alone caused the fallback. The game reported an unresolved ice cave uniform even on the reference path.
