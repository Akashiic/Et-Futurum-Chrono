package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Newer versions lift the legs of riders a bit more.
 */
@Mixin(ModelBiped.class)
public abstract class MixinModelBiped extends ModelBase {

	@Unique
	private static final float etfuturum$OLD_RIDING_PITCH = -((float) Math.PI * 2F / 5F);
	@Unique
	private static final float etfuturum$RIDING_PITCH = -1.4137167F;
	@Unique
	private static final float etfuturum$RIDING_ROLL = 0.07853982F;

	@Shadow
	public ModelRenderer bipedRightLeg;
	@Shadow
	public ModelRenderer bipedLeftLeg;
	@Unique
	private boolean etfuturum$areLegsRolled;

	@Inject(method = "setRotationAngles", at = @At("RETURN"))
	private void etfuturum$liftLegs(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (isRiding && bipedRightLeg.rotateAngleX == etfuturum$OLD_RIDING_PITCH) {
			bipedRightLeg.rotateAngleX = bipedLeftLeg.rotateAngleX = etfuturum$RIDING_PITCH;
			bipedRightLeg.rotateAngleZ = etfuturum$RIDING_ROLL;
			bipedLeftLeg.rotateAngleZ = -etfuturum$RIDING_ROLL;
			etfuturum$areLegsRolled = true;
		} else if (etfuturum$areLegsRolled) {
			bipedRightLeg.rotateAngleZ = bipedLeftLeg.rotateAngleZ = 0;
			etfuturum$areLegsRolled = false;
		}
	}
}
