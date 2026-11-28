package dev.temim.domumcontinuityfix.mixin;

import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel;
import net.minecraft.client.resources.model.BakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "me.pepperbell.continuity.client.model.EmissiveBakedModel", remap = false)
public abstract class EmissiveBakedModelMixin {
    @Inject(method = "isVanillaAdapter()Z", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void domumcontinuityfix$useNeoForgePathForDomum(CallbackInfoReturnable<Boolean> cir) {
        BakedModel direct = ((ForwardingBakedModel) (Object) this).getWrappedModel();

        BakedModel inner = direct;
        for (int depth = 0; depth < 16 && inner instanceof WrapperBakedModel wrapper; depth++) {
            inner = wrapper.getWrappedModel();
        }

        if (inner != null && inner.getClass().getName().startsWith("com.ldtteam.domumornamentum.")) {
            cir.setReturnValue(!(direct instanceof FabricBakedModel fabric) || fabric.isVanillaAdapter());
        }
    }
}
