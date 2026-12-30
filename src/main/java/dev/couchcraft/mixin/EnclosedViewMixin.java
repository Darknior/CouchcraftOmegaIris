package dev.couchcraft.mixin;

import dev.couchcraft.render.Enclosure;
import dev.couchcraft.render.DerivativeViews;
import net.irisshaders.iris.Iris;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.IrisRenderingPipeline", remap = false)
abstract class EnclosedViewMixin {
    @Inject(method = "beginLevelRendering", at = @At("HEAD"))
    private void couchcraft$sampleView(CallbackInfo ci) {
        Enclosure.begin(DerivativeViews.supports(Iris.getCurrentPack().orElse(null)));
    }


    @Inject(method = "finalizeLevelRendering", at = @At("RETURN"))
    private void couchcraft$endView(CallbackInfo ci) {
        Enclosure.begin(false);
    }
}
