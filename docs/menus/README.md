# Per-camera menu scheduling

[Uncapped paired retest](../uncapped/targeted.md) · With three inventories open, the OpenGL control and candidate measured 55.2 and 186.0 FPS. Native Vulkan measured 60.4 and 175.5 FPS. The older data below used a 120 FPS cap.

![Menu measurements](menus.png)

An inventory or dialog can yield spare terrain workers to players still exploring. When everyone opens a menu, weighted allocation resumes. A private color target stores each view after world effects and before the GUI. Background refreshes are staggered at about 15 Hz. Input, UI and simulation continue. Damage, death, resource overlays and leaving a menu bypass reuse. Resizing or switching worlds invalidates the image. Custom HUDs without an in-game screen or overlay are outside this policy.

| Phase | Before | With scheduling | Background calls during test |
|---|---:|---:|---|
| P4 inventory | 52.9 | 74.7 | P4 150 |
| P3 and P4 | 56.8 | 95.0 | P3 151, P4 151 |
| P2 through P4 | 55.7 | 113.3 | P2 151, P3 150, P4 149 |
| P1 dialog only | 57.3 | 75.1 | P1 151 |
| All closed | 59.5 | 59.4 | 594 per view |

[Frame and tick counts](menu.csv) from one before/after sequence on disposable world copies. Each phase lasted about ten seconds, four cameras, OpenGL, VSync off, 120 FPS limit. Run `python3 chart.py` with Matplotlib. The display shows total client FPS. Menu backgrounds update less often. There is no measurable walking improvement in this sample. The test combines worker scheduling and rendering changes.

Phase 0 warms up. Phase 6 uses simulated hurt on P3 with four synthetic furnace screens. P3 drew 201 times while the others drew 150. Phase 7 closes everything. Neither phase has a baseline. Worker caps are snapshots. The legacy Vulkan run checks behavior only and lacks a paired reference. The follow-up includes native Wayland timing. Real combat still requires manual checks.

Compile the isolated fixtures in unit/ with ViewWork.java against the client libraries, outside the mod build. Run dev.couchcraft.context.Menus and dev.couchcraft.context.Allocation with Java assertions enabled. The fixtures cover 960 menu cases and 6,400 allocation cases.
