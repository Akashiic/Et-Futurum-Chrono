package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityArmadillo;
import net.minecraft.util.MathHelper;

import java.util.Map;

public class ModelArmadillo extends AnimatedModel<EntityArmadillo> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("armadillo");
	private static final float WALK_SPEED = 16.5F;
	private static final float WALK_STRENGTH = 2.5F;
	private static final float MAX_HEAD_YAW = 32.5F;
	private static final float MAX_HEAD_UP = 22.5F;
	private static final float MAX_HEAD_DOWN = 25;

	private final String prefix;

	private ModelArmadillo(String prefix) {
		super(64, 64);
		this.prefix = prefix;
	}

	public static ModelArmadillo createAdult() {
		ModelArmadillo model = new ModelArmadillo("");
		AnimatedPart root = model.root;
		AnimatedPart body = root.child("body", 0, 21, 4).box(0, 20, -4, -7, -10, 8, 8, 12, 0.3F).box(0, 40, -4, -7, -10, 8, 8, 12);
		body.child("tail", 0, -3, 1, 0.5061F).box(44, 53, -0.5F, -0.0865F, 0.0933F, 1, 6, 1);
		AnimatedPart head = body.child("head", 0, -2, -11);
		head.child("head_cube", 0, 0, 0, -0.3927F).box(43, 15, -1.5F, -1, -1, 3, 5, 2);
		head.child("right_ear", -1, -1, 0).child("right_ear_cube", -0.5F, 0, -0.6F, 0.1886F, -0.3864F, -0.0718F).box(43, 10, -2, -3, 0, 2, 5, 0);
		head.child("left_ear", 1, -2, 0).child("left_ear_cube", 0.5F, 1, -0.6F, 0.1886F, 0.3864F, 0.0718F).box(47, 10, 0, -3, 0, 2, 5, 0);
		root.child("right_hind_leg", -2, 21, 4).box(51, 31, -1, 0, -1, 2, 3, 2);
		root.child("left_hind_leg", 2, 21, 4).box(42, 31, -1, 0, -1, 2, 3, 2);
		root.child("right_front_leg", -2, 21, -4).box(51, 43, -1, 0, -1, 2, 3, 2);
		root.child("left_front_leg", 2, 21, -4).box(42, 43, -1, 0, -1, 2, 3, 2);
		root.child("cube", 0, 24, 0).box(0, 0, -5, -10, -6, 10, 10, 10);
		return model;
	}

	public static ModelArmadillo createBaby() {
		ModelArmadillo model = new ModelArmadillo("baby_");
		AnimatedPart root = model.root;
		AnimatedPart body = root.child("body", 0, 20, 0.5F).box(0, 0, -2.5F, -2, -3.5F, 5, 4, 7, 0.3F).box(0, 11, -2.5F, -2, -3, 5, 4, 6);
		body.child("tail", 0, 0, 3.4F).child("tail_cube", 0, 1.5F, 1, -1.0472F).box(22, 11, -0.5F, -0.5F, -2, 1, 1, 4);
		AnimatedPart head = body.child("head", 0, 0, -3.2F).child("head_cube", 0, 0, 0, 0.7418F).box(20, 17, -1, -2, -4, 2, 2, 4);
		head.child("right_ear", -1, -2, -0.3F, -0.4363F, -0.1134F, 0.0524F).mirroredBox(28, 8, -1.8F, -2, 0, 2, 3, 0, 0);
		head.child("left_ear", 1, -2, -0.3F, -0.4363F, 0.1134F, -0.0524F).box(28, 8, -0.2F, -2, 0, 2, 3, 0);
		root.child("right_hind_leg", -1.5F, 22, 2.5F).mirroredBox(20, 27, -1, 0, -1, 2, 2, 2, 0);
		root.child("left_hind_leg", 1.5F, 22, 2.5F).box(20, 27, -1, 0, -1, 2, 2, 2);
		root.child("right_front_leg", 1.5F, 22, -1.5F).box(20, 23, -1, 0, -1, 2, 2, 2);
		root.child("left_front_leg", -1.5F, 22, -1.5F).mirroredBox(24, 0, -1, 0, -1, 2, 2, 2, 0);
		root.child("cube", 0, 20.7F, 0.5F).box(0, 25, -3, -3, -3, 6, 6, 6, 0.3F);
		return model;
	}

	@Override
	protected void animate(EntityArmadillo armadillo, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		boolean inShell = armadillo.isInShell();
		root.get("body").skipDraw = inShell;
		root.get("left_hind_leg").showModel = !inShell;
		root.get("right_hind_leg").showModel = !inShell;
		root.get("tail").showModel = !inShell;
		root.get("cube").showModel = inShell;
		if (!inShell) {
			AnimatedPart head = root.get("head");
			head.rotateAngleX = MathHelper.clamp_float(headPitch, -MAX_HEAD_UP, MAX_HEAD_DOWN) * RADIANS;
			head.rotateAngleY = MathHelper.clamp_float(headYaw, -MAX_HEAD_YAW, MAX_HEAD_YAW) * RADIANS;
			getAnimation("walk").applyWalk(root, limbSwing, limbSwingAmount, WALK_SPEED, WALK_STRENGTH);
		}
		getAnimation("roll_out").apply(root, armadillo.rollOutAnimation, age);
		getAnimation("roll_up").apply(root, armadillo.rollUpAnimation, age);
		getAnimation("peek").apply(root, armadillo.peekAnimation, age);
	}

	private KeyframeAnimation getAnimation(String name) {
		return ANIMATIONS.get(prefix + name);
	}
}
