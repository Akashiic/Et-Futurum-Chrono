package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityStrider;
import net.minecraft.util.MathHelper;

public class ModelStrider extends AnimatedModel<EntityStrider> {

	private static final float WALK_SPEED = 1.5F;
	private static final float MAX_WALK_AMOUNT = 0.25F;

	private final boolean baby;
	private final AnimatedPart body, leftLeg, rightLeg;

	public ModelStrider(boolean baby) {
		super(baby ? 32 : 64, baby ? 32 : 128);
		this.baby = baby;
		if (baby) {
			body = root.child("body", 0, 17.25F, 0).box(0, 0, -3.5F, -3.75F, -4, 7, 7, 8);
			rightLeg = root.child("right_leg", -1.5F, 20, 0).box(0, 24, -1, 0, -1, 2, 4, 2);
			leftLeg = root.child("left_leg", 1.5F, 20, 0).box(8, 24, -1, 0, -1, 2, 4, 2);
			body.child("front_bristle", 0, -4.25F, -2).box(0, 15, -3.5F, -2.5F, 0, 7, 3, 0);
			body.child("middle_bristle", 0, -4.25F, 0).box(0, 18, -3.5F, -2.5F, 0, 7, 3, 0);
			body.child("back_bristle", 0, -4.25F, 2).box(0, 21, -3.5F, -2.5F, 0, 7, 3, 0);
		} else {
			body = root.child("body", 0, 2, 0).box(0, 0, -8, -6, -8, 16, 14, 16);
			rightLeg = root.child("right_leg", -4, 8, 0).box(0, 32, -2, 0, -2, 4, 16, 4);
			leftLeg = root.child("left_leg", 4, 8, 0).box(0, 55, -2, 0, -2, 4, 16, 4);
			body.child("right_bottom_bristle", -8, 4, -8, 0, 0, -70 * RADIANS).mirroredBox(16, 65, -12, 0, 0, 12, 0, 16, 0);
			body.child("right_middle_bristle", -8, -1, -8, 0, 0, -65 * RADIANS).mirroredBox(16, 49, -12, 0, 0, 12, 0, 16, 0);
			body.child("right_top_bristle", -8, -5, -8, 0, 0, -50 * RADIANS).mirroredBox(16, 33, -12, 0, 0, 12, 0, 16, 0);
			body.child("left_top_bristle", 8, -6, -8, 0, 0, 50 * RADIANS).box(16, 33, 0, 0, 0, 12, 0, 16);
			body.child("left_middle_bristle", 8, -2, -8, 0, 0, 65 * RADIANS).box(16, 49, 0, 0, 0, 12, 0, 16);
			body.child("left_bottom_bristle", 8, 3, -8, 0, 0, 70 * RADIANS).box(16, 65, 0, 0, 0, 12, 0, 16);
		}
	}

	@Override
	protected void animate(EntityStrider strider, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float amount = Math.min(limbSwingAmount, MAX_WALK_AMOUNT);
		float swing = limbSwing * WALK_SPEED;
		float step = swing * 0.5F;
		if (strider.riddenByEntity == null) {
			body.rotateAngleX = headPitch * RADIANS;
			body.rotateAngleY = headYaw * RADIANS;
		}
		body.rotateAngleZ = 0.4F * MathHelper.sin(swing) * amount;
		body.rotationPointY -= (baby ? 2 : 4) * MathHelper.cos(swing) * amount;
		leftLeg.rotateAngleX = 2 * MathHelper.sin(step) * amount;
		rightLeg.rotateAngleX = -leftLeg.rotateAngleX;
		leftLeg.rotateAngleZ = 10 * RADIANS * MathHelper.cos(step) * amount;
		rightLeg.rotateAngleZ = -leftLeg.rotateAngleZ;
		leftLeg.rotationPointY -= 4 * MathHelper.sin(step) * amount;
		rightLeg.rotationPointY += 4 * MathHelper.sin(step) * amount;

		float flow = -MathHelper.cos(swing) * amount;
		float first = flow * 0.6F + 0.1F * MathHelper.sin(age * 0.4F);
		float second = flow * 1.2F + 0.1F * MathHelper.sin(age * 0.2F);
		float third = flow * 1.3F - 0.05F * MathHelper.sin(age * 0.4F);
		if (baby) {
			root.get("front_bristle").rotateAngleX += first;
			root.get("middle_bristle").rotateAngleX += second;
			root.get("back_bristle").rotateAngleX += third;
			return;
		}
		for (String side : new String[]{"right", "left"}) {
			root.get(side + "_top_bristle").rotateAngleZ += first;
			root.get(side + "_middle_bristle").rotateAngleZ += second;
			root.get(side + "_bottom_bristle").rotateAngleZ += third;
		}
	}
}
