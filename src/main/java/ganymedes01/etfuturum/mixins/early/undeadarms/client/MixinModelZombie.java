package ganymedes01.etfuturum.mixins.early.undeadarms.client;

import ganymedes01.etfuturum.client.model.SpearPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Zombies lift their arms higher before they hit, and small ones let them hang when they hold something. The arms of skeletons hang down too until they see a target.
 */
@Mixin(ModelZombie.class)
public abstract class MixinModelZombie extends ModelBiped {

	@Unique
	private static final float etfuturum$PI = (float) Math.PI;

	@Inject(method = "setRotationAngles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBiped;setRotationAngles(FFFFFFLnet/minecraft/entity/Entity;)V", shift = At.Shift.AFTER), cancellable = true)
	private void etfuturum$poseArms(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (SpearPose.isHeldBy(entity)) {
			return; // Has a pose of its own
		}
		if (entity instanceof EntitySkeleton) {
			// Without a bow, angry skeletons hold their arms like zombies of this version
			if (aimedBow || !entity.isEating()) {
				ci.cancel();
			}
		} else if (entity instanceof EntityZombie || entity instanceof EntityGiantZombie) {
			EntityLivingBase zombie = (EntityLivingBase) entity;
			boolean areArmsUp = !zombie.isChild() || zombie.getHeldItem() == null;
			int side = areArmsUp ? 1 : -1;
			float swing = side * MathHelper.sin(onGround * etfuturum$PI);
			float swingEnd = MathHelper.sin((1 - (1 - onGround) * (1 - onGround)) * etfuturum$PI);
			float height = areArmsUp ? -etfuturum$PI / (entity.isEating() ? 1.5F : 2.25F) : 0;
			bipedRightArm.rotateAngleX = bipedLeftArm.rotateAngleX = height + swing * 1.2F - swingEnd * 0.4F;
			bipedLeftArm.rotateAngleY = side * (0.1F - swing * 0.6F);
			bipedRightArm.rotateAngleY = -bipedLeftArm.rotateAngleY;
			bipedRightArm.rotateAngleZ = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
			bipedLeftArm.rotateAngleZ = -bipedRightArm.rotateAngleZ;
			float bob = MathHelper.sin(age * 0.067F) * 0.05F;
			bipedRightArm.rotateAngleX += bob;
			bipedLeftArm.rotateAngleX -= bob;
			ci.cancel();
		}
	}
}
