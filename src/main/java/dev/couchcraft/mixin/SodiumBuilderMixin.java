package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.ViewWork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkBuilder", remap = false)
public abstract class SodiumBuilderMixin {
	@ModifyReturnValue(method = "getThreadCount", at = @At("RETURN"))
	private static int couchcraft$capacity(int value) {
		ViewWork.capacity(value);
		return value;
	}

	@ModifyExpressionValue(method = "getTotalRemainingDuration",
		at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/executor/ChunkJobQueue;getJobDurationSum()J"))
	private long couchcraft$backlog(long nanos) {
		ViewWork.current().backlog(nanos);
		return nanos;
	}

	// Sodium budgets the amount of work submitted each frame using the worker count.
	@ModifyExpressionValue(method = {"getTotalRemainingDuration", "getBusyFraction", "getTotalThreadCount"},
		at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"), require = 3)
	private int couchcraft$effectiveWorkers(int count) {
		return Math.min(count, ViewWork.current().limit());
	}
}
