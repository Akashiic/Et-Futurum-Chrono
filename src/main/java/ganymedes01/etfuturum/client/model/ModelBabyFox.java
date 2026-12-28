package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityFox;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class ModelBabyFox extends AnimatedModel<EntityFox> {

	private static final KeyframeAnimation WALK = KeyframeAnimation.load("fox_baby").get("walk");
	private static final float PI = (float) Math.PI;
	private static final float SCALE = 0.5F;

	public final AnimatedPart head;
	private final AnimatedPart body;
	private final AnimatedPart tail;
	private final AnimatedPart rightHindLeg;
	private final AnimatedPart leftHindLeg;
	private final AnimatedPart rightFrontLeg;
	private final AnimatedPart leftFrontLeg;
	private float partialTicks;

	public ModelBabyFox() {
		super(32, 32);
		head = root.child("head", 0, 18.125F, 0.125F).box(0, 0, -3, -2.125F, -5.125F, 6, 5, 5).box(18, 20, -1, 0.875F, -7.125F, 2, 2, 2)
				.box(22, 8, -3, -4.125F, -4.125F, 2, 2, 1).box(22, 11, 1, -4.125F, -4.125F, 2, 2, 1);
		rightHindLeg = root.child("right_hind_leg", -1.5F, 22, 4).box(22, 4, -1, 0, -1, 2, 2, 2);
		leftHindLeg = root.child("left_hind_leg", 1.5F, 22, 4).box(22, 0, -1, 0, -1, 2, 2, 2);
		rightFrontLeg = root.child("right_front_leg", -1.5F, 22, 0).box(22, 4, -1, 0, -1, 2, 2, 2);
		leftFrontLeg = root.child("left_front_leg", 1.5F, 22, 0).box(22, 0, -1, 0, -1, 2, 2, 2);
		body = root.child("body", 0, 20, 2).box(0, 10, -2.5F, -2, -3, 5, 4, 6);
		tail = body.child("tail", 0, -0.5F, 3).box(0, 20, -1.5F, -1.48F, -1, 3, 3, 6);
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	@Override
	protected void animate(EntityFox fox, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		boolean sleeps = fox.isPlayerSleeping();
		boolean crouches = fox.isInSneakingPose();
		boolean stuck = fox.isWalking();
		rightHindLeg.showModel = leftHindLeg.showModel = rightFrontLeg.showModel = leftFrontLeg.showModel = crouches || !sleeps;
		head.rotateAngleZ = fox.getHeadRoll(partialTicks);
		WALK.applyWalk(root, limbSwing, limbSwingAmount, 1, 2.5F);
		if (crouches) {
			crouch(fox.getBodyRotationHeightOffset(partialTicks), age);
		} else if (sleeps) {
			sleep();
		} else if (fox.isSitting()) {
			sit();
		}
		if (!sleeps && !stuck && !crouches) {
			head.rotateAngleX = headPitch * RADIANS;
			head.rotateAngleY = headYaw * RADIANS;
		}
		if (sleeps) {
			head.rotateAngleX = 0;
			head.rotateAngleY = -PI * 2 / 3;
			head.rotateAngleZ = MathHelper.cos(age * 0.027F) / 22;
		}
		if (stuck) {
			//It is stuck in the snow with its head and kicks
			float swing = MathHelper.cos(age * 0.3124F) * 0.1F;
			rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = swing;
			leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = -swing;
		}
	}

	private void crouch(float amount, float age) {
		body.rotateAngleX += 0.1047F;
		body.rotationPointY += amount / 6;
		head.rotationPointY += amount * SCALE;
		float wiggle = MathHelper.cos(age) * 0.05F;
		body.rotateAngleY = wiggle;
		rightHindLeg.rotateAngleZ = leftHindLeg.rotateAngleZ = wiggle;
		rightFrontLeg.rotateAngleZ = leftFrontLeg.rotateAngleZ = wiggle / 2;
	}

	private void sleep() {
		body.rotateAngleZ = -PI / 2;
		body.rotateAngleX = -PI / 18;
		body.rotationPointX -= 1.5F;
		body.rotationPointY += 1.5F;
		body.rotationPointZ -= 1.5F;
		tail.rotateAngleX = -2.1817F;
		tail.rotationPointX -= 0.7F;
		tail.rotationPointY += 0.9F;
		tail.rotationPointZ += 0.6F;
		head.rotationPointX -= 2;
		head.rotationPointY += 2.8F;
		head.rotationPointZ -= 4;
	}

	private void sit() {
		body.rotateAngleX = -0.96F;
		body.rotationPointY += 3 * SCALE;
		body.rotationPointZ -= 4.5F * SCALE;
		tail.rotateAngleX = 0.96F;
		tail.rotationPointY -= 0.6F;
		tail.rotationPointZ -= 2 * SCALE;
		head.rotationPointY -= 0.75F;
		rightFrontLeg.rotateAngleX = leftFrontLeg.rotateAngleX = -PI / 12;
		rightFrontLeg.rotationPointZ -= 1.5F;
		leftFrontLeg.rotationPointZ -= 1.5F;
		rightHindLeg.rotationPointZ -= 3.75F;
		leftHindLeg.rotationPointZ -= 3.75F;
		//Or else they flicker where they touch
		rightFrontLeg.rotationPointX += 0.01F;
		leftFrontLeg.rotationPointX -= 0.01F;
		rightHindLeg.rotationPointX += 0.01F;
		leftHindLeg.rotationPointX -= 0.01F;
	}
}
