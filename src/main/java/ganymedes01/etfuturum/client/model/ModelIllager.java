package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityIllager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class ModelIllager<T extends EntityIllager> extends AnimatedModel<T> {

	private static final float PI = (float) Math.PI;

	public final AnimatedPart head, hat, rightArm, leftArm;
	private final AnimatedPart arms, rightLeg, leftLeg;
	private float partialTicks;

	public ModelIllager() {
		super(64, 64);
		head = root.child("head", 0, 0, 0).box(0, 0, -4, -10, -4, 8, 10, 8);
		hat = head.child("hat", 0, 0, 0).box(32, 0, -4, -10, -4, 8, 12, 8, 0.45F);
		hat.showModel = false;
		head.child("nose", 0, -2, 0).box(24, 0, -1, -1, -6, 2, 4, 2);
		root.child("body", 0, 0, 0).box(16, 20, -4, 0, -3, 8, 12, 6).box(0, 38, -4, 0, -3, 8, 20, 6, 0.5F);
		arms = root.child("arms", 0, 3, -1, -0.75F).box(44, 22, -8, -2, -2, 4, 8, 4).box(40, 38, -4, 2, -2, 8, 4, 4).mirroredBox(44, 22, 4, -2, -2, 4, 8, 4, 0);
		rightLeg = root.child("right_leg", -2, 12, 0).box(0, 22, -2, 0, -2, 4, 12, 4);
		leftLeg = root.child("left_leg", 2, 12, 0).mirroredBox(0, 22, -2, 0, -2, 4, 12, 4, 0);
		rightArm = root.child("right_arm", -5, 2, 0).box(40, 46, -3, -2, -2, 4, 12, 4);
		leftArm = root.child("left_arm", 5, 2, 0).mirroredBox(40, 46, -1, -2, -2, 4, 12, 4, 0);
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	@Override
	protected void animate(T illager, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleY = headYaw * RADIANS;
		head.rotateAngleX = headPitch * RADIANS;
		if (isRiding) {
			rightArm.rotateAngleX = leftArm.rotateAngleX = -PI / 5;
			rightLeg.rotateAngleX = leftLeg.rotateAngleX = -1.4137167F;
			rightLeg.rotateAngleY = PI / 10;
			leftLeg.rotateAngleY = -PI / 10;
			rightLeg.rotateAngleZ = 0.07853982F;
			leftLeg.rotateAngleZ = -0.07853982F;
		} else {
			float step = MathHelper.cos(limbSwing * 0.6662F) * limbSwingAmount;
			rightArm.rotateAngleX = -step;
			leftArm.rotateAngleX = step;
			rightLeg.rotateAngleX = step * 0.7F;
			leftLeg.rotateAngleX = -step * 0.7F;
		}

		EntityIllager.ArmPose pose = illager.getArmPose();
		arms.showModel = pose == EntityIllager.ArmPose.CROSSED;
		rightArm.showModel = leftArm.showModel = !arms.showModel;
		switch (pose) {
			case ATTACKING -> attack(illager.getHeldItem() != null, age);
			case SPELLCASTING -> {
				rightArm.rotationPointX = -5;
				leftArm.rotationPointX = 5;
				rightArm.rotateAngleX = leftArm.rotateAngleX = MathHelper.cos(age * 0.6662F) * 0.25F;
				rightArm.rotateAngleZ = PI * 0.75F;
				leftArm.rotateAngleZ = -PI * 0.75F;
			}
			case BOW_AND_ARROW -> {
				rightArm.rotateAngleX = -PI / 2 + head.rotateAngleX;
				rightArm.rotateAngleY = -0.1F + head.rotateAngleY;
				leftArm.rotateAngleX = -0.9424779F + head.rotateAngleX;
				leftArm.rotateAngleY = -0.4F + head.rotateAngleY;
				leftArm.rotateAngleZ = PI / 2;
			}
			case CROSSBOW_HOLD -> {
				rightArm.rotateAngleX = -PI / 2 + 0.1F + head.rotateAngleX;
				rightArm.rotateAngleY = -0.3F + head.rotateAngleY;
				leftArm.rotateAngleX = -1.5F + head.rotateAngleX;
				leftArm.rotateAngleY = 0.6F + head.rotateAngleY;
			}
			case CROSSBOW_CHARGE -> {
				float charge = MathHelper.clamp_float(illager.getCrossbowCharge(partialTicks), 0, 1);
				rightArm.rotateAngleX = -0.97079635F;
				rightArm.rotateAngleY = -0.8F;
				leftArm.rotateAngleX = -0.97079635F + (-PI / 2 + 0.97079635F) * charge;
				leftArm.rotateAngleY = 0.4F + 0.45F * charge;
			}
			case CELEBRATING -> {
				rightArm.rotateAngleX = leftArm.rotateAngleX = MathHelper.cos(age * 0.6662F) * 0.05F;
				rightArm.rotateAngleZ = 2.670354F;
				leftArm.rotateAngleZ = -PI * 0.75F;
			}
			default -> {
			}
		}
	}

	private void attack(boolean hasWeapon, float age) {
		float swing = MathHelper.sin(onGround * PI);
		float drop = MathHelper.sin((1 - (1 - onGround) * (1 - onGround)) * PI) * 0.4F;
		if (hasWeapon) {
			rightArm.rotateAngleX = -1.8849558F + MathHelper.cos(age * 0.09F) * 0.15F + swing * 2.2F - drop;
			leftArm.rotateAngleX = MathHelper.cos(age * 0.19F) * 0.5F + swing * 1.2F - drop;
			rightArm.rotateAngleY = PI / 20;
			leftArm.rotateAngleY = -PI / 20;
		} else {
			rightArm.rotateAngleX = leftArm.rotateAngleX = -PI / 1.5F + swing * 1.2F - drop;
			leftArm.rotateAngleY = 0.1F - swing * 0.6F;
			rightArm.rotateAngleY = -leftArm.rotateAngleY;
		}
		float bobX = MathHelper.sin(age * 0.067F) * 0.05F;
		float bobZ = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
		rightArm.rotateAngleX += bobX;
		leftArm.rotateAngleX -= bobX;
		rightArm.rotateAngleZ = bobZ;
		leftArm.rotateAngleZ = -bobZ;
	}
}
