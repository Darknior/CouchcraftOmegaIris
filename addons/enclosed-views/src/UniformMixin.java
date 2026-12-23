package lab.probe;
import lab.walk.Enclosure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.irisshaders.iris.uniforms.*;
import net.irisshaders.iris.gl.uniform.*;
import net.irisshaders.iris.shaderpack.properties.PackDirectives;
@Mixin(value=CommonUniforms.class,remap=false)
public abstract class UniformMixin {
 @Inject(method="generalCommonUniforms",at=@At("TAIL"))
 private static void cave(UniformHolder u,FrameUpdateNotifier n,PackDirectives d,CallbackInfo ci){
   u.uniform1i(UniformUpdateFrequency.PER_FRAME,"ccEnclosed",Enclosure::uniform);
 }
}
