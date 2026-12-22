package dev.couchcraft.mixin;

import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
	// Keep the shared debug state intact. Only suppress drawing in guest views.
	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void couchcraft$skipGuestOverlay(CallbackInfo ci) {
		if (Couch.isGuestActive() && !CouchConfig.get().debugPerPlayer) ci.cancel();
	}

	@Inject(method = "showDebugScreen", at = @At("HEAD"), cancellable = true)
	private void couchcraft$keepGuestCrosshair(CallbackInfoReturnable<Boolean> cir) {
		if (Couch.isGuestActive() && !CouchConfig.get().debugPerPlayer) cir.setReturnValue(false);
	}
}
