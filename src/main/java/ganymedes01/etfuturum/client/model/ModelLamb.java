package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.MathHelper;

/**
 * Small sheep. Their wool has the same shape.
 */
public class ModelLamb extends AnimatedModel<EntitySheep> {

	private static final float EATING_DISTANCE = 4.5F;

	private final AnimatedPart head;
	private final AnimatedPart rightHindLeg, leftHindLeg, rightFrontLeg, leftFrontLeg;

	public ModelLamb() {
		super(64, 32);
		root.child("body", 0, 17, 0.5F).box(0, 10, -3, -2, -4.5F, 6, 4, 9);
		head = root.child("head", 0, 15.5F, -2.5F).box(0, 0, -2.5F, -4.5F, -3.5F, 5, 5, 5);
		rightHindLeg = root.child("right_hind_leg", -2, 19, 3).box(0, 23, -1, 0, -1, 2, 5, 2);
		leftHindLeg = root.child("left_hind_leg", 2, 19, 3).box(24, 12, -1, 0, -1, 2, 5, 2);
		rightFrontLeg = root.child("right_front_leg", -2, 19, -2).box(8, 23, -1, 0, -1, 2, 5, 2);
		leftFrontLeg = root.child("left_front_leg", 2, 19, -2).box(24, 5, -1, 0, -1, 2, 5, 2);
	}

	@Override
	protected void animate(EntitySheep sheep, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float partialTicks = age - sheep.ticksExisted;
		head.rotationPointY += sheep.func_70894_j/*getHeadEatPosition*/(partialTicks) * EATING_DISTANCE;
		head.rotateAngleX = sheep.func_70890_k/*getHeadEatAngle*/(partialTicks);
		head.rotateAngleY = headYaw * RADIANS;
		float step = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = step;
		leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = -step;
	}
}
