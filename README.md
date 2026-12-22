# Couchcraft Omega with Iris

**Four players, one Minecraft Java client, four independent views with shaders.**

![Four players looking across the same lake with Complementary Unbound enabled](docs/assets/iris/four-players.png)

[Project history](#project-history) · [Graphics settings](#graphics-settings) · [Performance](#performance) · [Shadow experiment](#shadow-experiment) · [Build notes](#build-notes)

Our goal is to keep the highest possible visual quality when the fourth player joins. We are working toward a steady 60 FPS on a single 1080p display while keeping long view distances, lighting, reflections and shadows. The four cameras share a world, but each player can look in a different direction and choose their own field of view.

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
