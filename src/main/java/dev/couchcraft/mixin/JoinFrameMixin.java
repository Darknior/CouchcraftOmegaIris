package dev.couchcraft.mixin;

import dev.couchcraft.context.JoinLoad;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class JoinFrameMixin {
	@Inject(method = "renderFrame", at = @At("HEAD"))
	private void couchcraft$frameTime(CallbackInfo ci) {
		JoinLoad.frame(System.nanoTime() / 1_000_000L);
	}
}
