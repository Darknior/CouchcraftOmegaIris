package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.render.DerivativeViews;
import java.nio.file.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.include.IncludeGraph", remap = false)
abstract class EnclosedSourceMixin {
    @ModifyReturnValue(method = "readFile", at = @At("RETURN"))
    private static String couchcraft$derivative(String source, Path file) {
        return DerivativeViews.transform(file, source);
    }
}
