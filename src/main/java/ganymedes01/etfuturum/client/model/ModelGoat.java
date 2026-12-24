package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityGoat;

public class ModelGoat extends AnimatedQuadrupedModel<EntityGoat> {

	private static final float BABY_HEAD_ANGLE = (float) Math.PI / 8;

	private AnimatedPart leftHorn, rightHorn;

	private ModelGoat() {
		super(64, 64);
	}

	public static ModelGoat createAdult() {
		ModelGoat model = new ModelGoat();
		AnimatedPart root = model.root;
		AnimatedPart head = root.child("head", 1, 14, 0).box(2, 61, -6, -11, -10, 3, 2, 1).mirroredBox(2, 61, 2, -11, -10, 3, 2, 1, 0).mirroredBox(23, 52, -0.5F, -3, -14, 0, 7, 5, 0);
		head.child("left_horn", 0, 0, 0).box(12, 55, -0.01F, -16, -10, 2, 7, 2);
		head.child("right_horn", 0, 0, 0).box(12, 55, -2.99F, -16, -10, 2, 7, 2);
		head.child("nose", 0, -8, -8, 0.9599F).box(34, 46, -3, -4, -8, 5, 7, 10);
		root.child("body", 0, 24, 0).box(1, 1, -4, -17, -7, 9, 11, 16).box(0, 28, -5, -18, -8, 11, 14, 11);
		root.child("left_hind_leg", 1, 14, 4).box(36, 29, 0, 4, 0, 3, 6, 3);
		root.child("right_hind_leg", -3, 14, 4).box(49, 29, 0, 4, 0, 3, 6, 3);
		root.child("left_front_leg", 1, 14, -6).box(49, 2, 0, 0, 0, 3, 10, 3);
		root.child("right_front_leg", -3, 14, -6).box(35, 2, 0, 0, 0, 3, 10, 3);
		model.findParts();
		return model;
	}

	public static ModelGoat createBaby() {
		ModelGoat model = new ModelGoat();
		AnimatedPart root = model.root;
		root.child("left_hind_leg", 1.5F, 19.5F, 3).box(29, 12, -1, -0.5F, -1, 2, 5, 2);
		root.child("right_hind_leg", -1.5F, 19.5F, 3).box(21, 12, -1, -0.5F, -1, 2, 5, 2);
		root.child("right_front_leg", -1.5F, 19.5F, -2).box(21, 5, -1, -0.5F, -1, 2, 5, 2);
		root.child("left_front_leg", 1.5F, 19.5F, -2).box(29, 5, -1, -0.5F, -1, 2, 5, 2);
		root.child("body", 0, 17.8F, 0).box(0, 10, -3, -2.3F, -4.5F, 6, 5, 9).box(0, 24, -2.5F, -2.2F, -4, 5, 4, 8);
		AnimatedPart head = root.child("head", 0, 15.5F, -3, 0.4363F);
		head.child("right_horn", -1.5F, -1.5F, -1, -BABY_HEAD_ANGLE).mirroredBox(24, 0, 0, -4.5F, 0, 1, 2, 1, 0);
		head.child("left_horn", -1.5F, -1.5F, -1, -BABY_HEAD_ANGLE).mirroredBox(24, 0, 2, -4.5F, 0, 1, 2, 1, 0);
		head.child("right_ear", -1.7F, -2.3126F, 0.1452F, 0, -0.5236F, 0).mirroredBox(0, 12, -2, -0.5F, -0.5F, 2, 1, 1, 0);
		head.child("left_ear", 1.7F, -2.3126F, 0.1452F, 0, 0.5236F, 0).box(0, 12, 0, -0.5F, -0.5F, 2, 1, 1);
		head.child("skull", 0, -1.3126F, -1.1548F).box(0, 0, -2, -2.5F, -4, 4, 4, 6);
		model.findParts();
		return model;
	}

	@Override
	protected void findParts() {
		super.findParts();
		leftHorn = head.get("left_horn");
		rightHorn = head.get("right_horn");
	}

	@Override
	protected void animate(EntityGoat goat, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		super.animate(goat, limbSwing, limbSwingAmount, age, headYaw, headPitch);
		leftHorn.showModel = goat.hasLeftHorn();
		rightHorn.showModel = goat.hasRightHorn();
		float ramAngle = goat.getRamAngle(age - goat.ticksExisted);
		if (ramAngle > 0) {
			head.rotateAngleX = ramAngle;
		} else if (goat.isChild()) {
			head.rotateAngleX = BABY_HEAD_ANGLE;
		}
	}
}
