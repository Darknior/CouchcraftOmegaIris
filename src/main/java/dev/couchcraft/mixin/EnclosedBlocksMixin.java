package dev.couchcraft.mixin;

import dev.couchcraft.render.Enclosure;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class EnclosedBlocksMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void couchcraft$blockChange(BlockPos pos, BlockState was, BlockState now, int flags, CallbackInfo ci) {
        if (was != now) Enclosure.invalidate(pos);
    }
}
