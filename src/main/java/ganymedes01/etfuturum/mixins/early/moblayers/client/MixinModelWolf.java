package ganymedes01.etfuturum.mixins.early.moblayers.client;

import ganymedes01.etfuturum.client.model.WolfBoxes;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelWolf.class)
public abstract class MixinModelWolf extends ModelBase {

	@Unique
	private static final float etfuturum$SITTING_HIND_LEGS = 22.7F;

	@Shadow
	public ModelRenderer wolfLeg1, wolfLeg2;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void etfuturum$replaceBoxes(CallbackInfo ci) {
		if ((Object) this.getClass() == ModelWolf.class) {
			WolfBoxes.replace((ModelWolf) (Object) this, 0, true);
		}
	}

	@Inject(method = "setLivingAnimations", at = @At("RETURN"))
	private void etfuturum$lowerHindLegs(EntityLivingBase wolf, float limbSwing, float limbSwingAmount, float partialTicks, CallbackInfo ci) {
		if ((Object) this.getClass() == ModelWolf.class && ((EntityWolf) wolf).isSitting()) {
			wolfLeg1.rotationPointY = wolfLeg2.rotationPointY = etfuturum$SITTING_HIND_LEGS;
		}
	}
}
