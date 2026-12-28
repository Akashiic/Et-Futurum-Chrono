package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityParrot;
import net.minecraft.util.MathHelper;

public class ModelParrot extends AnimatedModel<EntityParrot> {

	private static final float WING_ANGLE = 0.0873F;
	private static final float PI = (float) Math.PI;
	private static final float SITTING_HEIGHT = 1.9F;

	private final AnimatedPart head, body, tail, leftWing, rightWing, leftLeg, rightLeg;

	public ModelParrot() {
		super(32, 32);
		body = root.child("body", 0, 16.5F, -3, 0.4937F).box(2, 8, -1.5F, 0, -1.5F, 3, 6, 3);
		tail = root.child("tail", 0, 21.07F, 1.16F, 1.015F).box(22, 1, -1.5F, -1, -1, 3, 4, 1);
		leftWing = root.child("left_wing", 1.5F, 16.94F, -2.76F, -0.6981F, -PI, 0).box(19, 8, -0.5F, 0, -1.5F, 1, 5, 3);
		rightWing = root.child("right_wing", -1.5F, 16.94F, -2.76F, -0.6981F, -PI, 0).box(19, 8, -0.5F, 0, -1.5F, 1, 5, 3);
		head = root.child("head", 0, 15.69F, -2.76F).box(2, 2, -1, -1.5F, -1, 2, 3, 2);
		head.child("forehead", 0, -2, -1).box(10, 0, -1, -0.5F, -2, 2, 1, 4);
		head.child("inner_beak", 0, -0.5F, -1.5F).box(11, 7, -0.5F, -1, -0.5F, 1, 2, 1);
		head.child("outer_beak", 0, -1.75F, -2.45F).box(16, 7, -0.5F, 0, -0.5F, 1, 2, 1);
		head.child("feather", 0, -2.15F, 0.15F, -0.2214F).box(2, 18, 0, -4, -2, 0, 5, 4);
		leftLeg = root.child("left_leg", 1, 22, -1.05F, -0.0299F).box(14, 18, -0.5F, 0, -0.5F, 1, 2, 1);
		rightLeg = root.child("right_leg", -1, 22, -1.05F, -0.0299F).box(14, 18, -0.5F, 0, -0.5F, 1, 2, 1);
	}

	@Override
	protected void animate(EntityParrot parrot, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float flapAngle = parrot.getFlapAngle(age - parrot.ticksExisted);
		if (parrot.isDancing()) {
			dance(age, flapAngle);
			return;
		}
		turnHead(headYaw, headPitch);
		if (parrot.isSitting()) {
			sit();
			return;
		}
		if (parrot.isFlying()) {
			leftLeg.rotateAngleX += PI * 2 / 9;
			rightLeg.rotateAngleX += PI * 2 / 9;
		} else {
			float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
			leftLeg.rotateAngleX += swing;
			rightLeg.rotateAngleX -= swing;
		}
		moveBody(limbSwing, limbSwingAmount, flapAngle);
	}

	/**
	 * Call it while the player is rendered.
	 */
	public void renderOnShoulder(float limbSwing, float limbSwingAmount, float headYaw, float headPitch, float scale) {
		root.resetAll();
		turnHead(headYaw, headPitch);
		moveBody(limbSwing, limbSwingAmount, 0);
		root.render(scale);
	}

	private void turnHead(float yaw, float pitch) {
		head.rotateAngleX = pitch * RADIANS;
		head.rotateAngleY = yaw * RADIANS;
	}

	private void moveBody(float limbSwing, float limbSwingAmount, float flapAngle) {
		moveUpperBody(0, flapAngle * 0.3F);
		leftLeg.rotationPointY += flapAngle * 0.3F;
		rightLeg.rotationPointY += flapAngle * 0.3F;
		tail.rotateAngleX += MathHelper.cos(limbSwing * 0.6662F) * 0.3F * limbSwingAmount;
		spreadWings(flapAngle);
	}

	private void moveUpperBody(float x, float y) {
		for (AnimatedPart part : new AnimatedPart[]{head, body, tail, leftWing, rightWing}) {
			part.rotationPointX += x;
			part.rotationPointY += y;
		}
	}

	private void spreadWings(float angle) {
		leftWing.rotateAngleZ = -WING_ANGLE - angle;
		rightWing.rotateAngleZ = WING_ANGLE + angle;
	}

	private void sit() {
		moveUpperBody(0, SITTING_HEIGHT);
		spreadWings(0);
		tail.rotateAngleX += PI / 6;
		for (AnimatedPart leg : new AnimatedPart[]{leftLeg, rightLeg}) {
			leg.rotationPointY += SITTING_HEIGHT;
			leg.rotateAngleX += PI / 2;
		}
	}

	private void dance(float age, float flapAngle) {
		moveUpperBody(MathHelper.cos(age), MathHelper.sin(age));
		spreadWings(flapAngle);
		head.rotateAngleZ = MathHelper.sin(age) * 0.4F;
		leftLeg.rotateAngleZ = -PI / 9;
		rightLeg.rotateAngleZ = PI / 9;
	}
}
