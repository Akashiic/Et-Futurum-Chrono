package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityTurtle;
import net.minecraft.util.MathHelper;

public class ModelTurtle extends AnimatedModel<EntityTurtle> {

	private static final float LYING_DOWN = (float) Math.PI / 2;

	private final boolean baby;

	private ModelTurtle(int textureWidth, int textureHeight, boolean baby) {
		super(textureWidth, textureHeight);
		this.baby = baby;
	}

	public static ModelTurtle createAdult() {
		ModelTurtle model = new ModelTurtle(128, 64, false);
		AnimatedPart root = model.root;
		root.child("head", 0, 19, -10).box(3, 0, -3, -1, -3, 6, 5, 6);
		root.child("body", 0, 11, -10, LYING_DOWN).box(7, 37, -9.5F, 3, -10, 19, 20, 6).box(31, 1, -5.5F, 3, -13, 11, 18, 3);
		root.child("egg_belly", 0, 11, -10, LYING_DOWN).box(70, 33, -4.5F, 3, -14, 9, 18, 1);
		root.child("right_hind_leg", -3.5F, 22, 11).box(1, 23, -2, 0, 0, 4, 1, 10);
		root.child("left_hind_leg", 3.5F, 22, 11).box(1, 12, -2, 0, 0, 4, 1, 10);
		root.child("right_front_leg", -5, 21, -4).box(27, 30, -13, 0, -2, 13, 1, 5);
		root.child("left_front_leg", 5, 21, -4).box(27, 24, 0, 0, -2, 13, 1, 5);
		return model;
	}

	public static ModelTurtle createBaby() {
		ModelTurtle model = new ModelTurtle(16, 16, true);
		AnimatedPart root = model.root;
		root.child("body", 0, 22.9F, 1).box(0, 0, -2, -1, -2, 4, 2, 4);
		root.child("head", 0, 22.9F, -1).box(0, 6, -1.5F, -2, -3, 3, 3, 3);
		root.child("right_hind_leg", -2, 23.9F, 2.5F).box(-1, 0, -2, 0, -0.5F, 2, 0, 1);
		root.child("left_hind_leg", 2, 23.9F, 2.5F).box(-1, 1, 0, 0, -0.5F, 2, 0, 1);
		root.child("right_front_leg", -2, 23.9F, -0.5F).box(8, 6, -2, 0, -0.5F, 2, 0, 1);
		root.child("left_front_leg", 2, 23.9F, -0.5F).box(8, 7, 0, 0, -0.5F, 2, 0, 1);
		return model;
	}

	@Override
	protected void animate(EntityTurtle turtle, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		AnimatedPart head = root.get("head");
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		if (!baby) {
			root.get("egg_belly").showModel = turtle.hasEgg();
			if (turtle.hasEgg()) {
				root.rotationPointY--;
			}
		}
		if (!turtle.isInWater() && turtle.onGround) {
			boolean laying = turtle.isLayingEgg();
			float step = limbSwing * 5;
			float front = MathHelper.cos(laying ? step * 4 : step) * 8 * limbSwingAmount * (laying ? 2 : 1);
			float hind = MathHelper.cos(step) * 3 * limbSwingAmount;
			root.get("right_front_leg").rotateAngleY = -front;
			root.get("left_front_leg").rotateAngleY = front;
			root.get("right_hind_leg").rotateAngleY = -hind;
			root.get("left_hind_leg").rotateAngleY = hind;
		} else {
			float swing = MathHelper.cos(limbSwing * 0.6662F * 0.6F) * 0.5F * limbSwingAmount;
			root.get("right_hind_leg").rotateAngleX = swing;
			root.get("left_hind_leg").rotateAngleX = -swing;
			root.get("right_front_leg").rotateAngleZ = -swing;
			root.get("left_front_leg").rotateAngleZ = swing;
		}
	}
}
