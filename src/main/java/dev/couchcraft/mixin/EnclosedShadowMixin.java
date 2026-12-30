package dev.couchcraft.mixin;

import dev.couchcraft.render.Enclosure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shadows.ShadowRenderer", remap = false)
abstract class EnclosedShadowMixin {
    @Inject(method = "renderShadows", at = @At("HEAD"), cancellable = true)
    private void couchcraft$skipSun(CallbackInfo ci) {
        if (Enclosure.uniform() != 0) ci.cancel();
    }
}
