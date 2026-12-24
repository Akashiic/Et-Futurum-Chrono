package ganymedes01.etfuturum.mixins.early.spear.client;

import ganymedes01.etfuturum.client.model.SpearPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelZombie.class)
public class MixinModelZombie {

	/**
	 * The arms of zombies are only stretched out without a spear.
	 */
	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void holdSpear(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (SpearPose.isHeldBy(entity)) {
			SpearPose.poseArms((ModelBiped) (Object) this, (EntityLivingBase) entity, limbSwing, limbSwingAmount, age);
		}
	}
}
