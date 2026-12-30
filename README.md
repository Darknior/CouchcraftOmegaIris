<p align="center">
  <img src="docs/assets/iris/logo.png" width="112" alt="CouchcraftOmegaIris" />
</p>

<h1 align="center">CouchcraftOmegaIris</h1>

<p align="center"><strong>A fork of <a href="https://github.com/Vasissualiyp/CouchcraftOmega">Couchcraft Omega</a> with Iris shaders for Minecraft Java. One game, one window, up to four players.</strong></p>

<p align="center">
  <a href="https://github.com/Darknior/Bato-Minecraft/releases/download/v0.6.2/couchcraft-omega-0.2.0_lab.31.jar">
    <img src="https://img.shields.io/badge/Download-Mod_jar-FFC400?style=for-the-badge&logo=github&logoColor=white&labelColor=111111" alt="Download the mod" />
  </a>
  <img src="https://img.shields.io/badge/Minecraft-26.4.1-16A05A?style=for-the-badge&labelColor=111111" alt="Minecraft 26.4.1" />
  <a href="https://fabricmc.net/use/"><img src="https://img.shields.io/badge/Fabric_Loader-0.20.1-DBD0B4?style=for-the-badge&labelColor=111111" alt="Fabric Loader 0.19.5 or newer" /></a>
  <a href="https://github.com/zortos293/Couchcraft"><img src="https://img.shields.io/badge/Based_on-Couchcraft-FFFFFF?style=for-the-badge&logo=github&labelColor=111111" alt="Based on Couchcraft" /></a>
</p>

<p align="center">
  <a href="https://github.com/Darknior/CouchcraftOmegaIris/releases"><img src="https://img.shields.io/github/downloads/Darknior/CouchcraftOmegaIris/total?style=for-the-badge&label=Downloads&cacheSeconds=300&color=FFC400&labelColor=111111" alt="Total downloads" /></a>
  <a href="https://github.com/Darknior/CouchcraftOmegaIris/stargazers"><img src="https://img.shields.io/github/stars/Darknior/CouchcraftOmegaIris?style=for-the-badge&label=Stars&cacheSeconds=300&color=2F5BFF&labelColor=111111" alt="GitHub stars" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-E5372B?style=for-the-badge&labelColor=111111" alt="MIT license" /></a>
</p>

<p align="center">
<a href="#updates">Updates</a> · <a href="#play">Controls</a> · <a href="#download">Download</a> · <a href="docs/network/README.md">Network play</a> · <a href="#project-history">Project history</a> · <a href="#graphics-settings">Graphics settings</a> · <a href="#performance">Performance</a> · <a href="#shadow-experiment">Shadows</a> · <a href="#menu-backgrounds">Menus</a> · <a href="#enclosed-views">Enclosed views</a> · <a href="#build-notes">Build notes</a>
</p>

## Updates

**[Couchcraft lab.31](https://github.com/Darknior/CouchcraftOmegaIris/tree/coop-264-lab31) · Minecraft Java 26.4.1 · Fabric Loader 0.20.1**

On Batocera, open **Ports → Bato Minecraft → Updates → Check now**. [Bato Minecraft 0.6.2](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.2) installs the matching module. For a manual installation, [download the matching files](#download).

| Build | Changes |
| --- | --- |
| [lab.31](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.2) | [Avatar colours](#avatar-colours) follow the selected style. Existing profiles keep their colours. |
| lab.30 | [Enclosed views](https://github.com/Darknior/CouchcraftOmegaIris/blob/coop-264-lab31/addons/enclosed-views/README.md) skip sunlight shadow rendering per player in sealed rooms with supported Derivative shaders. |
| [lab.29](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.1) | Compact F3 shows the renderer in use. OpenGL is blue and Vulkan is red. |
| lab.28 | Releasing the wheel gives the right stick up to one second to centre before the camera moves. |
| lab.25–27 | Player one can press START to choose a world. Each garment has two colour slots. |
| [lab.24](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.0) | Local party setup, nine avatar presets, controller guide and saved progression for 26.4.1. |

![Illustration of the compact FPS panel with example values](docs/lab29/renderer.svg)

![Four players looking across the same lake with Complementary Unbound enabled](docs/assets/iris/four-players.png)

**Our goal is smooth four-player split screen with long views and high-quality shaders.** In a [one-minute outdoor walk](#performance) with four players at 1080p, we measured **51.31 FPS on OpenGL through XWayland** and **61.09 FPS on native Vulkan Wayland**. The biggest change since our first Iris build was how smoothly the game ran when the fourth player joined.

> [!NOTE]
> **One world, one window, up to four local players.** Each player has their own camera, inventory, HUD and saved field of view. You can look across the lake while a friend explores a cave. Both views use the same shader settings.

> [!IMPORTANT]
> **Use one copy of each mod.** Remove the original Couchcraft or Omega JAR before installing this fork. The earlier 26.3 builds are listed [below](#earlier-builds).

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

## Earlier builds

### Water and terrain in Lab 0.4.4

* With Physics Mod and the original `Derivative.zip`, the client skips ocean physics so the water surface remains visible. The optional local `Derivative-Pro.zip` can still render waves.
* This build removes the Distant Horizons integration, its build dependency and database handling. [Bato Minecraft Ultra Realistic](https://github.com/Darknior/Bato-Minecraft/blob/v0.5.1/docs/ultra-realism.md) uses 32 native chunks and 12 simulation chunks. Other profiles retain their own distances.
* Replace the old Couchcraft JAR with the new one. Physics Mod is optional. Historical upstream benchmark results describe earlier builds.

### Private LAN play in Lab 0.4.3

**Up to four players per screen, up to 16 per world.** Update every station, select local profiles and choose **Host LAN** on one device. Choose **Join LAN** on the others. Only the host opens the save. Extra split-screen connections are limited to trusted private LAN games.

The experimental LAN test used four clients on one machine. All 16 players moved and the last guest rejoined with the same identity. [Setup, measurements and limitations](docs/network/README.md#local-profiles-on-lan).

### Online controller movement in Lab 0.4.2

Remote servers now get the same directions that the game uses to move your character. The left stick uses eight keyboard directions online, with normalized diagonals. Single-player, local split screen and games identified by Minecraft as LAN retain analog movement.

A player confirmed the fix on Hoplite with an 8BitDo controller. The [movement test](src/test/java/dev/couchcraft/input/CouchInputTest.java) checks 441 stick positions, mixed keyboard and controller input, and local analog speed. If you already use Lab 0.4.1, update only CouchcraftOmegaIris.

### Server resource packs in Lab 0.4.1

In **Play online**, use the button next to Refresh to choose Ask, Auto or Refuse. Ask remembers each server’s answer across Favorites, Public and Recent. See [pack behavior and privacy](docs/network/README.md#server-resource-packs).

### Network play in Lab 0.4.0

Choose **Host LAN** to share a world under its existing name or **Join LAN** to discover nearby games. **Play online** lets you filter the Modrinth catalog by country and language, save favorites and add a server by address. The [network guide](docs/network/README.md) covers discovery, account requirements, privacy and testing. Online play uses the signed-in player. On a private LAN, this experimental build supports up to four local profiles per station and 16 players per world. [Setup and test limits](docs/network/README.md#local-profiles-on-lan).

## Download

| Minecraft 26.4.1 | Matching download |
| --- | --- |
| Couchcraft Omega | [0.2.0+lab.31 JAR](https://github.com/Darknior/Bato-Minecraft/releases/download/v0.6.2/couchcraft-omega-0.2.0_lab.31.jar) |
| Iris | [1.12.5 lab.3](https://github.com/Darknior/Bato-Minecraft/releases/download/v0.6.0/iris-1.12.5_mc26.4.1.lab.3.jar) |
| Sodium | [0.9.4 lab.1](https://github.com/Darknior/Bato-Minecraft/releases/download/v0.6.0/sodium-fabric-0.9.4_mc26.4.lab.1.jar) |

[Current source](https://github.com/Darknior/CouchcraftOmegaIris/tree/coop-264-lab31) · [Integration and build instructions](https://github.com/Darknior/Bato-Minecraft/blob/v0.6.2/tools/iris/README.md)

### Minecraft 26.3 archive

Lab 0.4.4 pairs [Couchcraft Omega 0.2.0+lab.8](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.4.4) with [Iris 1.12.3+mc26.3.lab.2](https://github.com/Darknior/Iris/releases/tag/lab-v0.2.0). If you already use Lab 0.4.3, update only CouchcraftOmegaIris. Iris is unchanged. Keep a single copy of each. See the [integration notes](https://github.com/Darknior/Bato-Minecraft/blob/v0.3.0/docs/upstream.md) for the Sodium 0.9.4 changes used in testing.

## Play

| Where | Controller action |
| --- | --- |
| Party screen | Guests join with **A** and leave with **B**. Use **X** to create a profile and **Y** to edit it. |
| World selection | Player one presses **START** to move on when everyone is ready. |
| In a world | Hold **D-pad left**, aim with the right stick, then release the D-pad to confirm. **LB/RB** changes page and **B** cancels. |

| Player selection | Quick selection wheel |
| --- | --- |
| [![Local player profile](docs/lab29/ownerparty.jpg)](docs/lab29/ownerparty.jpg) | [![Quick selection wheel](docs/lab29/ownerwheel.jpg)](docs/lab29/ownerwheel.jpg) |

### Avatar colours

In **Outfit** or **Portrait**, press the selected item to cycle through its colour slots. Skin, hair, jackets and trousers have 2–4 slots and shoes have 2–3. The count follows the selected style. Bald characters have no hair controls. Hat and jacket layers stay visible. The cape setting affects cosmetics only.

![Avatar presets from the 26.4.1 test cycle](docs/lab29/avatars.jpg)

*These in-game captures predate the final button labels and separate garment rows. The table above describes lab.31.*

## Project history

| Release | Highlights |
| --- | --- |
| [Bato 0.6.2 · lab.31](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.2) | [Per-style avatar colours and enclosed views](#updates) |
| [Bato 0.6.1 · lab.29](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.1) | [Avatar colours, stick release and renderer display](#updates) |
| [Bato 0.6.0 · lab.24](https://github.com/Darknior/Bato-Minecraft/releases/tag/v0.6.0) | 26.4.1, local profiles and four-player setup |
| [Lab 0.4.4](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.4.4) | Native terrain and water fallback |
| [Lab 0.4.3](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.4.3) | Private LAN parties |
| [Lab 0.4.2](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.4.2) | Online movement with controllers |
| [Lab 0.4.1](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.4.1) | Server resource pack choices |
| [Lab 0.4.0](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.4.0) | LAN and online play |
| [Lab 0.3.0](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.3.0) | Four-player rendering |
| [Lab 0.2.0](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.2.0) | Earlier Iris integration |
| [Lab 0.1.0](https://github.com/Darknior/CouchcraftOmegaIris/releases/tag/lab-v0.1.0) | First published Iris lab |

### Origins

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

**Joining improved more than walking speed.** During the fourth join, the whole window went from 6.41 to 43.98 FPS on Vulkan. During the walk, the average improved by 2.22 FPS, while the number of frames taking over 50 ms fell from 14 to zero.

| Full-window measurement | OpenGL first build → Lab 0.3.0 | Vulkan first build → Lab 0.3.0 |
|---|---:|---:|
| Fourth join, FPS | 4.44 → 33.53 | 6.41 → 43.98 |
| Walking, FPS | 49.50 → 51.31 | 58.87 → 61.09 |
| Last 30 seconds, FPS | 55.29 → 57.25 | 63.95 → 64.55 |
| Walking P99, ms | 39.27 → 36.37 | 35.03 → 29.21 |
| Frames over 50 ms | 23 → 2 | 14 → 0 |

The clearest improvements were joining and long stalls. The small differences in average walking speed need repeated runs before attributing them to individual changes.

We replayed **12 stages on each renderer** and ran **18 additional tests**. Each outdoor run started on a fresh copy of the same world. Four players walked separate routes for 60 seconds with all menus closed. The Radeon RX 9070 XT rendered at 1920 × 1080 with Complementary Unbound 5.10.1 HIGH, 32 chunks for both render and simulation, VSync off and no FPS cap.

> [!NOTE]
> We checked the renderer and SDL driver in each log. OpenGL used XWayland and Vulkan used native Wayland. We excluded a request for OpenGL that actually ran Vulkan on X11 and repeated it successfully. These results compare the complete display paths. One run per stage and renderer leaves small differences uncertain.

### How the four views evolved

| Stage | Change | Effect on the game |
|---|---|---|
| 1 | Give each Iris camera its own frame history | Turning one camera leaves the other views independent. |
| 2 | Restrict reloads and limit Sodium workers | Only affected views rebuild their resources. |
| 3 | Load terrain progressively | Nearby chunks appear first. Each view grows to the configured distance. |
| 4 | Weight pending terrain jobs | Busy views get more CPU time while each player keeps a share. |
| 5 | Prepare the next guest | Iris prepares one extra view once the others settle. |
| 6 | Reuse matching opaque terrain meshes | Nearby players can reuse geometry and still sort transparency separately. |
| 7 | Stop cache checks at the first mismatch | The game skips further comparisons when terrain differs. |
| 8 | Adapt the CPU budget to frame time | Terrain workers respond to the current load. |
| 9 | Prepare shaders in stages | Iris resolves programs before building the guest pipeline on a later frame. |
| 10 | Share immutable textures and matching samplers | Views on the same device reuse resources that stay identical. |
| 11 | Reuse graphics bindings | OpenGL precomputes lookups and Vulkan checks descriptor values. |
| 12 | Reduce background work behind menus | Active players keep moving while others manage their inventories. |

### Joining the world

![Average full-window FPS during each of four joins across twelve stages on OpenGL and Vulkan](docs/uncapped/joins.png)

<details>
<summary>All 12 stages · FPS during each join · OpenGL / Vulkan</summary>

Each column measures the whole window during that player's arrival, including profile selection. Stage 12 is the tested Lab 0.3.0 release candidate.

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

</details>

### Four players walking

![Mean FPS, final 30 seconds, frame times and slow frames for both renderers](docs/uncapped/walk.png)

<details>
<summary>All 12 stages · movement and frame pacing · OpenGL / Vulkan</summary>

The first minute includes terrain loading. The final 30 seconds show how movement settled. Lower P99 frame times and fewer frames over 50 ms indicate smoother movement.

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

</details>

[Method and charts](docs/uncapped/README.md) · [Raw measurements](docs/uncapped/measurements.csv) · [Build combinations](docs/uncapped/builds.csv)

## Shadow experiment

After stage 6 we tried sharing terrain shadow maps between nearby players. As players separated, the prototype could use up to four maps. **We kept independent shadows.** Sharing reduced performance on both display paths during the 25-second test.

| Trial | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
| Independent → shared shadow maps | 44.70 → 42.81 | 54.06 → 50.50 |

[Experimental Iris branch](https://github.com/Darknior/Iris/tree/codex/terrain-shadows) · [Test protocol](docs/uncapped/targeted.md#cpu-shadow-maps-and-visibility)

### CPU scheduling and visibility

The CPU comparison showed less than half an FPS difference during steady movement. EntityCulling helped slightly in one OpenGL run and slowed the Vulkan run. It remains disabled. Each row uses its own test route or timing window.

| Trial | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
| Fixed → adaptive worker limit | 57.93 → 58.03 | 64.24 → 63.77 |
| EntityCulling off → on | 51.73 → 52.99 | 57.41 → 56.18 |

## Menu backgrounds

Lab 0.3.0 reduces rendering behind an open inventory or dialog while the world keeps ticking. Every view resumed rendering on the first frame after closing its menu. Each phase lasted ten seconds. These higher rates apply while menus cover part of the world.

![Frame rates with one to three inventories, a dialog and all menus closed](docs/uncapped/inventories.png)

Each arrow shows the same scene with the optimization off → on.

| Scene | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
|One inventory|49.4 → 74.6|58.6 → 77.1|
|Two inventories|54.3 → 106.5|60.0 → 108.6|
|Three inventories|55.2 → 186.0|60.4 → 175.5|
|P1 dialog only|56.7 → 76.4|63.7 → 76.0|
|All closed|57.7 → 60.6|65.3 → 64.8|

## Enclosed views

The optional [Enclosed Views 0.1.0 add-on](addons/enclosed-views/README.md) checks each camera separately. Once a view is enclosed, it filters atmospheric effects and skips the solar shadow pass. Players outdoors keep their own shadows. The open pool triggered no skipped passes.

![OpenGL and Vulkan results for enclosed spaces, tunnel transitions, water and mixed views](docs/uncapped/indoor.png)

Each arrow shows the instrumented shader with the optimization off → on.

| Scene | OpenGL FPS | Vulkan FPS |
|---|---:|---:|
|Indoor walk|79.1 → 186.2|92.6 → 235.3|
|Ore|128.6 → 261.5|143.0 → 313.0|
|Tunnel transitions|69.3 → 81.6|77.0 → 91.0|
|Roof opening|216.0 → 268.0|278.1 → 348.2|
|Underwater|80.3 → 145.0|89.3 → 162.9|
|Open pool|114.7 → 113.6|124.0 → 125.8|
|Two enclosed views|88.0 → 111.2|97.2 → 125.4|

The playable add-on passed a separate manual test on Vulkan through XWayland. Ice cave rendering remains unverified because the shader logged an unresolved uniform even in the control runs.

[All 18 targeted tests](docs/uncapped/targeted.md) · [Earlier measurements and graphs](docs/benchmark-archive.md)

## Build notes

This is an experimental source fork. The tested combination requires the matching multi-view Iris changes. The upstream Omega release alone does not include them. Start with the [integration notes](https://github.com/Darknior/Bato-Minecraft/blob/codex/shared-terrain/docs/upstream.md) and [build tools](https://github.com/Darknior/Bato-Minecraft/tree/codex/shared-terrain/tools). Minecraft and shader packs are obtained separately.

[Controller map](docs/BUTTON-MAP.md) · [Controller settings](docs/CONTROLLER-SETTINGS.md) · [MIT license](LICENSE)
