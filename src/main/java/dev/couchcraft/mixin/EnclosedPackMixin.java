package dev.couchcraft.mixin;

import com.google.common.collect.ImmutableList;
import dev.couchcraft.render.DerivativeViews;
import java.nio.file.Path;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.ShaderPack", remap = false)
abstract class EnclosedPackMixin {
    @Inject(method = "<init>(Ljava/nio/file/Path;Ljava/util/Map;Lcom/google/common/collect/ImmutableList;Z)V",
            at = @At("RETURN"))
    private void couchcraft$packLoaded(Path directory, Map<?, ?> options, ImmutableList<?> defines,
                                       boolean zip, CallbackInfo ci) {
        DerivativeViews.finish(directory, this);
    }
}
