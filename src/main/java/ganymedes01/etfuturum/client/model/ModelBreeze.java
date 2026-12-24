package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityBreeze;

import java.util.Map;

public class ModelBreeze extends AnimatedModel<EntityBreeze> {

	public enum Layer {
		BODY, EYES, WIND
	}

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("breeze");

	/**
	 * All parts exist in every layer, but the ones that it does not show are empty.
	 */
	public ModelBreeze(Layer layer) {
		super(layer == Layer.WIND ? 128 : 32, layer == Layer.WIND ? 128 : 32);
		AnimatedPart body = root.child("body", 0, 0, 0);
		AnimatedPart rods = body.child("rods", 0, 8, 0);
		AnimatedPart head = body.child("head", 0, 4, 0);
		AnimatedPart windBottom = root.child("wind_body", 0, 0, 0).child("wind_bottom", 0, 24, 0);
		AnimatedPart windMid = windBottom.child("wind_mid", 0, -7, 0);
		AnimatedPart windTop = windMid.child("wind_top", 0, -6, 0);
		if (layer == Layer.BODY) {
			rods.child("rod_1", 2.5981F, -3, 1.5F, -2.7489F, -1.0472F, 3.1416F).box(0, 17, -1, 0, -3, 2, 8, 2);
			rods.child("rod_2", -2.5981F, -3, 1.5F, -2.7489F, 1.0472F, 3.1416F).box(0, 17, -1, 0, -3, 2, 8, 2);
			rods.child("rod_3", 0, -3, -3, 0.3927F, 0, 0).box(0, 17, -1, 0, -3, 2, 8, 2);
		}
		if (layer == Layer.WIND) {
			//From the inside to the outside, so that all of them can be seen
			windBottom.box(1, 83, -2.5F, -7, -2.5F, 5, 7, 5);
			windMid.box(49, 71, -2.5F, -6, -2.5F, 5, 6, 5).box(78, 32, -4, -6, -4, 8, 6, 8).box(74, 28, -6, -6, -6, 12, 6, 12);
			windTop.box(105, 57, -2.5F, -8, -2.5F, 5, 8, 5).box(6, 6, -6, -8, -6, 12, 8, 12).box(0, 0, -9, -8, -9, 18, 8, 18);
		} else {
			head.box(4, 24, -5, -5, -4.2F, 10, 3, 4).box(0, 0, -4, -8, -4, 8, 8, 8);
		}
	}

	@Override
	protected void animate(EntityBreeze breeze, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		ANIMATIONS.get("idle").apply(root, breeze.idleAnimation, age);
		ANIMATIONS.get("shoot").apply(root, breeze.shootAnimation, age);
		ANIMATIONS.get("slide").apply(root, breeze.slideAnimation, age);
		ANIMATIONS.get("slide_back").apply(root, breeze.slideBackAnimation, age);
		ANIMATIONS.get("inhale").apply(root, breeze.inhaleAnimation, age);
		ANIMATIONS.get("jump").apply(root, breeze.jumpAnimation, age);
	}
}
