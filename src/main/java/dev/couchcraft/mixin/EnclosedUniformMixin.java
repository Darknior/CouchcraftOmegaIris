package dev.couchcraft.mixin;

import dev.couchcraft.render.Enclosure;
import net.irisshaders.iris.gl.uniform.UniformHolder;
import net.irisshaders.iris.gl.uniform.UniformUpdateFrequency;
import net.irisshaders.iris.shaderpack.properties.PackDirectives;
import net.irisshaders.iris.uniforms.FrameUpdateNotifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.CommonUniforms", remap = false)
abstract class EnclosedUniformMixin {
    @Inject(method = "generalCommonUniforms", at = @At("TAIL"))
    private static void couchcraft$enclosed(UniformHolder uniforms, FrameUpdateNotifier frames,
                                            PackDirectives directives, CallbackInfo ci) {
        uniforms.uniform1i(UniformUpdateFrequency.PER_FRAME, "ccEnclosedView", Enclosure::uniform);
    }
}
