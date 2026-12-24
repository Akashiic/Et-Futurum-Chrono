package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * A model with a head, a body and four legs, that walks like most animals do. The parts are named as in newer versions.
 */
public abstract class AnimatedQuadrupedModel<T extends Entity> extends AnimatedModel<T> {

	private static final float WALK_SPEED = 0.6662F;
	private static final float WALK_ANGLE = 1.4F;

	protected AnimatedPart head, body, rightHindLeg, leftHindLeg, rightFrontLeg, leftFrontLeg;

	protected AnimatedQuadrupedModel(int textureWidth, int textureHeight) {
		super(textureWidth, textureHeight);
	}

	/**
	 * Call it once all parts are there.
	 */
	protected void findParts() {
		head = root.get("head");
		body = root.get("body");
		rightHindLeg = root.get("right_hind_leg");
		leftHindLeg = root.get("left_hind_leg");
		rightFrontLeg = root.get("right_front_leg");
		leftFrontLeg = root.get("left_front_leg");
	}

	@Override
	protected void animate(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		float swing = MathHelper.cos(limbSwing * WALK_SPEED) * WALK_ANGLE * limbSwingAmount;
		rightHindLeg.rotateAngleX = swing;
		leftHindLeg.rotateAngleX = -swing;
		rightFrontLeg.rotateAngleX = -swing;
		leftFrontLeg.rotateAngleX = swing;
	}
}
