package dev.couchcraft.mixin;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.ViewWork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Couch.class, remap = false)
public abstract class ViewCountMixin {
	@Inject(method = "updateLayout", at = @At("HEAD"))
	private static void couchcraft$views(CallbackInfo ci) {
		ViewWork.players(Couch.contexts().size());
	}
}
