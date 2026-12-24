package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * The chickens of newer versions.
 */
public class ChickenVariantModel extends AnimatedModel<EntityLivingBase> {

	private AnimatedPart head;
	private AnimatedPart rightLeg, leftLeg, rightWing, leftWing;

	private ChickenVariantModel(int textureWidth, int textureHeight) {
		super(textureWidth, textureHeight);
	}

	public static ChickenVariantModel createChicken(boolean isFurry) {
		ChickenVariantModel model = new ChickenVariantModel(64, 32);
		model.head = model.root.child("head", 0, 15, -4).box(0, 0, -2, -6, -2, 4, 6, 3).box(14, 0, -2, -4, -4, 4, 2, 2).box(14, 4, -1, -2, -3, 2, 2, 2);
		AnimatedPart body = model.root.child("body", 0, 16, 0, (float) Math.PI / 2).box(0, 9, -3, -4, -3, 6, 8, 6);
		if (isFurry) {
			body.box(38, 9, 0, 3, -1, 0, 3, 5);
			model.head.box(44, 0, -3, -7, -2.015F, 6, 3, 4);
		}
		model.rightLeg = model.root.child("right_leg", -2, 19, 1).box(26, 0, -1, 0, -3, 3, 5, 3);
		model.leftLeg = model.root.child("left_leg", 1, 19, 1).box(26, 0, -1, 0, -3, 3, 5, 3);
		model.rightWing = model.root.child("right_wing", -4, 13, 0).box(24, 13, 0, 0, -3, 1, 4, 6);
		model.leftWing = model.root.child("left_wing", 4, 13, 0).box(24, 13, -1, 0, -3, 1, 4, 6);
		return model;
	}

	public static ChickenVariantModel createChick() {
		ChickenVariantModel model = new ChickenVariantModel(16, 16);
		model.root.child("body", 0, 20.25F, -1.25F).box(0, 0, -2, -2.25F, -0.75F, 4, 4, 4).box(10, 8, -1, -0.25F, -1.75F, 2, 1, 1);
		model.leftLeg = model.root.child("left_leg", 1, 22, 0.5F).box(2, 2, -0.5F, 0, 0, 1, 2, 0).box(0, 1, -0.5F, 2, -1, 1, 0, 1);
		model.rightLeg = model.root.child("right_leg", -1, 22, 0.5F).box(0, 2, -0.5F, 0, 0, 1, 2, 0).box(0, 0, -0.5F, 2, -1, 1, 0, 1);
		model.rightWing = model.root.child("right_wing", 2, 20, 0).box(6, 8, 0, 0, -1, 1, 0, 2);
		model.leftWing = model.root.child("left_wing", -2, 20, 0).box(4, 8, -1, 0, -1, 1, 0, 2);
		return model;
	}

	/**
	 * @param flap How far the wings are up, that is what the renderer of chickens gives instead of the age
	 */
	@Override
	protected void animate(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float flap, float headYaw, float headPitch) {
		if (head != null) {
			head.rotateAngleX = headPitch * RADIANS;
			head.rotateAngleY = headYaw * RADIANS;
		}
		float step = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		rightLeg.rotateAngleX = step;
		leftLeg.rotateAngleX = -step;
		rightWing.rotateAngleZ = flap;
		leftWing.rotateAngleZ = -flap;
	}
}
