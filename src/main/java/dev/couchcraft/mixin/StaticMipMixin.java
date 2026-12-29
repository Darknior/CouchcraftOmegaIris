package dev.couchcraft.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.GpuTexture;
import dev.couchcraft.render.MipCache;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteContents.class)
public abstract class StaticMipMixin implements MipCache.Entry {
    @Shadow private NativeImage[] byMipLevel;
    @Shadow @Final private NativeImage originalImage;
    @Shadow public abstract boolean isAnimated();
    @Shadow public abstract void increaseMipLevel(int levels);
    @Unique private long couchcraft$upload;
    @Unique private int couchcraft$levels;

    @Inject(method="uploadFirstFrame", at=@At("HEAD"))
    private void couchcraft$restore(GpuTexture texture, int level, CallbackInfo ci) {
        if (couchcraft$levels > 0 && byMipLevel.length == 1)
            increaseMipLevel(couchcraft$levels);
    }

    @Inject(method="uploadFirstFrame", at=@At("RETURN"))
    private void couchcraft$retain(GpuTexture texture, int level, CallbackInfo ci) {
        if (level != byMipLevel.length-1 || level == 0 || isAnimated()
                || originalImage.getWidth() < 128 || originalImage.getHeight() < 128
                || Boolean.getBoolean("couchcraft.keepMips")) return;
        if (couchcraft$upload == 0) MipCache.add(this);
        couchcraft$upload = System.nanoTime();
    }

    @Inject(method="close", at=@At("HEAD"))
    private void couchcraft$forget(CallbackInfo ci) { couchcraft$upload = 0; }

    @Override public long lastUpload() { return couchcraft$upload; }

    @Override public long discardCopies() {
        if (couchcraft$upload == 0) return 0;
        couchcraft$upload = 0;
        NativeImage[] old = byMipLevel;
        if (old.length < 2 || old[0] != originalImage) return 0;
        couchcraft$levels = old.length-1;
        byMipLevel = new NativeImage[]{originalImage};
        long bytes = 0;
        for (int i=1; i<old.length; i++) {
            if (old[i] == originalImage) continue;
            bytes += (long)old[i].getWidth()*old[i].getHeight()*4;
            old[i].close();
        }
        return bytes;
    }
}
