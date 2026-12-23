package lab.probe;
import lab.walk.Enclosure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.irisshaders.iris.shadows.ShadowRenderer;

@Mixin(value=ShadowRenderer.class,remap=false)
public abstract class ShadowMixin {
 @Inject(method="renderShadows",at=@At("HEAD"),cancellable=true)
 private void skipEnclosed(CallbackInfo ci){
  if(Enclosure.uniform()==3){ci.cancel();}
 }
}
