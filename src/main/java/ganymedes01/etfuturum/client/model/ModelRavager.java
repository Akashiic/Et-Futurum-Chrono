package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityRavager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class ModelRavager extends AnimatedModel<EntityRavager> {

	private static final float PI = (float) Math.PI;
	private static final float HORN_ANGLE = 1.0995574F;

	private final AnimatedPart neck;
	private final AnimatedPart head;
	private final AnimatedPart mouth;
	private final AnimatedPart rightHindLeg;
	private final AnimatedPart leftHindLeg;
	private final AnimatedPart rightFrontLeg;
	private final AnimatedPart leftFrontLeg;

	public ModelRavager() {
		super(128, 128);
		neck = root.child("neck", 0, -7, 5.5F).box(68, 73, -5, -1, -18, 10, 10, 18);
		head = neck.child("head", 0, 16, -17).box(0, 0, -8, -20, -14, 16, 20, 16).box(0, 0, -2, -6, -18, 4, 8, 4);
		head.child("right_horn", -10, -14, -8, HORN_ANGLE).box(74, 55, 0, -14, -2, 2, 14, 4);
		head.child("left_horn", 8, -14, -8, HORN_ANGLE).mirroredBox(74, 55, 0, -14, -2, 2, 14, 4, 0);
		mouth = head.child("mouth", 0, -2, 2).box(0, 36, -8, 0, -16, 16, 3, 16);
		root.child("body", 0, 1, 2, PI / 2).box(0, 55, -7, -10, -7, 14, 16, 20).box(0, 91, -6, 6, -7, 12, 13, 18);
		rightHindLeg = root.child("right_hind_leg", -8, -13, 18).box(96, 0, -4, 0, -4, 8, 37, 8);
		leftHindLeg = root.child("left_hind_leg", 8, -13, 18).mirroredBox(96, 0, -4, 0, -4, 8, 37, 8, 0);
		rightFrontLeg = root.child("right_front_leg", -8, -13, -5).box(64, 0, -4, 0, -4, 8, 37, 8);
		leftFrontLeg = root.child("left_front_leg", 8, -13, -5).mirroredBox(64, 0, -4, 0, -4, 8, 37, 8, 0);
	}

	@Override
	protected void animate(EntityRavager ravager, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float partialTicks = Minecraft.getMinecraft().timer.renderPartialTicks;
		if (ravager.getAttackTicks() > 0) {
			bite(ravager.getAttackTicks() - partialTicks);
		} else if (ravager.getStunnedTicks() > 0) {
			float stunned = ravager.getStunnedTicks() - partialTicks;
			neck.rotateAngleX = 0.21991149F;
			neck.rotationPointX = MathHelper.sin(stunned / EntityRavager.STUN_TIME * 10) * 3;
			neck.rotationPointY += MathHelper.sin(neck.rotateAngleX);
			mouth.rotateAngleX = PI * 0.05F;
		} else if (ravager.getRoarTicks() > 0) {
			float roar = (EntityRavager.ROAR_TIME - ravager.getRoarTicks() + partialTicks) / EntityRavager.ROAR_TIME;
			mouth.rotateAngleX = PI / 2 * MathHelper.sin(roar * PI * 0.25F);
		} else {
			mouth.rotateAngleX = PI * 0.01F;
		}

		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		float step = MathHelper.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount;
		rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = step;
		leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = -step;
	}

	/**
	 * Pushes the head forward and back.
	 */
	private void bite(float ticks) {
		float wave = (Math.abs(ticks % EntityRavager.ATTACK_TIME - EntityRavager.ATTACK_TIME * 0.5F) - EntityRavager.ATTACK_TIME * 0.25F) / (EntityRavager.ATTACK_TIME * 0.25F);
		float scaled = (1 + wave) * 0.5F;
		neck.rotationPointZ = -6.5F + scaled * scaled * scaled * 12;
		if (ticks > EntityRavager.ATTACK_TIME / 2F) {
			mouth.rotateAngleX = MathHelper.sin((ticks - 4) / 4) * PI * 0.4F;
		} else {
			mouth.rotateAngleX = PI / 20 * MathHelper.sin(PI * ticks / EntityRavager.ATTACK_TIME);
		}
	}
}
