package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityVex;
import net.minecraft.util.MathHelper;

public class ModelVex extends AnimatedModel<EntityVex> {

	private static final float ARM_SPEED = 5.5F * RADIANS;
	private static final float WING_SPEED = 45.836624F * RADIANS;
	private static final float WING_ANGLE = 63 * RADIANS;
	private static final float WING_SWING = 16.2F * RADIANS;
	private static final float WING_TILT = 27 * RADIANS;

	public ModelVex() {
		super(32, 32);
		AnimatedPart all = root.child("root", 0, -2.5F, 0);
		all.child("head", 0, 20, 0).box(0, 0, -2.5F, -5, -2.5F, 5, 5, 5);
		AnimatedPart body = all.child("body", 0, 20, 0).box(0, 10, -1.5F, 0, -1, 3, 4, 2).box(0, 16, -1.5F, 1, -1, 3, 5, 2, -0.2F);
		body.child("right_arm", -1.75F, 0.25F, 0).box(23, 0, -1.25F, -0.5F, -1, 2, 4, 2, -0.1F);
		body.child("left_arm", 1.75F, 0.25F, 0).box(23, 6, -0.75F, -0.5F, -1, 2, 4, 2, -0.1F);
		body.child("left_wing", 0.5F, 1, 1).mirroredBox(16, 14, 0, 0, 0, 0, 5, 8, 0);
		body.child("right_wing", -0.5F, 1, 1).box(16, 14, 0, 0, 0, 0, 5, 8);
	}

	@Override
	protected void animate(EntityVex vex, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		AnimatedPart head = root.get("head");
		head.rotateAngleY = headYaw * RADIANS;
		head.rotateAngleX = headPitch * RADIANS;

		AnimatedPart rightArm = root.get("right_arm");
		AnimatedPart leftArm = root.get("left_arm");
		float bob = MathHelper.cos(age * ARM_SPEED) * 0.1F;
		rightArm.rotateAngleZ = 36 * RADIANS + bob;
		leftArm.rotateAngleZ = -rightArm.rotateAngleZ;
		if (vex.isCharging()) {
			boolean armed = vex.getHeldItem() != null;
			raiseArm(rightArm, 1, armed, bob);
			if (!armed) {
				raiseArm(leftArm, -1, false, bob);
			}
		} else {
			root.get("body").rotateAngleX = 9 * RADIANS;
		}

		AnimatedPart leftWing = root.get("left_wing");
		AnimatedPart rightWing = root.get("right_wing");
		leftWing.rotateAngleX = rightWing.rotateAngleX = WING_TILT;
		leftWing.rotateAngleY = WING_ANGLE + MathHelper.cos(age * WING_SPEED) * WING_SWING;
		rightWing.rotateAngleY = -leftWing.rotateAngleY;
		leftWing.rotateAngleZ = -WING_TILT;
		rightWing.rotateAngleZ = WING_TILT;
	}

	private static void raiseArm(AnimatedPart arm, int side, boolean armed, float bob) {
		arm.rotateAngleX = (armed ? 210 : -70) * RADIANS;
		arm.rotateAngleY = side * 15 * RADIANS;
		arm.rotateAngleZ = -side * (27 * RADIANS + bob);
	}

	/**
	 * Moves what is drawn next into the right hand.
	 */
	public void moveToHand(float scale) {
		root.get("root").postRender(scale);
		root.get("body").postRender(scale);
		root.get("right_arm").postRender(scale);
	}
}
