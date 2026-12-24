package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityPolarBear;

public class ModelPolarBear extends AnimatedQuadrupedModel<EntityPolarBear> {

	private static final float LYING_DOWN = (float) Math.PI / 2;
	private static final float ADULT_SCALE = 1.2F;
	private static final float GROUND = 24.016F;

	private final float modelScale;

	private ModelPolarBear(int textureWidth, int textureHeight, float modelScale) {
		super(textureWidth, textureHeight);
		this.modelScale = modelScale;
	}

	public static ModelPolarBear createAdult() {
		ModelPolarBear model = new ModelPolarBear(128, 64, ADULT_SCALE);
		AnimatedPart root = model.root;
		root.child("head", 0, 10, -16).box(0, 0, -3.5F, -3, -3, 7, 7, 7).box(0, 44, -2.5F, 1, -6, 5, 3, 3).box(26, 0, -4.5F, -4, -1, 2, 2, 1).mirroredBox(26, 0, 2.5F, -4, -1, 2, 2, 1, 0);
		root.child("body", -2, 9, 12, LYING_DOWN).box(0, 19, -5, -13, -7, 14, 14, 11).box(39, 0, -4, -25, -7, 12, 12, 10);
		root.child("right_hind_leg", -4.5F, 14, 6).box(50, 22, -2, 0, -2, 4, 10, 8);
		root.child("left_hind_leg", 4.5F, 14, 6).box(50, 22, -2, 0, -2, 4, 10, 8);
		root.child("right_front_leg", -3.5F, 14, -8).box(50, 40, -2, 0, -2, 4, 10, 6);
		root.child("left_front_leg", 3.5F, 14, -8).box(50, 40, -2, 0, -2, 4, 10, 6);
		model.findParts();
		return model;
	}

	public static ModelPolarBear createBaby() {
		ModelPolarBear model = new ModelPolarBear(64, 64, 1);
		AnimatedPart root = model.root;
		root.child("body", 0, 17.5F, 0).box(0, 9, -4, -3.5F, -6, 8, 7, 12);
		root.child("head", 0, 18.625F, -5.75F).box(0, 0, -3, -2.625F, -4.25F, 6, 5, 4).box(20, 3, -2, 0.375F, -6.25F, 4, 2, 2).box(20, 0, -4, -3.625F, -2.75F, 2, 2, 1).box(26, 0, 2, -3.625F, -2.75F, 2, 2, 1);
		root.child("right_hind_leg", -2.5F, 21.5F, 4.5F).box(0, 34, -1.5F, -0.5F, -1.5F, 3, 3, 3);
		root.child("left_hind_leg", 2.5F, 21.5F, 4.5F).box(12, 34, -1.5F, -0.5F, -1.5F, 3, 3, 3);
		root.child("right_front_leg", -2.5F, 21.5F, -4.5F).box(0, 28, -1.5F, -0.5F, -1.5F, 3, 3, 3);
		root.child("left_front_leg", 2.5F, 21.5F, -4.5F).box(12, 28, -1.5F, -0.5F, -1.5F, 3, 3, 3);
		model.findParts();
		return model;
	}

	@Override
	protected void animate(EntityPolarBear bear, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		super.animate(bear, limbSwing, limbSwingAmount, age, headYaw, headPitch);
		root.scaleX = root.scaleY = root.scaleZ = modelScale;
		root.rotationPointY = GROUND * (1 - modelScale);
		float standing = bear.getStandingAmount(age - bear.ticksExisted);
		if (standing <= 0 || bear.isChild()) {
			return;
		}
		standing *= standing;
		body.rotateAngleX -= standing * (float) Math.PI * 0.35F;
		body.rotationPointY += standing * 2;
		for (AnimatedPart leg : new AnimatedPart[]{rightFrontLeg, leftFrontLeg}) {
			leg.rotationPointY -= standing * 20;
			leg.rotationPointZ += standing * 4;
			leg.rotateAngleX -= standing * (float) Math.PI * 0.45F;
		}
		head.rotationPointY -= standing * 24;
		head.rotationPointZ += standing * 13;
		head.rotateAngleX += standing * (float) Math.PI * 0.15F;
	}
}
