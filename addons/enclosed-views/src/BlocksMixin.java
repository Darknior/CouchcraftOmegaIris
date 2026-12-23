package lab.probe;
import lab.walk.Enclosure;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientLevel.class)
public abstract class BlocksMixin {
 @Inject(method="sendBlockUpdated",at=@At("HEAD"))
 private void onChange(BlockPos pos,BlockState was,BlockState now,int flags,CallbackInfo ci){
   if(was!=now)Enclosure.invalidate(pos);
 }
}
