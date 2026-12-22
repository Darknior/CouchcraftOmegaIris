package dev.couchcraft.mixin;

import dev.couchcraft.context.ViewWork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager", remap = false)
public abstract class SodiumUploadMixin {
	private static final String BUDGET = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/estimation/LimitedResourceBudget;<init>(JJ)V";

	@ModifyArg(method = "updateChunks", at = @At(value = "INVOKE", target = BUDGET), index = 0)
	private long couchcraft$time(long nanos) {
		return ViewWork.upload(nanos, true);
	}

	@ModifyArg(method = "updateChunks", at = @At(value = "INVOKE", target = BUDGET), index = 1)
	private long couchcraft$bytes(long bytes) {
		return ViewWork.upload(bytes, false);
	}
}
