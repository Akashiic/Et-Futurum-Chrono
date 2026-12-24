package ganymedes01.etfuturum.mixins.early.spear.client;

import ganymedes01.etfuturum.client.model.SpearPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public class MixinModelBiped {

	@Unique
	private float etfuturum$swing;

	@Inject(method = "setRotationAngles", at = @At("HEAD"))
	private void hideSwing(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		ModelBiped model = (ModelBiped) (Object) this;
		etfuturum$swing = model.onGround;
		if (model.onGround > 0 && SpearPose.isHeldBy(entity)) {
			model.onGround = 0;
		}
	}

	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void holdSpear(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		ModelBiped model = (ModelBiped) (Object) this;
		if (SpearPose.isHeldBy(entity)) {
			model.onGround = etfuturum$swing;
			SpearPose.poseArms(model, (EntityLivingBase) entity, limbSwing, limbSwingAmount, age);
		}
	}
}
