package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import org.lwjgl.opengl.GL11;

import java.util.Map;

public class ModelCopperGolem extends AnimatedModel<EntityCopperGolem> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("copper_golem");
	private static final float WALK_SPEED = 2;
	private static final float WALK_STRENGTH = 2.5F;
	private static final float GROW = 0.015F;
	private static final float HOLDING_ANGLE_X = -50 * RADIANS;
	private static final float HOLDING_ANGLE_Y = 6.5F * RADIANS;
	private static final float HOLDING_ANGLE_Z = 3.7F * RADIANS;
	private static final float INTERACTION_ITEM_SCALE = 0.55F;

	public ModelCopperGolem() {
		super(64, 64);
		AnimatedPart body = root.child("body", 0, 19, 0).box(0, 15, -4, -6, -3, 8, 6, 6);
		body.child("head", 0, -6, 0).box(0, 0, -4, -5, -5, 8, 5, 10, GROW).box(56, 0, -1, -2, -6, 2, 3, 2)
				.box(37, 8, -1, -9, -1, 2, 4, 2, -GROW).box(37, 0, -2, -13, -2, 4, 4, 4, -GROW);
		body.child("right_arm", -4, -6, 0).box(36, 16, -3, -1, -2, 3, 10, 4);
		body.child("left_arm", 4, -6, 0).box(50, 16, 0, -1, -2, 3, 10, 4);
		root.child("right_leg", 0, 19, 0).box(0, 27, -4, 0, -2, 4, 5, 4);
		root.child("left_leg", 0, 19, 0).box(16, 27, 0, 0, -2, 4, 5, 4);
	}

	@Override
	protected void animate(EntityCopperGolem golem, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		AnimatedPart head = root.get("head");
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		if (golem.getHeldItem() == null) {
			ANIMATIONS.get("walk").applyWalk(root, limbSwing, limbSwingAmount, WALK_SPEED, WALK_STRENGTH);
		} else {
			ANIMATIONS.get("walk_item").applyWalk(root, limbSwing, limbSwingAmount, WALK_SPEED, WALK_STRENGTH);
			poseHoldingArms();
		}
		ANIMATIONS.get("idle").apply(root, golem.idleAnimation, age);
		ANIMATIONS.get("get_item").apply(root, golem.getItemAnimation, age);
		ANIMATIONS.get("get_no_item").apply(root, golem.getNoItemAnimation, age);
		ANIMATIONS.get("drop_item").apply(root, golem.dropItemAnimation, age);
		ANIMATIONS.get("drop_no_item").apply(root, golem.dropNoItemAnimation, age);
	}

	private void poseHoldingArms() {
		AnimatedPart right = root.get("right_arm");
		AnimatedPart left = root.get("left_arm");
		right.rotateAngleX = Math.min(right.rotateAngleX, HOLDING_ANGLE_X);
		left.rotateAngleX = Math.min(left.rotateAngleX, HOLDING_ANGLE_X);
		right.rotateAngleY = Math.min(right.rotateAngleY, -HOLDING_ANGLE_Y);
		left.rotateAngleY = Math.max(left.rotateAngleY, HOLDING_ANGLE_Y);
		right.rotateAngleZ = Math.min(right.rotateAngleZ, -HOLDING_ANGLE_Z);
		left.rotateAngleZ = Math.max(left.rotateAngleZ, HOLDING_ANGLE_Z);
	}

	public void moveToHand(boolean isInteracting, float scale) {
		root.get("body").postRender(scale);
		root.get("right_arm").postRender(scale);
		if (isInteracting) {
			GL11.glScalef(INTERACTION_ITEM_SCALE, INTERACTION_ITEM_SCALE, INTERACTION_ITEM_SCALE);
			GL11.glTranslatef(-2 * scale, 5 * scale, -3 * scale);
		} else {
			GL11.glRotatef(-90, 0, 1, 0);
			GL11.glTranslatef(0, 0, 2 * scale);
		}
	}

	public void moveToHead(float scale) {
		root.get("body").postRender(scale);
		root.get("head").postRender(scale);
	}
}
