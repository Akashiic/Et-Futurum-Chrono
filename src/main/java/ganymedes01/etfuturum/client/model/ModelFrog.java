package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityFrog;

import java.util.Map;

public class ModelFrog extends AnimatedModel<EntityFrog> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("frog");

	public ModelFrog() {
		super(48, 48);
		AnimatedPart modelRoot = root.child("root", 0, 24, 0);
		AnimatedPart body = modelRoot.child("body", 0, -2, 4).box(3, 1, -3.5F, -2, -8, 7, 3, 9).box(23, 22, -3.5F, -1, -8, 7, 0, 9);
		AnimatedPart head = body.child("head", 0, -2, -1).box(23, 13, -3.5F, -1, -7, 7, 0, 9).box(0, 13, -3.5F, -2, -7, 7, 3, 9);
		AnimatedPart eyes = head.child("eyes", -0.5F, 0, 2);
		eyes.child("right_eye", -1.5F, -3, -6.5F).box(0, 0, -1.5F, -1, -1.5F, 3, 2, 3);
		eyes.child("left_eye", 2.5F, -3, -6.5F).box(0, 5, -1.5F, -1, -1.5F, 3, 2, 3);
		body.child("croaking_body", 0, -1, -5).box(26, 5, -3.5F, -0.1F, -2.9F, 7, 2, 3, -0.1F);
		body.child("tongue", 0, -1.01F, 1).box(17, 13, -2, 0, -7.1F, 4, 0, 7);
		AnimatedPart leftArm = body.child("left_arm", 4, -1, -6.5F).box(0, 32, -1, 0, -1, 2, 3, 3);
		leftArm.child("left_hand", 0, 3, -1).box(18, 40, -4, 0.01F, -4, 8, 0, 8);
		AnimatedPart rightArm = body.child("right_arm", -4, -1, -6.5F).box(0, 38, -1, 0, -1, 2, 3, 3);
		rightArm.child("right_hand", 0, 3, 0).box(2, 40, -4, 0.01F, -5, 8, 0, 8);
		AnimatedPart leftLeg = modelRoot.child("left_leg", 3.5F, -3, 4).box(14, 25, -1, 0, -2, 3, 3, 4);
		leftLeg.child("left_foot", 2, 3, 0).box(2, 32, -4, 0.01F, -4, 8, 0, 8);
		AnimatedPart rightLeg = modelRoot.child("right_leg", -3.5F, -3, 4).box(0, 25, -2, 0, -2, 3, 3, 4);
		rightLeg.child("right_foot", -2, 3, 0).box(18, 32, -4, 0.01F, -4, 8, 0, 8);
	}

	@Override
	protected void animate(EntityFrog frog, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		ANIMATIONS.get("jump").apply(root, frog.jumpAnimation, age);
		ANIMATIONS.get("croak").apply(root, frog.croakAnimation, age);
		ANIMATIONS.get("tongue").apply(root, frog.tongueAnimation, age);
		if (frog.isInWater()) {
			ANIMATIONS.get("swim").applyWalk(root, limbSwing, limbSwingAmount, 1, 2.5F);
		} else {
			ANIMATIONS.get("walk").applyWalk(root, limbSwing, limbSwingAmount, 1.5F, 2.5F);
		}
		ANIMATIONS.get("idle_water").apply(root, frog.swimIdleAnimation, age);
		root.get("croaking_body").showModel = frog.croakAnimation.isStarted();
	}
}
