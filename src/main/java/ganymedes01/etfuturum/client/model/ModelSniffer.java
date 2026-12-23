package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntitySniffer;

import java.util.Map;

public class ModelSniffer extends AnimatedModel<EntitySniffer> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("sniffer");
	private static final float WALK_SPEED = 9;
	private static final float WALK_STRENGTH = 100;

	private final boolean baby;

	private ModelSniffer(int textureWidth, int textureHeight, boolean baby) {
		super(textureWidth, textureHeight);
		this.baby = baby;
	}

	public static ModelSniffer createAdult() {
		ModelSniffer model = new ModelSniffer(192, 192, false);
		AnimatedPart bone = model.root.child("bone", 0, 5, 0);
		AnimatedPart body = bone.child("body", 0, 0, 0).box(62, 68, -12.5F, -14, -20, 25, 29, 40).box(62, 0, -12.5F, -14, -20, 25, 24, 40, 0.5F).box(87, 68, -12.5F, 12, -20, 25, 0, 40);
		bone.child("right_front_leg", -7.5F, 10, -15).box(32, 87, -3.5F, -1, -4, 7, 10, 8);
		bone.child("right_mid_leg", -7.5F, 10, 0).box(32, 105, -3.5F, -1, -4, 7, 10, 8);
		bone.child("right_hind_leg", -7.5F, 10, 15).box(32, 123, -3.5F, -1, -4, 7, 10, 8);
		bone.child("left_front_leg", 7.5F, 10, -15).box(0, 87, -3.5F, -1, -4, 7, 10, 8);
		bone.child("left_mid_leg", 7.5F, 10, 0).box(0, 105, -3.5F, -1, -4, 7, 10, 8);
		bone.child("left_hind_leg", 7.5F, 10, 15).box(0, 123, -3.5F, -1, -4, 7, 10, 8);
		AnimatedPart head = body.child("head", 0, 6.5F, -19.48F).box(8, 15, -6.5F, -7.5F, -11.5F, 13, 18, 11).box(8, 4, -6.5F, 7.5F, -11.5F, 13, 0, 11);
		head.child("left_ear", 6.51F, -7.5F, -4.51F).box(2, 0, 0, 0, -3, 1, 19, 7);
		head.child("right_ear", -6.51F, -7.5F, -4.51F).box(48, 0, -1, 0, -3, 1, 19, 7);
		head.child("nose", 0, -4.5F, -11.5F).box(10, 45, -6.5F, -2, -9, 13, 2, 9);
		head.child("lower_beak", 0, 2.5F, -12.5F).box(10, 57, -6.5F, -7, -8, 13, 12, 9);
		return model;
	}

	public static ModelSniffer createBaby() {
		ModelSniffer model = new ModelSniffer(128, 128, true);
		AnimatedPart bone = model.root.child("bone", 0, 24, 0);
		AnimatedPart body = bone.child("body", 6, -3, -9.5F).box(0, 35, -13, -14, -0.5F, 14, 14, 20, 0.25F).box(0, 0, -13, -14, -0.5F, 14, 15, 20).box(68, 0, -13, 0, -0.5F, 14, 0, 20);
		AnimatedPart head = body.child("head", -6, -4.75F, 0).box(68, 20, -5, -4.25F, -7.5F, 10, 9, 9).box(88, 20, -5, 3.75F, -7.5F, 10, 0, 9);
		head.child("left_ear", 5, -4.25F, -1.5F).box(104, 38, 0, 0, -2, 1, 11, 3);
		head.child("right_ear", -5, -4.25F, -1.5F).box(96, 38, -1, 0, -2, 1, 11, 3);
		head.child("nose", 0, -1.25F, -9.5F).box(68, 47, -5, -3, -2, 10, 3, 4);
		head.child("lower_beak", 0, 1.25F, -9.5F).box(68, 38, -5, -2.5F, -2, 10, 5, 4);
		bone.child("right_front_leg", -4, -4, -7).box(0, 69, -2, -1, -2, 4, 5, 4);
		bone.child("right_mid_leg", -4, -4, 0).box(0, 78, -2, -1, -2, 4, 5, 4);
		bone.child("right_hind_leg", -4, -4, 7).box(0, 87, -2, -1, -2, 4, 5, 4);
		bone.child("left_front_leg", 4, -4, -7).box(16, 69, -2, -1, -2, 4, 5, 4);
		bone.child("left_mid_leg", 4, -4, 0).box(16, 78, -2, -1, -2, 4, 5, 4);
		bone.child("left_hind_leg", 4, -4, 7).box(16, 87, -2, -1, -2, 4, 5, 4);
		return model;
	}

	@Override
	protected void animate(EntitySniffer sniffer, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		AnimatedPart head = root.get("head");
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		ANIMATIONS.get(sniffer.isSearching() ? "sniff_search" : "walk").applyWalk(root, limbSwing, limbSwingAmount, WALK_SPEED, WALK_STRENGTH);
		ANIMATIONS.get("dig").apply(root, sniffer.digAnimation, age);
		ANIMATIONS.get("longsniff").apply(root, sniffer.sniffAnimation, age);
		ANIMATIONS.get("stand_up").apply(root, sniffer.riseAnimation, age);
		ANIMATIONS.get("happy").apply(root, sniffer.happyAnimation, age);
		ANIMATIONS.get("sniffsniff").apply(root, sniffer.scentAnimation, age);
		if (baby) {
			ANIMATIONS.get("baby_transform").applyStatic(root);
		}
	}
}
