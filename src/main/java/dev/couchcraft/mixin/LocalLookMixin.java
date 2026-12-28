package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.profile.Looks;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerInfo.class)
abstract class LocalLookMixin {
    @ModifyReturnValue(method="getSkin",at=@At("RETURN"))
    private PlayerSkin couchcraft$look(PlayerSkin original) {
        return Looks.local(((PlayerInfo)(Object)this).getProfile().id(),original);
    }
}
