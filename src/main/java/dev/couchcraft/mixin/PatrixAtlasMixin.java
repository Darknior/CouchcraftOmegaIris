package dev.couchcraft.mixin;

import java.util.Set;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpriteResourceLoader.class)
public interface PatrixAtlasMixin {
    @ModifyExpressionValue(method = "lambda$create$0", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;"))
    private static NativeImage couchcraft$fitConnectedTiles(NativeImage image, Set<?> types, Identifier id, Resource resource) {
        if (!id.getPath().contains("ctm/patrix/")) return image;
        String pack = resource.sourcePackId();
        int scale;
        if (pack.startsWith("file/Patrix_26.3_256x_")) scale = 4;
        else if (pack.startsWith("file/Patrix_26.3_128x_")) scale = 2;
        else return image;
        int w = image.getWidth(), h = image.getHeight();
        if (w < 64 * scale || h % scale != 0 || w % scale != 0) return image;
        // Only shrink connected variants. Iris matches the normal and specular maps to this frame size.
        try (image) {
            NativeImage tile = new NativeImage(image.format(), w / scale, h / scale, false);
            try {
                image.resizeSubRectTo(0, 0, w, h, tile);
                return tile;
            } catch (Throwable failure) {
                tile.close();
                throw failure;
            }
        }
    }
}
