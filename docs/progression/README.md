# Split-screen performance study

[New uncapped test on both backends](../uncapped/README.md) · This page preserves the original 120 FPS protocol.

> [!IMPORTANT]
> All 14 archived client logs report SDL x11. The eleven progression steps and two repeat runs used OpenGL. The one Vulkan check used X11 and cannot establish native Wayland performance. Reprocessing the original frame and route logs reproduced both CSV files exactly. Keep the 60-second outdoor route separate from the short indoor display experiment.

All walks used one Java process, 1920 × 1080 on a Radeon RX 9070 XT, Minecraft 26.3, Iris 1.12.3, Sodium 0.9.4 and Complementary Unbound 5.10.1. The game loop sampled frame intervals before rendering. Elapsed time includes pauses. The walk starts nine seconds after choosing four separate dry routes. Each player walks back and forth. This exercises the same terrain repeatedly. Exploring new chunks, switching dimensions and playing for hours may produce different results.

## Changes in dependency order

1. e4baf14 provides four Iris cameras, the compact HUD and per-profile FOV. All steps use the same compatible Iris base until step 9.
2. edb9153 scopes reloads to the affected view and limits Sodium workers.
3. 753217f grows terrain delivery to the configured distance as frame and server tick time permit.
4. c383351 prioritizes pending terrain jobs while reserving capacity for each view.
5. 7d0d1cf prepares one guest pipeline while waiting for profile selection.
6. The original Bato Minecraft Sodium patch reuses opaque terrain when the inputs match.
7. Faster cache checks stop on an early mismatch and defer serialization.
8. The CPU budget reacts to frame time, with the original Iris preparation hook.
9. Iris resolves programs before constructing the guest pipeline on a later eligible frame.
10. Immutable textures and matching sampler state are shared on the same graphics device.
11. OpenGL binding lookup is precomputed. Vulkan checks resolved descriptor values. Camera history and shadows stay independent.

Actual order was steps 1–9, 11, 10, Vulkan, 11 again and 8 again. Build labels describe cumulative changes. The test did not reset the driver cache. Results combine loading, JVM warm-up, rendering and simulation. The [route data](routes.csv) includes device-wide GPU usage and VRAM sampled about four times per second. It cannot attribute GPU cost to individual shaders.

## CPU cross-check

An earlier [two-run crossover](cpu.csv) used VSync and 30-second blocks in opposite orders. The adaptive budget averaged 56.37 FPS versus 56.02 with all ten workers permitted. In the late windows the adaptive cap was below ten for 0.57% of the time. This did not reproduce a sustained two-FPS penalty. Keep the adaptive policy. These numbers use a different protocol and are excluded from the main chart.

## Files

[Aggregate frame data](frames.csv) includes frame counts, elapsed seconds, mean FPS, P95, P99, longest frame and frames above 50 ms. Run `python3 charts.py` here with Matplotlib to redraw the chart. `read.py` documents the conversion from local probe logs. Raw game logs and worlds stay private.

## Next checks

- [x] Verify four views on both graphics backends and repeat the two leading configurations.
- [x] Verify CPU scheduling and independent shadow maps.
- [ ] Repeat each stage across several seeds and GPUs.
- [ ] Profile movement into new chunks and long sessions with dimension changes.
- [ ] Investigate the existing Complementary warning for the inIceCaves uniform (BIOME_ICE_CAVES).
