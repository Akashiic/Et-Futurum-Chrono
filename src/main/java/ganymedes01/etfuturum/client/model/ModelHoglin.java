package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.IHoglin;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MathHelper;

/**
 * For zoglins as well.
 */
public class ModelHoglin<T extends EntityLiving & IHoglin> extends AnimatedModel<T> {

	private static final float HEAD_ANGLE = 50 * RADIANS;
	private static final float HEADBUTT_ANGLE = -20 * RADIANS;
	private static final float LEG_SPEED = 1.2F;

	private final boolean baby;
	private final AnimatedPart head, rightEar, leftEar, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg;

	public ModelHoglin(boolean baby) {
		super(baby ? 64 : 128, 64);
		this.baby = baby;
		AnimatedPart body = root.child("body", 0, baby ? 24 : 7, 0);
		if (baby) {
			body.box(0, 16, -4, -14, -7, 8, 8, 14, 0.02F).box(24, 39, 0, -18, -8, 0, 6, 11, 0.02F);
			head = root.child("head", 0, 13, -7, HEAD_ANGLE).box(0, 0, -5, -2.2605F, -10.547F, 10, 4, 12)
					.box(44, 29, -7, -4.0981F, -8.4879F, 2, 5, 2).box(52, 29, 5, -4.0981F, -8.4879F, 2, 5, 2);
			rightEar = head.child("right_ear", -5, -1, -1.5F, 0, 0, -50 * RADIANS).box(32, 5, -5.1F, -0.5F, -2, 6, 1, 4);
			leftEar = head.child("left_ear", 5, -1, -1.5F, 0, 0, 50 * RADIANS).mirroredBox(32, 0, -0.9F, -0.5F, -2, 6, 1, 4, 0);
			rightHindLeg = root.child("right_hind_leg", -2.5F, 18, 4.5F).box(0, 47, -1.5F, 0, -1.5F, 3, 6, 3);
			leftHindLeg = root.child("left_hind_leg", 2.5F, 18, 4.5F).box(12, 47, -1.5F, 0, -1.5F, 3, 6, 3);
			rightFrontLeg = root.child("right_front_leg", -2.5F, 18, -4.5F).box(0, 38, -1.5F, 0, -1.5F, 3, 6, 3);
			leftFrontLeg = root.child("left_front_leg", 2.5F, 18, -4.5F).box(12, 38, -1.5F, 0, -1.5F, 3, 6, 3);
		} else {
			body.box(1, 1, -8, -7, -13, 16, 14, 26);
			body.child("mane", 0, -14, -7).box(90, 33, 0, 0, -9, 0, 10, 19, 0.001F);
			head = root.child("head", 0, 2, -12, HEAD_ANGLE).box(61, 1, -7, -3, -19, 14, 6, 19);
			rightEar = head.child("right_ear", -6, -2, -3, 0, 0, -40 * RADIANS).box(1, 1, -6, -1, -2, 6, 1, 4);
			leftEar = head.child("left_ear", 6, -2, -3, 0, 0, 40 * RADIANS).box(1, 6, 0, -1, -2, 6, 1, 4);
			head.child("right_horn", -7, 2, -12).box(10, 13, -1, -11, -1, 2, 11, 2);
			head.child("left_horn", 7, 2, -12).box(1, 13, -1, -11, -1, 2, 11, 2);
			rightFrontLeg = root.child("right_front_leg", -4, 10, -8.5F).box(66, 42, -3, 0, -3, 6, 14, 6);
			leftFrontLeg = root.child("left_front_leg", 4, 10, -8.5F).box(41, 42, -3, 0, -3, 6, 14, 6);
			rightHindLeg = root.child("right_hind_leg", -5, 13, 10).box(21, 45, -2.5F, 0, -2.5F, 5, 11, 5);
			leftHindLeg = root.child("left_hind_leg", 5, 13, 10).box(0, 45, -2.5F, 0, -2.5F, 5, 11, 5);
		}
	}

	@Override
	protected void animate(T hoglin, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float flap = limbSwingAmount * MathHelper.sin(limbSwing);
		rightEar.rotateAngleZ = -40 * RADIANS - flap;
		leftEar.rotateAngleZ = 40 * RADIANS + flap;
		head.rotateAngleY = headYaw * RADIANS;
		int duration = IHoglin.ATTACK_ANIMATION_DURATION;
		float headbutt = 1 - Math.abs(duration - 2 * hoglin.getAttackAnimationTicks()) / (float) duration;
		head.rotateAngleX = HEAD_ANGLE + (HEADBUTT_ANGLE - HEAD_ANGLE) * headbutt;
		if (baby) {
			head.rotationPointY += headbutt * 2.5F;
		}
		float step = MathHelper.cos(limbSwing) * LEG_SPEED * limbSwingAmount;
		rightFrontLeg.rotateAngleX = leftHindLeg.rotateAngleX = step;
		leftFrontLeg.rotateAngleX = rightHindLeg.rotateAngleX = -step;
	}
}
