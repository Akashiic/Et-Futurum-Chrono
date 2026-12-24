package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.MathHelper;

/**
 * Small donkeys and mules. The other parts are attached to the body, so they turn with it.
 */
public class ModelBabyDonkey extends ModelEquine {

	private static final float NECK_ANGLE = PI / 8;
	private static final float EAR_ANGLE = 0.48F;

	private float rearing;

	public ModelBabyDonkey() {
		body = root.child("body", 1, 14, 0).box(0, 13, -5, -3, -7, 8, 6, 14);
		tail = body.child("tail", 0, -1.5F, 6.5F);
		tail.child("tail_hair", 0, 0, 0, -0.7418F).box(24, 33, -2.5F, -1, -0.5F, 3, 3, 8);
		leftHindLeg = addLeg("left_hind_leg", 12, 44, 2.25F, 5.25F);
		rightHindLeg = addLeg("right_hind_leg", 0, 44, -2.4F, 5.4F);
		leftFrontLeg = addLeg("left_front_leg", 12, 33, 2.4F, -5.3F);
		rightFrontLeg = addLeg("right_front_leg", 0, 33, -2.4F, -5.4F);
		head = body.child("head", 0, -3, -5);
		head.child("neck", 0, 0, 0, NECK_ANGLE).box(30, 9, -3, -6, -3, 4, 8, 4);
		head.child("face", 0, -6, -2, NECK_ANGLE).box(0, 0, -4, -3.6F, -8.4F, 6, 4, 9);
		head.child("left_ear", 2, -8.5F, -4, EAR_ANGLE, 0, EAR_ANGLE).box(0, 0, -2, -6.5F, -0.3F, 2, 7, 1);
		head.child("right_ear", -2, -8.5F, -4, EAR_ANGLE, 0, -EAR_ANGLE).mirroredBox(22, 0, -2, -6.5F, -0.3F, 2, 7, 1, 0);
		rearingHindAngle = PI / 3;
		rearingFrontAngle = 0;
		rearingFrontRise = 1;
		rearingFrontShift = 0.5F;
		tailAngle = -PI / 12;
		tailShift = 0.5F;
	}

	private AnimatedPart addLeg(String name, int u, int v, float x, float z) {
		return body.child(name, x, 3.5F, z).box(u, v, -2.5F, -1.5F, -1.5F, 3, 8, 3);
	}

	@Override
	protected void animate(EntityHorse horse, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		super.animate(horse, limbSwing, limbSwingAmount, age, headYaw, headPitch);
		leftHindLeg.rotationPointY = rightHindLeg.rotationPointY = Utils.lerp(rearing, leftHindLeg.rotationPointY, -0.3F);
	}

	/**
	 * They never look up or down.
	 */
	@Override
	protected float getHeadAngle(float pitch, float eating, float rearing, float feeding, float age) {
		return -PI / 12 * rearing + eating * (PI / 2 + MathHelper.sin(age) * 0.05F) + (1 - Math.max(rearing, eating)) * feeding * MathHelper.sin(age) * 0.05F;
	}

	@Override
	protected void moveHead(float eating, float rearing) {
		this.rearing = rearing;
		head.rotationPointY = Utils.lerp(eating, head.rotationPointY, -1.2F);
		head.rotationPointZ = Utils.lerp(rearing, head.rotationPointZ, -3.6F);
	}
}
