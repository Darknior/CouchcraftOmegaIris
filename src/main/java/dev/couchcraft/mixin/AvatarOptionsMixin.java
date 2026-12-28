package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.profile.Looks;
import net.minecraft.client.Options;
import net.minecraft.server.level.ClientInformation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Options.class)
abstract class AvatarOptionsMixin {
    @ModifyReturnValue(method="buildPlayerInformation", at=@At("RETURN"))
    private ClientInformation couchcraft$personalize(ClientInformation info) {
        var owner=Couch.current();
        if(owner==null) return info;
        var id=owner.localId();
        int mask=Looks.mask(id,info.modelCustomisation());
        var hand=Looks.hand(id,info.mainHand());
        if(mask==info.modelCustomisation() && hand==info.mainHand()) return info;
        return new ClientInformation(info.language(),info.viewDistance(),info.chatVisibility(),
            info.chatColors(),mask,hand,info.textFilteringEnabled(),info.allowsListing(),info.particleStatus());
    }
}
