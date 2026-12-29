# HD textures and shared rendering

Atlas fitting for 128× and 256× connected tiles leaves source packs unchanged. Nearby banner density limits cloth simulation. Distant item frames reuse geometry across views.

TV test, four players, frames per second. These are scene-specific results from labs 13 and 14.

| Backend | Item frames | Banners |
|---|---:|---:|
| Vulkan | 6.2 → 16.1 | 0.68 → 10.1 |
| OpenGL | 6.5 → 14.7 | 0.64 → 10.5 |

## TEST gallery

Captures from the 26.4.1 test cycle. The final interface may include features added later in the series.

![HD textures and shared rendering](afterviews.jpg)
