# Targeted four-camera tests

[Back to the 24-run progression](README.md). Each arrow reads control → test. Keep these workloads separate from the outdoor minute.

## Menu backgrounds

![Inventory and dialog results](inventories.png)

| Scene | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
|One inventory|49.4 → 74.6|58.6 → 77.1|
|Two inventories|54.3 → 106.5|60.0 → 108.6|
|Three inventories|55.2 → 186.0|60.4 → 175.5|
|P1 dialog only|56.7 → 76.4|63.7 → 76.0|
|All closed|57.7 → 60.6|65.3 → 64.8|

[Per-view render counts and simulation ticks](menus.csv). Each ten-second phase ran once per configuration. Inventory screens opened for P4, P3 and P2. In both renderers, every world drew on the first frame after closing. A simulated hit restored P3 rendering for all six observed frames. The higher client rate includes reduced background work while the menu stays open. It does not describe four active players walking.

## Enclosed views · validated add-on

![Underground tests](indoor.png)

| Scene | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
|Indoor walk|79.1 → 186.2|92.6 → 235.3|
|Ore|128.6 → 261.5|143.0 → 313.0|
|Tunnel transitions|69.3 → 81.6|77.0 → 91.0|
|Roof opening|216.0 → 268.0|278.1 → 348.2|
|Underwater|80.3 → 145.0|89.3 → 162.9|
|Open pool|114.7 → 113.6|124.0 → 125.8|
|Two enclosed views|88.0 → 111.2|97.2 → 125.4|

[56 individual samples](caves.csv). A control surrounded each pair of experimental runs. Windows lasted 7, 5, 15, 7, 7, 6 and 6 seconds per scene after one second of settling. The mode bundles enclosure detection, filtering of solar and atmospheric effects and suppression of the shadow pass. Both builds used the same instrumented shader. The open pool skipped zero passes and the split test detected two enclosed views. Lighting and caches can change over a run. These figures cannot validate pixel accuracy. The client logged an unresolved BIOME_ICE_CAVES uniform even in regular outdoor controls. Ice cave rendering remains unverified.

Recreate both figures with `python3 scenes.py`. The [playable add-on](../../addons/enclosed-views/README.md) passed a separate manual test under Vulkan via XWayland. Automated world edits and the shader archive are excluded.

## CPU, shadow maps and visibility

| Trial | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
| Fixed → adaptive worker limit |57.93 → 58.03|64.24 → 63.77|
| Independent → shared shadow maps |44.70 → 42.81|54.06 → 50.50|
| EntityCulling off → on |51.73 → 52.99|57.41 → 56.18|

[Per-phase timings](trials.csv). Each CPU launch alternated 30-second blocks in opposite orders, ABBA then BAAB, where A is adaptive. The late figure omits the first block and two seconds after each boundary. Each mode contributes about 84 seconds per backend. The difference stays below half an FPS.

The archived shadow experiment uses stage 6 with either the original Iris build or the terrain-shadows build. Players start together and separate at six-second intervals. The table covers the complete 25 seconds. The numbered groups in the CSV refer to intended route phases. Actual group membership can fluctuate. This test is independent of enclosed-camera suppression.

EntityCulling used a separate 60-second route on the candidate per configuration and backend. Both backends ran the enabled sample before the disabled one. Cache order and scene variation can affect these single samples. EntityCulling remains disabled in the playable build.
