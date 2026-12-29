package dev.couchcraft.mixin;

import dev.couchcraft.profile.TravelInventory;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
abstract class InventoryProfileMixin {
    @Unique private final TravelInventory couchcraft$bags=new TravelInventory();

    @Inject(method="placeNewPlayer",at=@At("HEAD"))
    private void couchcraft$load(Connection connection,ServerPlayer player,CommonListenerCookie cookie,CallbackInfo ci){
        couchcraft$bags.enter((PlayerList)(Object)this,player);
    }
    @Inject(method="save",at=@At("HEAD"))
    private void couchcraft$save(ServerPlayer player,CallbackInfo ci){couchcraft$bags.save(player);}
    @Inject(method="remove",at=@At("RETURN"))
    private void couchcraft$remove(ServerPlayer player,CallbackInfo ci){couchcraft$bags.leave(player);}
}
