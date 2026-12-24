package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityAxolotl;

import java.util.Map;

public class ModelBabyAxolotl extends AnimatedModel<EntityAxolotl> {

	private static final float RIGHT_ANGLE = (float) Math.PI / 2;

	private final Map<String, KeyframeAnimation> animations = KeyframeAnimation.load("baby_axolotl");

	public ModelBabyAxolotl() {
		super(32, 32);
		AnimatedPart body = root.child("root", 0, 24, 0).child("body", 0, -1.25F, 1.75F).box(0, 0, -2, -0.75F, -2.75F, 4, 2, 6).box(0, 12, 0, -1.75F, -2.75F, 0, 3, 5);
		body.child("right_front_leg", -2, 0.25F, -1.25F).box(20, 16, -3, 0, -0.5F, 3, 0, 1);
		body.child("right_hind_leg", -2, 0.25F, 1.75F, 0, RIGHT_ANGLE, RIGHT_ANGLE).child("right_leg_r1", 0, 0, 0, -RIGHT_ANGLE, 0, RIGHT_ANGLE).box(20, 14, 0, 0, -0.5F, 3, 0, 1);
		body.child("left_front_leg", 2, 0.25F, -1.25F).box(20, 13, 0, 0, -0.5F, 3, 0, 1);
		body.child("left_hind_leg", 2, 0.25F, 1.75F).box(20, 14, 0, 0, -0.5F, 3, 0, 1);
		body.child("tail", 0, -0.25F, 3.25F).box(10, 9, 0, -1.5F, -1, 0, 3, 8);
		AnimatedPart head = body.child("head", 0, 0.25F, -2.75F).box(0, 8, -3, -2, -4, 6, 3, 4);
		head.child("left_gills", 3, -0.5F, -2).box(20, 8, 0, -3.5F, 0, 3, 5, 0);
		head.child("right_gills", -3, -0.5F, -2).box(20, 3, -3, -3.5F, 0, 3, 5, 0);
		head.child("top_gills", 0, -2, -2).box(20, 0, -3, -3, 0, 6, 3, 0);
	}

	@Override
	protected void animate(EntityAxolotl axolotl, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (axolotl.walkAnimation.isStarted()) {
			animations.get("walk").applyWalk(root, limbSwing, limbSwingAmount, 15, 30);
		}
		animations.get("swim").apply(root, axolotl.swimAnimation, age);
		animations.get("walk_underwater").apply(root, axolotl.walkUnderWaterAnimation, age);
		animations.get("idle_floor").apply(root, axolotl.idleOnGroundAnimation, age);
		animations.get("idle_underwater").apply(root, axolotl.idleUnderWaterAnimation, age);
		animations.get("idle_floor_underwater").apply(root, axolotl.idleOnGroundUnderWaterAnimation, age);
		animations.get("play_dead").apply(root, axolotl.playDeadAnimation, age);
	}
}
