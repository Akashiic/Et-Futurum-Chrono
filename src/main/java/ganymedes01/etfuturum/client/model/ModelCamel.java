package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityCamel;
import net.minecraft.util.MathHelper;

import java.util.Map;

public class ModelCamel extends AnimatedModel<EntityCamel> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("camel");
	private static final Map<String, KeyframeAnimation> BABY_ANIMATIONS = KeyframeAnimation.load("baby_camel");
	private static final float SADDLE_GROWTH = 0.05F;

	private final Map<String, KeyframeAnimation> animations;
	private final AnimatedPart head;
	private AnimatedPart reins;

	private ModelCamel(boolean baby, boolean saddle) {
		super(baby ? 64 : 128, baby ? 64 : 128);
		animations = baby ? BABY_ANIMATIONS : ANIMATIONS;
		AnimatedPart whole = root.child("root", 0, 0, 0);
		if (baby) {
			addBabyParts(whole);
		} else {
			addParts(whole, saddle);
		}
		head = root.get("head");
	}

	public static ModelCamel createAdult() {
		return new ModelCamel(false, false);
	}

	public static ModelCamel createBaby() {
		return new ModelCamel(true, false);
	}

	/**
	 * Only the saddle and the bridle, which move along with the animations.
	 */
	public static ModelCamel createSaddle() {
		return new ModelCamel(false, true);
	}

	private void addParts(AnimatedPart whole, boolean saddle) {
		AnimatedPart body = whole.child("body", 0, 4, 9.5F);
		body.child("tail", 0, -9, 3.5F);
		AnimatedPart head = body.child("head", 0, -3, -19.5F);
		head.child("left_ear", 2.5F, -21, -9.5F);
		head.child("right_ear", -2.5F, -21, -9.5F);
		whole.child("left_hind_leg", 4.9F, 1, 9.5F);
		whole.child("right_hind_leg", -4.9F, 1, 9.5F);
		whole.child("left_front_leg", 4.9F, 1, -10.5F);
		whole.child("right_front_leg", -4.9F, 1, -10.5F);
		if (saddle) {
			body.box(74, 64, -4.5F, -17, -15.5F, 9, 5, 11, SADDLE_GROWTH).box(92, 114, -3.5F, -20, -15.5F, 7, 3, 11, SADDLE_GROWTH).box(0, 89, -7.5F, -12, -23.5F, 15, 12, 27, SADDLE_GROWTH);
			head.box(60, 87, -3.5F, -7, -15, 7, 8, 19, SADDLE_GROWTH).box(21, 64, -3.5F, -21, -15, 7, 14, 7, SADDLE_GROWTH).box(50, 64, -2.5F, -21, -21, 5, 5, 6, SADDLE_GROWTH);
			head.box(74, 70, 2.5F, -19, -18, 1, 2, 2).mirroredBox(74, 70, -3.5F, -19, -18, 1, 2, 2, 0);
			reins = head.child("reins", 0, 0, 0).box(98, 42, 3.51F, -18, -17, 0, 7, 15).box(84, 57, -3.5F, -18, -2, 7, 7, 0).box(98, 42, -3.51F, -18, -17, 0, 7, 15);
			return;
		}
		body.box(0, 25, -7.5F, -12, -23.5F, 15, 12, 27).box(74, 0, -4.5F, -17, -15.5F, 9, 5, 11);
		root.get("tail").box(122, 0, -1.5F, 0, 0, 3, 14, 0);
		head.box(60, 24, -3.5F, -7, -15, 7, 8, 19).box(21, 0, -3.5F, -21, -15, 7, 14, 7).box(50, 0, -2.5F, -21, -21, 5, 5, 6);
		root.get("left_ear").box(45, 0, -0.5F, 0.5F, -1, 3, 1, 2);
		root.get("right_ear").box(67, 0, -2.5F, 0.5F, -1, 3, 1, 2);
		root.get("left_hind_leg").box(58, 16, -2.5F, 2, -2.5F, 5, 21, 5);
		root.get("right_hind_leg").box(94, 16, -2.5F, 2, -2.5F, 5, 21, 5);
		root.get("left_front_leg").box(0, 0, -2.5F, 2, -2.5F, 5, 21, 5);
		root.get("right_front_leg").box(0, 26, -2.5F, 2, -2.5F, 5, 21, 5);
	}

	private static void addBabyParts(AnimatedPart whole) {
		AnimatedPart body = whole.child("body", 0, 7, 0).box(0, 14, -4.5F, -4, -8, 9, 8, 16);
		body.child("tail", 0, -1.5F, 8.05F).box(50, 38, -1.5F, -0.5F, 0, 3, 9, 0);
		AnimatedPart head = body.child("head", 0, 1, -7.5F).box(20, 0, -2.5F, -3, -7.5F, 5, 5, 7).box(0, 0, -2.5F, -12, -7.5F, 5, 9, 5).box(0, 14, -2.5F, -12, -10.5F, 5, 4, 3);
		head.child("right_ear", -2.5F, -11, -4).box(37, 0, -3, -0.5F, -1, 3, 1, 2);
		head.child("left_ear", 2.5F, -11, -4).box(47, 0, 0, -0.5F, -1, 3, 1, 2);
		whole.child("right_front_leg", -3, 11.5F, -5.5F).box(36, 14, -1.5F, -0.5F, -1.5F, 3, 13, 3);
		whole.child("left_front_leg", 3, 11.5F, -5.5F).box(48, 14, -1.5F, -0.5F, -1.5F, 3, 13, 3);
		whole.child("left_hind_leg", 3, 11.5F, 5.5F).box(12, 38, -1.5F, -0.5F, -1.5F, 3, 13, 3);
		whole.child("right_hind_leg", -3, 11.5F, 5.5F).box(0, 38, -1.5F, -0.5F, -1.5F, 3, 13, 3);
	}

	@Override
	protected void animate(EntityCamel camel, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (reins != null) {
			reins.showModel = camel.riddenByEntity != null;
		}
		float pitch = MathHelper.clamp_float(headPitch, -25, 45);
		if (camel.getDashCooldown() > 0) {
			float cooldown = Math.max(0, camel.getDashCooldown() - (age - camel.ticksExisted));
			pitch = Math.min(pitch + 45 * cooldown / EntityCamel.DASH_COOLDOWN, 70);
		}
		head.rotateAngleX = pitch * RADIANS;
		head.rotateAngleY = MathHelper.clamp_float(headYaw, -30, 30) * RADIANS;
		animations.get("walk").applyWalk(root, limbSwing, limbSwingAmount, 2, 2.5F);
		animations.get("sit").apply(root, camel.sitAnimation, age);
		animations.get("sit_pose").apply(root, camel.sitPoseAnimation, age);
		animations.get("standup").apply(root, camel.standUpAnimation, age);
		animations.get("idle").apply(root, camel.idleAnimation, age);
		animations.get("dash").apply(root, camel.dashAnimation, age);
	}
}
