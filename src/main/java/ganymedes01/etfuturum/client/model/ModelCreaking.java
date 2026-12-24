package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityCreaking;

import java.util.Map;

public class ModelCreaking extends AnimatedModel<EntityCreaking> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("creaking");

	/**
	 * @param onlyHead For the eyes, the other parts exist but are empty
	 */
	public ModelCreaking(boolean onlyHead) {
		super(64, 64);
		AnimatedPart bone = root.child("root", 0, 24, 0);
		AnimatedPart upperBody = bone.child("upper_body", -1, -19, 0);
		upperBody.child("head", -3, -11, 0).box(0, 0, -3, -10, -3, 6, 10, 6).box(28, 31, -3, -13, -3, 6, 3, 6).box(12, 40, 3, -13, 0, 9, 14, 0).box(34, 12, -12, -14, 0, 9, 14, 0);
		AnimatedPart body = upperBody.child("body", 0, -7, 1);
		AnimatedPart rightArm = upperBody.child("right_arm", -7, -9.5F, 1.5F);
		AnimatedPart leftArm = upperBody.child("left_arm", 6, -9, 0.5F);
		AnimatedPart leftLeg = bone.child("left_leg", 1.5F, -16, 0.5F);
		AnimatedPart rightLeg = bone.child("right_leg", -1, -17.5F, 0.5F);
		if (!onlyHead) {
			body.box(0, 16, 0, -3, -3, 6, 13, 5).box(24, 0, -6, -4, -3, 6, 7, 5);
			rightArm.box(22, 13, -2, -1.5F, -1.5F, 3, 21, 3).box(46, 0, -2, 19.5F, -1.5F, 3, 4, 3);
			leftArm.box(30, 40, 0, -1, -1.5F, 3, 16, 3).box(52, 12, 0, -5, -1.5F, 3, 4, 3).box(52, 19, 0, 15, -1.5F, 3, 4, 3);
			leftLeg.box(42, 40, -1.5F, 0, -1.5F, 3, 16, 3).box(45, 55, -1.5F, 15.7F, -4.5F, 5, 0, 9);
			rightLeg.box(0, 34, -3, -1.5F, -1.5F, 3, 19, 3).box(45, 46, -5, 17.2F, -4.5F, 5, 0, 9).box(12, 34, -3, -4.5F, -1.5F, 3, 3, 3);
		}
	}

	@Override
	protected void animate(EntityCreaking creaking, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		AnimatedPart head = root.get("head");
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		if (creaking.canMove()) {
			ANIMATIONS.get("walk").applyWalk(root, limbSwing, limbSwingAmount, 1, 1);
		}
		ANIMATIONS.get("attack").apply(root, creaking.attackAnimation, age);
		ANIMATIONS.get("invulnerable").apply(root, creaking.invulnerableAnimation, age);
		ANIMATIONS.get("death").apply(root, creaking.deathAnimation, age);
	}
}
