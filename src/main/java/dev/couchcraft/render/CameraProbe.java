package dev.couchcraft.render;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.status.ChunkStatus;

final class CameraProbe {
    private final SkyProbe probe = new SkyProbe();
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    boolean enclosed(ClientLevel world, Camera camera) {
        if (world == null || camera == null || world.dimension() != Level.OVERWORLD) return false;
        var origin = camera.blockPosition();
        return probe.enclosed((x,y,z) -> {
            if (!world.isInsideBuildHeight(y)) return SkyProbe.Cell.UNKNOWN;
            var chunk = world.getChunkSource().getChunk(x >> 4,z >> 4,ChunkStatus.FULL,false);
            if (chunk == null) return SkyProbe.Cell.UNKNOWN;
            pos.set(x,y,z);
            var state = chunk.getBlockState(pos);
            if (state.isSolidRender() && state.isCollisionShapeFullBlock(world,pos)) return SkyProbe.Cell.WALL;
            return world.getBrightness(LightLayer.SKY,pos) > 0 ? SkyProbe.Cell.SKY : SkyProbe.Cell.OPEN;
        }, origin.getX(),origin.getY(),origin.getZ());
    }
}
