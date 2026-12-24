package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityPanda;
import net.minecraft.util.MathHelper;

public class ModelPanda extends AnimatedQuadrupedModel<EntityPanda> {

	private static final float RIGHT_ANGLE = (float) Math.PI / 2;
	private static final float SITTING_BODY_ANGLE = 1.7407963F;
	private static final float BABY_SITTING_BODY_ANGLE = (float) Math.PI / 18;
	private static final float SITTING_FRONT_LEG_ANGLE = 0.27079642F;
	private static final float SITTING_HIND_LEG_ANGLE = 0.5707964F;
	private static final float SCARED_HEAD_ANGLE = 2.1707964F;
	private static final float ROLLING_HEAD_ANGLE = 2.0561945F;
	private static final int SNEEZE_BACK_TICKS = 14;
	private static final int SNEEZE_TICKS = 20;

	private final boolean baby;

	private ModelPanda(boolean baby) {
		super(64, 64);
		this.baby = baby;
	}

	public static ModelPanda createAdult() {
		ModelPanda model = new ModelPanda(false);
		AnimatedPart root = model.root;
		root.child("head", 0, 11.5F, -17).box(0, 6, -6.5F, -5, -4, 13, 10, 9).box(45, 16, -3.5F, 0, -6, 7, 5, 2).box(52, 25, 3.5F, -8, -1, 5, 4, 1).box(52, 25, -8.5F, -8, -1, 5, 4, 1);
		root.child("body", 0, 10, 0, RIGHT_ANGLE).box(0, 25, -9.5F, -13, -6.5F, 19, 26, 13);
		root.child("right_hind_leg", -5.5F, 15, 9).box(40, 0, -3, 0, -3, 6, 9, 6);
		root.child("left_hind_leg", 5.5F, 15, 9).box(40, 0, -3, 0, -3, 6, 9, 6);
		root.child("right_front_leg", -5.5F, 15, -9).box(40, 0, -3, 0, -3, 6, 9, 6);
		root.child("left_front_leg", 5.5F, 15, -9).box(40, 0, -3, 0, -3, 6, 9, 6);
		model.findParts();
		return model;
	}

	public static ModelPanda createBaby() {
		ModelPanda model = new ModelPanda(true);
		AnimatedPart root = model.root;
		root.child("body", 0, 18.5F, 2.5F).box(0, 11, -4.5F, -3.5F, -5.5F, 9, 7, 11);
		root.child("head", 0, 19, -3).box(0, 0, -3.5F, -3, -5, 7, 6, 5).box(24, 6, -2, 1, -6, 4, 2, 1).box(24, 0, -4.5F, -4, -3.5F, 3, 3, 1).box(33, 0, 1.5F, -4, -3.5F, 3, 3, 1);
		root.child("right_hind_leg", -3, 22, 6.5F).box(0, 34, -1.5F, 0, -1.5F, 3, 2, 3);
		root.child("left_hind_leg", 3, 22, 6.5F).box(12, 34, -1.5F, 0, -1.5F, 3, 2, 3);
		root.child("right_front_leg", -3, 22, -1.5F).box(0, 29, -1.5F, 0, -1.5F, 3, 2, 3);
		root.child("left_front_leg", 3, 22, -1.5F).box(12, 29, -1.5F, 0, -1.5F, 3, 2, 3);
		model.findParts();
		return model;
	}

	private static float lerp(float amount, float from, float to) {
		return from + (to - from) * amount;
	}

	private static float lerpAngle(float amount, float from, float to) {
		return from + MathHelper.wrapAngleTo180_float((to - from) / RADIANS) * RADIANS * amount;
	}

	@Override
	protected void animate(EntityPanda panda, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		super.animate(panda, limbSwing, limbSwingAmount, age, headYaw, headPitch);
		float partialTicks = age - panda.ticksExisted;
		if (panda.isUnhappy()) {
			head.rotateAngleY = head.rotateAngleZ = 0.35F * MathHelper.sin(0.6F * age);
			rightFrontLeg.rotateAngleX = -0.75F * MathHelper.sin(0.3F * age);
			leftFrontLeg.rotateAngleX = -rightFrontLeg.rotateAngleX;
		}
		if (panda.isSneezing() && panda.getSneezeTicks() < SNEEZE_TICKS) {
			head.rotateAngleX = -RIGHT_ANGLE / 2 * Math.min(panda.getSneezeTicks(), SNEEZE_BACK_TICKS) / SNEEZE_BACK_TICKS;
		}
		float sitting = panda.getSittingAmount(partialTicks);
		if (sitting > 0) {
			sit(sitting);
			if (panda.isEating()) {
				float chewing = 0.2F * MathHelper.sin(age * 0.6F);
				head.rotateAngleX = RIGHT_ANGLE + chewing;
				rightFrontLeg.rotateAngleX = leftFrontLeg.rotateAngleX = -0.4F - chewing;
			}
			if (panda.isScared() || baby) {
				head.rotateAngleX = SCARED_HEAD_ANGLE;
				rightFrontLeg.rotateAngleX = leftFrontLeg.rotateAngleX = -0.9F;
			}
		}
		float onBack = panda.getOnBackAmount(partialTicks);
		if (onBack > 0) {
			rightHindLeg.rotateAngleX = -0.6F * MathHelper.sin(age * 0.15F);
			leftHindLeg.rotateAngleX = -rightHindLeg.rotateAngleX;
			rightFrontLeg.rotateAngleX = 0.3F * MathHelper.sin(age * 0.25F);
			leftFrontLeg.rotateAngleX = -rightFrontLeg.rotateAngleX;
			head.rotateAngleX = lerpAngle(onBack, head.rotateAngleX, RIGHT_ANGLE);
		}
		float rolling = baby ? 0 : panda.getRollingAmount(partialTicks);
		if (rolling > 0) {
			head.rotateAngleX = lerpAngle(rolling, head.rotateAngleX, ROLLING_HEAD_ANGLE);
			float kick = 0.5F * MathHelper.sin(age * 0.5F);
			rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = -kick;
			leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = kick;
		}
	}

	private void sit(float amount) {
		if (baby) {
			body.rotateAngleX = lerpAngle(amount, body.rotateAngleX, BABY_SITTING_BODY_ANGLE);
			body.rotationPointZ = lerp(amount, body.rotationPointZ, -1.5F);
			head.rotationPointY = lerp(amount, head.rotationPointY, 17.5F);
			head.rotationPointZ = lerp(amount, head.rotationPointZ, -11.5F);
			rightFrontLeg.rotationPointZ = leftFrontLeg.rotationPointZ = lerp(amount, rightFrontLeg.rotationPointZ, -5);
			rightHindLeg.rotationPointZ = leftHindLeg.rotationPointZ = lerp(amount, rightHindLeg.rotationPointZ, 3);
		} else {
			body.rotateAngleX = lerpAngle(amount, body.rotateAngleX, SITTING_BODY_ANGLE);
			head.rotateAngleX = lerpAngle(amount, head.rotateAngleX, RIGHT_ANGLE);
		}
		rightFrontLeg.rotateAngleZ = -SITTING_FRONT_LEG_ANGLE;
		leftFrontLeg.rotateAngleZ = SITTING_FRONT_LEG_ANGLE;
		rightHindLeg.rotateAngleZ = SITTING_HIND_LEG_ANGLE;
		leftHindLeg.rotateAngleZ = -SITTING_HIND_LEG_ANGLE;
	}
}
