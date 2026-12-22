<p align="center">
  <img src="docs/assets/iris/logo.png" width="246" alt="Couchcraft Iris" />
</p>

<h1 align="center">Couchcraft Iris</h1>

<p align="center"><strong>A fork of <a href="https://github.com/Vasissualiyp/CouchcraftOmega">Couchcraft Omega</a> with Iris shaders for Minecraft Java. One game, one window, up to four players.</strong></p>

<p align="center">
  <a href="https://github.com/Darknior/CouchcraftOmega/releases/latest">
    <img src="https://img.shields.io/badge/Download-Mod_jar-FFC400?style=for-the-badge&logo=github&logoColor=white&labelColor=111111" alt="Download the mod" />
  </a>
  <img src="https://img.shields.io/badge/Minecraft-26.3-16A05A?style=for-the-badge&labelColor=111111" alt="Minecraft 26.3" />
  <a href="https://fabricmc.net/use/"><img src="https://img.shields.io/badge/Fabric_Loader-0.19.5+-DBD0B4?style=for-the-badge&labelColor=111111" alt="Fabric Loader 0.19.5 or newer" /></a>
  <a href="https://github.com/zortos293/Couchcraft"><img src="https://img.shields.io/badge/Based_on-Couchcraft-FFFFFF?style=for-the-badge&logo=github&labelColor=111111" alt="Based on Couchcraft" /></a>
</p>

<p align="center">
  <a href="https://github.com/Darknior/CouchcraftOmega/releases"><img src="https://img.shields.io/github/downloads/Darknior/CouchcraftOmega/total?style=for-the-badge&label=Downloads&color=FFC400&labelColor=111111" alt="Total downloads" /></a>
  <a href="https://github.com/Darknior/CouchcraftOmega/stargazers"><img src="https://img.shields.io/github/stars/Darknior/CouchcraftOmega?style=for-the-badge&label=Stars&color=2F5BFF&labelColor=111111" alt="GitHub stars" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-E5372B?style=for-the-badge&labelColor=111111" alt="MIT license" /></a>
</p>

<p align="center">
  <a href="#project-history">What's new</a> · <a href="#download">Download</a> · <a href="#play">Play</a> · <a href="#from-one-player-to-four">Features</a> · <a href="#performance">Performance</a> · <a href="#build-notes">Documentation</a>
</p>

![Four players looking across the same lake with Complementary Unbound enabled](docs/assets/iris/four-players.png)

[Project history](#project-history) · [Graphics settings](#graphics-settings) · [Performance](#performance) · [Shadow experiment](#shadow-experiment) · [Build notes](#build-notes)

Our goal is to keep the highest possible visual quality when the fourth player joins. We are working toward a steady 60 FPS on a single 1080p display while keeping long view distances, lighting, reflections and shadows. The four cameras share a world, but each player can look in a different direction and choose their own field of view.

## Download

Lab 0.1.0 pairs [Couchcraft Omega 0.2.0+lab.1](https://github.com/Darknior/CouchcraftOmega/releases/tag/lab-v0.1.0) with [Iris 1.12.3+mc26.3.lab.1](https://github.com/Darknior/Iris/releases/tag/lab-v0.1.0). Back up your mods and replace both JARs together. Keep a single copy of each. See the [integration notes](https://github.com/Darknior/minecraft-lab-batocera/blob/lab-v0.1.0/docs/upstream.md) for the Sodium 0.9.4 changes used in testing.

## Play

Open a world, press SELECT to assign the first controller and START on each additional controller to join. Enable Complementary Unbound 5.10.1 in the Iris shader menu to match the screenshots.

## Project history

1. **[Couchcraft](https://github.com/zortos293/Couchcraft)** by Zortos brought controller-first local split screen to Minecraft Java. Up to four players share one process and one window.
2. **[Couchcraft Omega](https://github.com/Vasissualiyp/CouchcraftOmega)** by Vasissualiyp added experimental [Sodium](https://github.com/CaffeineMC/sodium) support. We started from [Omega 0.2.0](https://github.com/Vasissualiyp/CouchcraftOmega/commit/46cffb8b0275c592b569fdf204c91580c86111c3). The [original Omega README](UPSTREAM.md) preserves its feature list and credits.
3. **This fork** adds split-screen shader support through a [companion fork of Iris](https://github.com/Darknior/Iris/tree/codex/adaptive-views), then focuses on frame pacing as players join and move. The [Batocera launcher and test tools](https://github.com/Darknior/minecraft-lab-batocera) are maintained separately.

## From one player to four

![Full-screen view before a second player joins, with a compact FPS display](docs/assets/iris/fullscreen.png)

*Player one starts in full screen. The compact counter reports the frame rate of the whole game.*

When another player joins, the new camera gets its own Iris pipeline and frame history. This keeps temporal effects local to each view. Graphics options are shared, while each profile remembers its own FOV. Press **F3** to cycle through the compact counter, the full debug overlay and a clear screen. Full debug information appears on player one by default.

## Graphics settings

![Sodium 0.9.4 and Iris 1.12.3 settings open in the first player's viewport](docs/assets/iris/settings.png)

*The settings example shows 12 chunks of view distance and 8 of simulation. The performance runs below used 32 chunks of view distance.*

![The Iris shader selector shows Complementary Unbound 5.10.1 enabled](docs/assets/iris/shaders.png)

*Player one opens the Iris shader selector while the other three views remain visible.*

## Performance

We tested Minecraft Java 26.3 on Batocera with a Radeon RX 9070 XT, Vulkan, Sodium 0.9.4, Iris 1.12.3 and [Complementary Unbound](https://www.complementary.dev/shaders/) 5.10.1 on the **HIGH** preset. The TV ran at 1920 × 1080 and 60 Hz with VSync enabled.

- **Joining a world.** Guests start with a smaller terrain radius. It grows in stages toward the configured distance as the frame and server tick times recover. Iris prepares one waiting view at a time when the other players have settled.
- **Moving through terrain.** Sodium worker time and upload estimates are apportioned according to each view’s outstanding work. Vulkan bindings reuse lookup tables.
- **Reusing geometry.** An optional [Sodium patch](https://github.com/Darknior/minecraft-lab-batocera/tree/codex/shared-terrain/tools/sodium) skips CPU mesh construction when the nearby blocks, biomes, lighting, face order and other inputs match. GPU buffers and translucent sorting remain independent.

![Lowest sampled FPS during joins and four-player frame rates over two minutes](docs/assets/iris/terrain.png)

| Four-player walk | Mean FPS | 99th percentile frame time | Longest frame |
| --- | ---: | ---: | ---: |
| Adaptive scheduling, independent meshes | 58.75 | 26.8 ms | 42.0 ms |
| Same build with CPU mesh reuse | 59.35 | 26.5 ms | 46.9 ms |

Each build ran once for 121 seconds on the same four dry routes. With mesh reuse, the lowest one-second FPS samples during the three joins went from 30, 27 and 27 to 38, 29 and 32. The longest frame during movement increased. More runs are needed to establish a repeatable gain. [Browse the measurements and charts](https://github.com/Darknior/minecraft-lab-batocera/tree/codex/shared-terrain/docs/benchmarks).

## Shadow experiment

**Independent shadows remain enabled.** We tried sharing one solid terrain shadow map among nearby players, then rendering up to four as they separated. Each view still rendered foliage, translucent surfaces, creatures and players separately.

On the same short stress route, four independent views averaged **53.19 FPS**. The first prototype averaged **48.99 FPS** and sharing only solid terrain averaged **44.24 FPS**. Wider terrain coverage and texture copies may outweigh the saved draws. We have kept the experiment on its own branch for further investigation.

[Experimental Iris code](https://github.com/Darknior/Iris/tree/codex/terrain-shadows) · [Shadow tests and graph](https://github.com/Darknior/minecraft-lab-batocera/tree/codex/terrain-shadows/docs/benchmarks)

## Build notes

This is an experimental source fork. The tested combination requires the matching multi-view Iris changes. The upstream Omega release alone does not include them. Start with the [integration notes](https://github.com/Darknior/minecraft-lab-batocera/blob/codex/shared-terrain/docs/upstream.md) and [build tools](https://github.com/Darknior/minecraft-lab-batocera/tree/codex/shared-terrain/tools). Minecraft and shader packs are obtained separately.

[Controller map](docs/BUTTON-MAP.md) · [Controller settings](docs/CONTROLLER-SETTINGS.md) · [MIT license](LICENSE)
