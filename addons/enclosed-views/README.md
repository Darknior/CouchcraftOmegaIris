# Enclosed views in Couchcraft lab.30

On Minecraft 26.4.1, the renderer lives in Couchcraft. Select Derivative 26.5 or the matching Derivative Pro profile. No separate Cave Preview JAR or Cave-TEST shader is needed.

For each camera in the Overworld, a bounded search checks for skylight through open cells. Missing chunks, a camera inside a wall, a route reaching 16 blocks or an exhausted 4,096-cell queue keep the normal render path. Nearby block changes invalidate the cache. A stationary camera is checked every 150 ms.

For sealed views only, Couchcraft skips the solar shadow pass, direct shadow filtering, reflected shadow map sampling and volumetric light scattering. Other players keep their own lighting. Iris reads the original ZIPs unchanged. The optimization requires three matching program fingerprints and applies to the current shader pack instance only.

The [historical benchmarks](../../docs/uncapped/targeted.md) measured the separate Complementary 5.10.1 experiment on 26.3. They do not measure Derivative. Test a torch-lit room, a new skylight and a second player outside on both graphics backends before release.

## Local checks

With the main classes and tests compiled, run these checks with assertions enabled.

```sh
java -ea -cp out/cc:test dev.couchcraft.render.ProbeTest
java -ea -cp out/cc:test dev.couchcraft.render.DerivativeTest /path/to/Derivative.zip /path/to/Derivative-Pro.zip
```
