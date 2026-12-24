package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * The cows and pigs of newer versions.
 */
public class QuadrupedVariantModel extends AnimatedModel<EntityLivingBase> {

	private static final float LYING = (float) Math.PI / 2;

	private AnimatedPart head;
	private AnimatedPart rightHindLeg, leftHindLeg, rightFrontLeg, leftFrontLeg;

	private QuadrupedVariantModel(int textureWidth, int textureHeight) {
		super(textureWidth, textureHeight);
	}

	private void setLegs(float x, float y, float frontZ, float hindZ) {
		rightHindLeg = root.child("right_hind_leg", -x, y, hindZ);
		leftHindLeg = root.child("left_hind_leg", x, y, hindZ);
		rightFrontLeg = root.child("right_front_leg", -x, y, frontZ);
		leftFrontLeg = root.child("left_front_leg", x, y, frontZ);
	}

	private void setAdultLegs(float x, float y, int height) {
		setLegs(x, y, -5, 7);
		rightHindLeg.box(0, 16, -2, 0, -2, 4, height, 4);
		rightFrontLeg.box(0, 16, -2, 0, -2, 4, height, 4);
		leftHindLeg.mirroredBox(0, 16, -2, 0, -2, 4, height, 4, 0);
		leftFrontLeg.mirroredBox(0, 16, -2, 0, -2, 4, height, 4, 0);
	}

	private static QuadrupedVariantModel createCowBody(boolean isFurry) {
		QuadrupedVariantModel model = new QuadrupedVariantModel(64, 64);
		AnimatedPart body = model.root.child("body", 0, 5, 2, LYING);
		body.box(18, 4, -6, -10, -7, 12, 18, 10).box(52, 0, -2, 2, -8, 4, 6, 1);
		if (isFurry) {
			body.box(20, 32, -6, -10, -7, 12, 18, 10, 0.5F);
		}
		model.head = model.root.child("head", 0, 4, -8).box(0, 0, -4, -4, -6, 8, 8, 6).box(isFurry ? 9 : 1, 33, -3, 1, -7, 6, 3, 1);
		model.setAdultLegs(4, 12, 12);
		return model;
	}

	public static QuadrupedVariantModel createCow() {
		QuadrupedVariantModel model = createCowBody(false);
		model.head.box(22, 0, -5, -5, -5, 1, 3, 1).box(22, 0, 4, -5, -5, 1, 3, 1);
		return model;
	}

	public static QuadrupedVariantModel createWarmCow() {
		QuadrupedVariantModel model = createCowBody(false);
		model.head.box(27, 0, -8, -3, -5, 4, 2, 2).box(39, 0, -8, -5, -5, 2, 2, 2);
		model.head.mirroredBox(27, 0, 4, -3, -5, 4, 2, 2, 0).mirroredBox(39, 0, 6, -5, -5, 2, 2, 2, 0);
		return model;
	}

	public static QuadrupedVariantModel createColdCow() {
		QuadrupedVariantModel model = createCowBody(true);
		model.head.child("right_horn", -4.5F, -2.5F, -3.5F, LYING).box(0, 40, -1.5F, -4.5F, -0.5F, 2, 6, 2);
		model.head.child("left_horn", 5.5F, -2.5F, -5, LYING).box(0, 32, -1.5F, -3, -0.5F, 2, 6, 2);
		return model;
	}

	public static QuadrupedVariantModel createCalf() {
		QuadrupedVariantModel model = new QuadrupedVariantModel(64, 64);
		model.root.child("body", 3, 19, -5).box(0, 0, -7, -7, -1, 8, 6, 12);
		model.head = model.root.child("head", 0, 13.569F, -5.1667F);
		model.head.box(0, 18, -3, -4.569F, -4.8333F, 6, 6, 5).box(8, 29, 3, -5.569F, -3.8333F, 1, 2, 1);
		model.head.mirroredBox(4, 29, -4, -5.569F, -3.8333F, 1, 2, 1, 0).box(12, 29, -2, -1.569F, -5.8333F, 4, 3, 1);
		model.setLegs(2.5F, 18, -3.5F, 3.5F);
		model.rightFrontLeg.box(22, 18, -1.5F, 0, -1.5F, 3, 6, 3);
		model.leftFrontLeg.box(34, 18, -1.5F, 0, -1.5F, 3, 6, 3);
		model.rightHindLeg.box(22, 27, -1.5F, 0, -1.5F, 3, 6, 3);
		model.leftHindLeg.box(34, 27, -1.5F, 0, -1.5F, 3, 6, 3);
		return model;
	}

	public static QuadrupedVariantModel createPig(boolean isFurry) {
		QuadrupedVariantModel model = new QuadrupedVariantModel(64, 64);
		AnimatedPart body = model.root.child("body", 0, 11, 2, LYING).box(28, 8, -5, -10, -7, 10, 16, 8);
		if (isFurry) {
			body.box(28, 32, -5, -10, -7, 10, 16, 8, 0.5F);
		}
		model.head = model.root.child("head", 0, 12, -6).box(0, 0, -4, -4, -8, 8, 8, 8).box(16, 16, -2, 0, -9, 4, 3, 1);
		model.setAdultLegs(3, 18, 6);
		return model;
	}

	public static QuadrupedVariantModel createPiglet() {
		QuadrupedVariantModel model = new QuadrupedVariantModel(32, 32);
		model.root.child("body", 0, 19, 0.5F).box(0, 0, -3.5F, -3, -4.5F, 7, 6, 9);
		model.head = model.root.child("head", 0, 19, -2).box(0, 15, -3.5F, -5, -5, 7, 6, 6, 0.025F).box(6, 27, -1.5F, -1.975F, -6, 3, 2, 1, 0.015F);
		model.setLegs(2.5F, 22, -3, 4);
		model.leftFrontLeg.box(0, 0, -1, 0, -1, 2, 2, 2);
		model.rightFrontLeg.box(23, 0, -1, 0, -1, 2, 2, 2);
		model.leftHindLeg.box(0, 4, -1, 0, -1, 2, 2, 2);
		model.rightHindLeg.box(23, 4, -1, 0, -1, 2, 2, 2);
		return model;
	}

	@Override
	protected void animate(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		float step = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = step;
		leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = -step;
	}
}
