<p align="center">
  <img src="docs/assets/iris/logo.png" width="112" alt="CouchcraftOmegaIris" />
</p>

<h1 align="center">CouchcraftOmegaIris</h1>

<p align="center"><strong>A fork of <a href="https://github.com/Vasissualiyp/CouchcraftOmega">Couchcraft Omega</a> with Iris shaders for Minecraft Java. One game, one window, up to four players.</strong></p>

<p align="center">
  <a href="https://github.com/Darknior/CouchcraftOmegaIris/releases/latest">
    <img src="https://img.shields.io/badge/Download-Mod_jar-FFC400?style=for-the-badge&logo=github&logoColor=white&labelColor=111111" alt="Download the mod" />
  </a>
  <img src="https://img.shields.io/badge/Minecraft-26.3-16A05A?style=for-the-badge&labelColor=111111" alt="Minecraft 26.3" />
  <a href="https://fabricmc.net/use/"><img src="https://img.shields.io/badge/Fabric_Loader-0.19.5+-DBD0B4?style=for-the-badge&labelColor=111111" alt="Fabric Loader 0.19.5 or newer" /></a>
  <a href="https://github.com/zortos293/Couchcraft"><img src="https://img.shields.io/badge/Based_on-Couchcraft-FFFFFF?style=for-the-badge&logo=github&labelColor=111111" alt="Based on Couchcraft" /></a>
</p>

<p align="center">
  <a href="https://github.com/Darknior/CouchcraftOmegaIris/releases"><img src="https://img.shields.io/github/downloads/Darknior/CouchcraftOmegaIris/total?style=for-the-badge&label=Downloads&cacheSeconds=300&color=FFC400&labelColor=111111" alt="Total downloads" /></a>
  <a href="https://github.com/Darknior/CouchcraftOmegaIris/stargazers"><img src="https://img.shields.io/github/stars/Darknior/CouchcraftOmegaIris?style=for-the-badge&label=Stars&cacheSeconds=300&color=2F5BFF&labelColor=111111" alt="GitHub stars" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-E5372B?style=for-the-badge&labelColor=111111" alt="MIT license" /></a>
</p>

<p align="center">
<a href="#project-history">Project history</a> · <a href="#graphics-settings">Graphics settings</a> · <a href="#performance">Performance</a> · <a href="#shadow-experiment">Shadow experiment</a> · <a href="#build-notes">Build notes</a>
</p>

![Four players looking across the same lake with Complementary Unbound enabled](docs/assets/iris/four-players.png)

**Our goal is smooth four-player split screen with long views and high-quality shaders.** On our 1080p test system, four players walking for two minutes averaged [59.35 FPS](#performance) with Complementary Unbound on High.

> [!NOTE]
> **One world, one window, up to four local players.** Each player has their own camera, inventory, HUD and saved field of view. You can look across the lake while a friend explores a cave. Both views use the same shader settings.

> [!IMPORTANT]
> **Use the [matching pair of mods](#download).** We tested Minecraft Java **26.3** on Fabric Loader **0.20.1** with our Iris **1.12.3** build, modified Sodium **0.9.4** and Complementary Unbound **5.10.1**. Remove the original Couchcraft or Omega JAR before installing this fork.

> [!WARNING]
> **Four cameras still cost more than one.** Frame rates can dip as players join or explore new terrain. If movement stays uneven, lower the render distance or shader preset. We keep shadows separate because [sharing them reduced performance](#shadow-experiment) in our tests.

> [!NOTE]
> **Built on [Couchcraft](https://github.com/zortos293/Couchcraft) and [Couchcraft Omega](https://github.com/Vasissualiyp/CouchcraftOmega).** Zortos built the local multiplayer foundation. Vasissualiyp added experimental Sodium support. Our fork builds on both projects to bring Iris shaders to each view.

## What's different in CouchcraftOmegaIris

- **Independent shader history.** Iris remembers previous frames for each camera so turning one player's view does not feed that image into another player's effects.
- **Smoother joins.** New views load nearby terrain first, then expand to the selected distance. Iris prepares the next view when the active players have settled.
- **Shared work where it helps.** Sodium prioritizes the views with pending chunks. Our optional terrain patch can reuse matching geometry while each camera keeps its own transparency order.
- **A quieter HUD.** Press F3 once for compact performance stats, twice for full debug information and again to hide it. Full details appear on player one by default.

<p align="center">
  <a href="https://www.youtube.com/watch?v=0QxKSjfyBRs">
    <img src="https://i.ytimg.com/vi/0QxKSjfyBRs/hqdefault.jpg" width="480" alt="Watch The subjectively perfect shader pack by EminGT on YouTube" />
  </a><br />
  <a href="https://www.youtube.com/watch?v=0QxKSjfyBRs"><strong>▶ The subjectively perfect shader pack</strong></a> · EminGT on YouTube
</p>

## Download

Lab 0.3.0 pairs [Couchcraft Omega 0.2.0+lab.3](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.3.0) with [Iris 1.12.3+mc26.3.lab.2](https://github.com/Darknior/Iris/releases/tag/lab-v0.2.0). Back up your mods and replace both JARs together. Keep a single copy of each. See the [integration notes](https://github.com/Darknior/Bato-Minecraft/blob/v0.2.0/docs/upstream.md) for the Sodium 0.9.4 changes used in testing.

## Play

Open a world, press SELECT to assign the first controller and START on each additional controller to join. Enable Complementary Unbound 5.10.1 in the Iris shader menu to match the screenshots.

## Project history

1. **[Couchcraft](https://github.com/zortos293/Couchcraft)** by Zortos brought controller-first local split screen to Minecraft Java. Up to four players share one process and one window.
2. **[Couchcraft Omega](https://github.com/Vasissualiyp/CouchcraftOmega)** by Vasissualiyp added experimental [Sodium](https://github.com/CaffeineMC/sodium) support. We started from [Omega 0.2.0](https://github.com/Vasissualiyp/CouchcraftOmega/commit/46cffb8b0275c592b569fdf204c91580c86111c3). The [original Omega README](UPSTREAM.md) preserves its feature list and credits.
3. **This fork** adds split-screen shader support through a [companion fork of Iris](https://github.com/Darknior/Iris/tree/codex/adaptive-views), then focuses on frame pacing as players join and move. The [Batocera launcher and test tools](https://github.com/Darknior/Bato-Minecraft) are maintained separately.

## From one player to four

![Full-screen view before a second player joins, with a compact FPS display](docs/assets/iris/fullscreen.png)

*Player one starts in full screen. The compact counter reports the frame rate of the whole game.*

Each local profile can adjust its field of view without changing the others.

## Graphics settings

![Sodium 0.9.4 and Iris 1.12.3 settings open in the first player's viewport](docs/assets/iris/settings.png)

*The settings example shows 12 chunks of view distance and 8 of simulation. The performance runs below used 32 chunks of view distance.*

![The Iris shader selector shows Complementary Unbound 5.10.1 enabled](docs/assets/iris/shaders.png)

*Player one opens the Iris shader selector while the other three views remain visible.*

## Performance

### Uncapped four-player retest

We replayed eleven historical stages and the Lab 0.3.0 candidate twice each, once on OpenGL through XWayland and once on native Vulkan Wayland. The backend and actual SDL driver were verified in each log. VSync was disabled. The same four routes were used for each one-minute walk.

| Full-window measurement | OpenGL baseline → RC | Vulkan baseline → RC |
|---|---:|---:|
| Fourth join, FPS | 4.44 → 33.53 | 6.41 → 43.98 |
| Walking, FPS | 49.50 → 51.31 | 58.87 → 61.09 |
| Last 30 seconds, FPS | 55.29 → 57.25 | 63.95 → 64.55 |
| Walking P99, ms | 39.27 → 36.37 | 35.03 → 29.21 |
| Frames over 50 ms | 23 → 2 | 14 → 0 |

The clearest improvements were joining and long stalls. The small differences in average walking speed need repeated runs before attributing them to individual changes.

![Uncapped four-view walking results](docs/uncapped/walk.png)

[All 24 runs, charts and methodology](docs/uncapped/README.md) · [Targeted checks](docs/uncapped/targeted.md)

### Menu performance in Lab 0.3.0

When three players opened inventories, the four-view client rendered about 113 FPS instead of 56 in a short OpenGL trial. With menus closed it returned to about 59 FPS on both builds. [Chart, per-camera counts and test limitations](docs/menus/README.md).

> [!IMPORTANT]
> All 14 archived client logs report SDL x11. The eleven progression steps and two repeat runs used OpenGL. The one Vulkan check used X11 and cannot establish native Wayland performance. Reprocessing the original frame and route logs reproduced both CSV files exactly. Keep the 60-second outdoor route separate from the short indoor display experiment.

### From the first Iris integration to Lab 0.2.0

**The largest improvement came when players joined.** In the first split-screen build, the fourth-player window averaged 5.86 FPS. The two final OpenGL runs reached 34.83 and 42.69 FPS. The initial build already averaged 53.60 FPS while walking. The final runs measured 53.16 and 58.31 FPS. Neither final run had a frame over 50 ms during the walk.

![Fourth-player joins and four-player walks over eleven development steps](docs/progression/progression.png)

**Reading the results.** These are full-window frame rates. Each run starts a new process on a fresh copy of the same world, with four automated players and separate cameras. We used Batocera v44, OpenGL, VSync off, a 120 FPS cap, 32 chunks for both distances and Complementary Unbound HIGH. The Vulkan check uses the final build. Most steps ran once. We repeated the final and adaptive builds in reverse order. Their ranking reversed, with a difference of just 0.10 FPS between the two-run walking means.

<details open>
<summary><strong>1 · Joining the world — average FPS</strong></summary>

The host window lasts eight seconds. Each guest window lasts nine seconds and includes profile selection. P1 reflects startup variability.

| Step | P1 | P2 | P3 | P4 |
| --- | ---: | ---: | ---: | ---: |
| Iris baseline | 50.95 | 31.92 | 8.7 | 5.86 |
| Scoped reloads + CPU limits | 34.99 | 40.88 | 36.73 | 25.87 |
| Progressive terrain | 66.75 | 62.36 | 48.43 | 35.88 |
| Weighted queues | 54.22 | 44.68 | 29.6 | 28.63 |
| Guest preparation | 46.95 | 44.62 | 31.37 | 29.16 |
| Shared meshes | 64.11 | 54.23 | 37.94 | 33.43 |
| Faster cache checks | 67.22 | 53.42 | 39.96 | 36.16 |
| Adaptive CPU budget | 70.95 | 58.67 | 47.68 | 43.27 |
| Staged shader setup | 41.24 | 52.8 | 40.61 | 35.38 |
| Shared textures | 29.85 | 51.43 | 41.55 | 34.28 |
| Binding reuse | 52.61 | 56.64 | 42.04 | 34.83 |
| Vulkan · SDL x11 | 27.82 | 45.23 | 40.33 | 37.73 |
| Final repeat | 67.84 | 60.31 | 48.81 | 42.69 |
| Adaptive repeat | 51.75 | 53.84 | 42.25 | 35.52 |

</details>

<details open>
<summary><strong>2 · Four-player movement — 60 seconds per run</strong></summary>

Each player walked about 245–255 metres on dry ground. P99 is the time within which 99% of frames completed. Lower times indicate smoother movement.

| Step | Mean FPS | Last 30 s | P99 ms | Worst ms | Frames >50 ms |
| --- | ---: | ---: | ---: | ---: | ---: |
| Iris baseline | 53.6 | 56.61 | 32.31 | 52.47 | 4 |
| Scoped reloads + CPU limits | 52.13 | 55.53 | 39.37 | 54.18 | 1 |
| Progressive terrain | 54.23 | 56.92 | 32.01 | 40.01 | 0 |
| Weighted queues | 53.16 | 57.93 | 42.56 | 57.77 | 11 |
| Guest preparation | 53.16 | 56.68 | 34.59 | 50.0 | 1 |
| Shared meshes | 56.23 | 58.54 | 29.63 | 48.77 | 0 |
| Faster cache checks | 56.48 | 59.17 | 30.39 | 39.58 | 0 |
| Adaptive CPU budget | 56.88 | 59.16 | 30.27 | 47.87 | 0 |
| Staged shader setup | 52.47 | 56.91 | 33.7 | 45.48 | 0 |
| Shared textures | 53.63 | 58.57 | 31.97 | 45.12 | 0 |
| Binding reuse | 53.16 | 57.54 | 32.75 | 43.21 | 0 |
| Vulkan · SDL x11 | 51.66 | 56.21 | 35.03 | 47.14 | 0 |
| Final repeat | 58.31 | 61.21 | 30.55 | 47.39 | 0 |
| Adaptive repeat | 54.39 | 58.39 | 30.74 | 43.81 | 0 |

</details>

[Methods, commits, limitations and CSVs](docs/progression/README.md) · [Iris resource tests](https://github.com/Darknior/Iris/tree/lab-v0.2.0/docs/multiview)

### Earlier Vulkan test with VSync (60 Hz display target)

We tested Minecraft Java 26.3 on Batocera with a Radeon RX 9070 XT, Vulkan, Sodium 0.9.4, Iris 1.12.3 and [Complementary Unbound](https://www.complementary.dev/shaders/) 5.10.1 on the **HIGH** preset. The TV ran at 1920 × 1080 and 60 Hz with VSync enabled.

- **Joining a world.** Guests start with a smaller terrain radius. It grows in stages toward the configured distance as the frame and server tick times recover. Iris prepares one waiting view at a time when the other players have settled.
- **Moving through terrain.** Sodium worker time and upload estimates are apportioned according to each view’s outstanding work. Vulkan bindings reuse lookup tables.
- **Reusing geometry.** An optional [Sodium patch](https://github.com/Darknior/Bato-Minecraft/tree/codex/shared-terrain/tools/sodium) skips CPU mesh construction when the nearby blocks, biomes, lighting, face order and other inputs match. GPU buffers and translucent sorting remain independent.

![Lowest sampled FPS during joins and four-player frame rates over two minutes](docs/assets/iris/terrain.png)

| Four-player walk | Mean FPS | 99th percentile frame time | Longest frame |
| --- | ---: | ---: | ---: |
| Adaptive scheduling, independent meshes | 58.75 | 26.8 ms | 42.0 ms |
| Same build with CPU mesh reuse | 59.35 | 26.5 ms | 46.9 ms |

Each build ran once for 121 seconds on the same four dry routes. With mesh reuse, the lowest one-second FPS samples during the three joins went from 30, 27 and 27 to 38, 29 and 32. The longest frame during movement increased. More runs are needed to establish a repeatable gain. [Browse the measurements and charts](https://github.com/Darknior/Bato-Minecraft/tree/codex/shared-terrain/docs/benchmarks).

## Enclosed views

[Enclosed views 0.1.0](addons/enclosed-views/README.md) passed a local play test. Each camera keeps normal lighting until the detector confirms an enclosed space. Players above ground keep independent shadows. The optional module is separate from the core JAR.

![Four-player indoor tests with the optimized path enabled and disabled](docs/uncapped/indoor.png)

The automated indoor walk measured 79.1 → 186.2 FPS under OpenGL and 92.6 → 235.3 FPS under native Vulkan. In the open pool the detector skipped no shadow passes. [Scene data and limits](docs/uncapped/targeted.md).

## Shadow experiment

**Independent shadows remain enabled.** We tried sharing one solid terrain shadow map among nearby players, then rendering up to four as they separated. Each view still rendered foliage, translucent surfaces, creatures and players separately.

On the same short stress route, four independent views averaged **53.19 FPS**. The first prototype averaged **48.99 FPS** and sharing only solid terrain averaged **44.24 FPS**. Wider terrain coverage and texture copies may outweigh the saved draws. We have kept the experiment on its own branch for further investigation.

[Experimental Iris code](https://github.com/Darknior/Iris/tree/codex/terrain-shadows) · [Shadow tests and graph](https://github.com/Darknior/Bato-Minecraft/tree/codex/terrain-shadows/docs/benchmarks)

## Build notes

This is an experimental source fork. The tested combination requires the matching multi-view Iris changes. The upstream Omega release alone does not include them. Start with the [integration notes](https://github.com/Darknior/Bato-Minecraft/blob/codex/shared-terrain/docs/upstream.md) and [build tools](https://github.com/Darknior/Bato-Minecraft/tree/codex/shared-terrain/tools). Minecraft and shader packs are obtained separately.

[Controller map](docs/BUTTON-MAP.md) · [Controller settings](docs/CONTROLLER-SETTINGS.md) · [MIT license](LICENSE)
