package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.MathHelper;

public class ModelBabyVillager extends AnimatedModel<EntityVillager> {

	private static final float ARM_ANGLE = (float) -Math.PI / 3;

	private final AnimatedPart head;
	private final AnimatedPart rightLeg;
	private final AnimatedPart leftLeg;

	public ModelBabyVillager() {
		super(64, 64);
		AnimatedPart arms = root.child("arms", 0, 17.5F, 0);
		arms.child("hands", -3, 1.4025F, -0.9599F, ARM_ANGLE).box(36, 15, -1, -2.4925F, -1.8401F, 2, 4, 2).box(16, 15, 5, -2.4925F, -1.8401F, 2, 4, 2);
		arms.child("crossed_arms", 0, 0.9024F, -1.8175F, ARM_ANGLE).box(24, 17, -2, -0.9924F, -0.9825F, 4, 2, 2);
		rightLeg = root.child("right_leg", -1, 21.5F, 0).box(8, 23, -1, -0.5F, -1, 2, 3, 2);
		leftLeg = root.child("left_leg", 1, 21.5F, 0).box(0, 23, -1, -0.5F, -1, 2, 3, 2);
		head = root.child("head", 0, 16, 0).box(0, 0, -4, -8, -3.5F, 8, 8, 7).box(0, 30, -4, -8, -3.5F, 8, 8, 7, 0.3F).box(0, 45, -7, -5, -6, 14, 1, 12)
				.box(23, 0, -1, -2, -4.5F, 2, 2, 1);
		root.child("body", 0, 18.75F, 0).box(0, 15, -2, -2.75F, -1.5F, 4, 5, 3).box(16, 21, -2, -2.75F, -1.5F, 4, 6, 3, 0.2F);
	}

	@Override
	protected void animate(EntityVillager villager, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		ModelModernVillager.shakeHead(head, villager, age);
		float step = MathHelper.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount;
		rightLeg.rotateAngleX = step;
		leftLeg.rotateAngleX = -step;
	}
}
