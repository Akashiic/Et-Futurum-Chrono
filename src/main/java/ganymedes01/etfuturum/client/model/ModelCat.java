package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.entities.EntityCat;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.MathHelper;

/**
 * Cats, and their collar, which is a bit bigger. Also small ocelots.
 */
public class ModelCat<T extends EntityOcelot> extends AnimatedModel<T> {

	private static final float COLLAR_SIZE = 0.01F;
	private static final float WALK_SPEED = 0.6662F;
	private static final float HALF_PI = (float) Math.PI / 2;
	private static final float RELAXED_HEAD_ANGLE = -0.5818F;

	private final boolean isBaby;
	private final AnimatedPart head, body, tail1, tail2, leftHindLeg, rightHindLeg, leftFrontLeg, rightFrontLeg;

	public ModelCat(boolean isBaby, boolean isCollar) {
		super(isBaby ? 32 : 64, 32);
		this.isBaby = isBaby;
		if (isBaby) {
			addBabyParts(isCollar ? COLLAR_SIZE : 0);
		} else {
			addAdultParts(isCollar ? COLLAR_SIZE : 0);
		}
		head = root.get("head");
		body = root.get("body");
		tail1 = root.get("tail1");
		tail2 = root.get("tail2");
		leftHindLeg = root.get("left_hind_leg");
		rightHindLeg = root.get("right_hind_leg");
		leftFrontLeg = root.get("left_front_leg");
		rightFrontLeg = root.get("right_front_leg");
	}

	private void addAdultParts(float grow) {
		root.child("head", 0, 15, -9).box(0, 0, -2.5F, -2, -3, 5, 4, 5, grow).box(0, 24, -1.5F, -0.001F, -4, 3, 2, 2, grow).box(0, 10, -2, -3, 0, 1, 1, 2, grow)
				.box(6, 10, 1, -3, 0, 1, 1, 2, grow);
		root.child("body", 0, 12, -10, HALF_PI).box(20, 0, -2, 3, -8, 4, 16, 6, grow);
		root.child("tail1", 0, 15, 8, 0.9F).box(0, 15, -0.5F, 0, 0, 1, 8, 1, grow);
		root.child("tail2", 0, 20, 14).box(4, 15, -0.5F, 0, 0, 1, 8, 1, -0.02F);
		root.child("left_hind_leg", 1.1F, 18, 5).box(8, 13, -1, 0, 1, 2, 6, 2, grow);
		root.child("right_hind_leg", -1.1F, 18, 5).box(8, 13, -1, 0, 1, 2, 6, 2, grow);
		root.child("left_front_leg", 1.2F, 14.1F, -5).box(40, 0, -1, 0, 0, 2, 10, 2, grow);
		root.child("right_front_leg", -1.2F, 14.1F, -5).box(40, 0, -1, 0, 0, 2, 10, 2, grow);
	}

	private void addBabyParts(float grow) {
		root.child("head", 0, 20, -3.125F).box(0, 0, -2.5F, -3, -2.875F, 5, 4, 4, grow).box(18, 0, -2, -4, -0.875F, 1, 1, 2, grow).box(24, 0, 1, -4, -0.875F, 1, 1, 2, grow)
				.box(18, 3, -1.5F, -1, -3.875F, 3, 2, 1, grow);
		root.child("body", 0, 20.5F, 0.5F).box(0, 8, -2, -1.5F, -3.5F, 4, 3, 7, grow);
		root.child("tail1", 0, 19.107F, 3.9151F, -0.5672F).box(0, 18, -0.5F, -0.107F, 0.0849F, 1, 1, 5, grow);
		root.child("tail2", 0, 0, 0);
		root.child("left_hind_leg", 1, 22, 2.5F).box(18, 22, -0.5F, 0, -1, 1, 2, 2, grow);
		root.child("right_hind_leg", -1, 22, 2.5F).box(12, 22, -0.5F, 0, -1, 1, 2, 2, grow);
		root.child("left_front_leg", 1, 22, -1.5F).box(18, 18, -0.5F, 0, -1, 1, 2, 2, grow);
		root.child("right_front_leg", -1, 22, -1.5F).box(12, 18, -0.5F, 0, -1, 1, 2, 2, grow);
	}

	@Override
	protected void animate(T ocelot, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		boolean isSneaking = ocelot.isSneaking();
		boolean isSprinting = !isSneaking && ocelot.isSprinting();
		if (isSneaking || isSprinting) {
			if (isSneaking) {
				body.rotationPointY += 1;
				head.rotationPointY += 2;
				tail1.rotationPointY += 1;
				tail2.rotationPointY -= 4;
			} else {
				tail2.rotationPointY = tail1.rotationPointY;
			}
			tail2.rotationPointZ += 2;
			tail1.rotateAngleX = HALF_PI;
			tail2.rotateAngleX = HALF_PI;
		}
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		if (!ocelot.isSitting()) {
			walk(limbSwing, limbSwingAmount, isSneaking, isSprinting);
		} else if (isBaby) {
			sitAsBaby();
		} else {
			sit();
		}
		if (ocelot instanceof EntityCat cat) {
			rest(cat, age - cat.ticksExisted);
		}
	}

	private void rest(EntityCat cat, float partialTicks) {
		float lying = cat.getLyingAmount(partialTicks);
		if (lying > 0) {
			if (isBaby) {
				lieAsBaby(lying, cat.getLyingTailAmount(partialTicks));
			} else {
				lie(lying, cat.getLyingTailAmount(partialTicks));
			}
		}
		float relaxed = cat.getRelaxedAmount(partialTicks);
		if (relaxed > 0) {
			head.rotateAngleX = Utils.lerp(relaxed, head.rotateAngleX, RELAXED_HEAD_ANGLE);
		}
	}

	private void walk(float limbSwing, float amount, boolean isSneaking, boolean isSprinting) {
		float swing = limbSwing * WALK_SPEED;
		float opposite = swing + (float) Math.PI;
		if (isSprinting) {
			leftHindLeg.rotateAngleX = MathHelper.cos(swing) * amount;
			rightHindLeg.rotateAngleX = MathHelper.cos(swing + 0.3F) * amount;
			leftFrontLeg.rotateAngleX = MathHelper.cos(opposite + 0.3F) * amount;
			rightFrontLeg.rotateAngleX = MathHelper.cos(opposite) * amount;
		} else {
			leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = MathHelper.cos(swing) * amount;
			rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = MathHelper.cos(opposite) * amount;
		}
		float tailSwing = isSprinting ? 0.1F : isSneaking ? 0.15F : 0.25F;
		tail2.rotateAngleX = 1.7279F + tailSwing * (float) Math.PI * MathHelper.cos(limbSwing) * amount;
	}

	private void sit() {
		body.rotateAngleX = (float) Math.PI / 4;
		body.rotationPointY -= 4;
		body.rotationPointZ += 5;
		head.rotationPointY -= 3.3F;
		head.rotationPointZ += 1;
		tail1.rotationPointY += 8;
		tail1.rotationPointZ -= 2;
		tail2.rotationPointY += 2;
		tail2.rotationPointZ -= 0.8F;
		tail1.rotateAngleX = 1.7279F;
		tail2.rotateAngleX = 2.6704F;
		for (AnimatedPart leg : new AnimatedPart[]{leftFrontLeg, rightFrontLeg}) {
			leg.rotateAngleX = (float) -Math.PI / 20;
			leg.rotationPointY += 2;
			leg.rotationPointZ -= 2;
		}
		for (AnimatedPart leg : new AnimatedPart[]{leftHindLeg, rightHindLeg}) {
			leg.rotateAngleX = -HALF_PI;
			leg.rotationPointY += 3;
			leg.rotationPointZ -= 4;
		}
	}

	private void sitAsBaby() {
		body.rotateAngleX -= 0.4363F;
		body.rotationPointY += 1.25F;
		head.rotationPointZ += 0.75F;
		tail1.rotateAngleX += 0.5454F;
		tail1.rotationPointY += 4;
		tail1.rotationPointZ -= 0.9F;
		leftHindLeg.rotationPointZ -= 0.9F;
		rightHindLeg.rotationPointZ -= 0.9F;
	}

	private void lie(float amount, float tailAmount) {
		head.rotateAngleZ = Utils.lerp(amount, head.rotateAngleZ, -1.2708F);
		head.rotateAngleY = Utils.lerp(amount, head.rotateAngleY, 1.2708F);
		leftFrontLeg.rotateAngleX = -1.2708F;
		rightFrontLeg.rotateAngleX = -0.4708F;
		rightFrontLeg.rotateAngleZ = -0.2F;
		rightFrontLeg.rotationPointX += 1;
		leftHindLeg.rotateAngleX = -0.4F;
		rightHindLeg.rotateAngleX = 0.5F;
		rightHindLeg.rotateAngleZ = -0.5F;
		rightHindLeg.rotationPointX += 0.8F;
		rightHindLeg.rotationPointY += 2;
		tail1.rotateAngleX = Utils.lerp(tailAmount, tail1.rotateAngleX, 0.8F);
		tail2.rotateAngleX = Utils.lerp(tailAmount, tail2.rotateAngleX, -0.4F);
	}

	private void lieAsBaby(float amount, float tailAmount) {
		body.rotationPointX += 1;
		head.rotateAngleX = Utils.lerp(amount, head.rotateAngleX, (float) Math.PI / 18);
		head.rotateAngleZ = Utils.lerp(amount, head.rotateAngleZ, (float) -Math.PI * 5 / 12);
		head.rotationPointX += 1.5F;
		head.rotationPointY += 0.75F;
		head.rotationPointZ -= 0.5F;
		rightFrontLeg.rotateAngleX = (float) -Math.PI / 4;
		rightFrontLeg.rotationPointX += 3.5F;
		rightFrontLeg.rotationPointY -= 0.5F;
		leftFrontLeg.rotateAngleX = -HALF_PI;
		leftFrontLeg.rotationPointX += 1.5F;
		leftFrontLeg.rotationPointY -= 1;
		leftFrontLeg.rotationPointZ -= 2;
		rightHindLeg.rotateAngleX = (float) Math.PI * 2 / 9;
		rightHindLeg.rotateAngleY = (float) Math.PI / 9;
		rightHindLeg.rotateAngleZ = (float) -Math.PI / 9;
		rightHindLeg.rotationPointX += 2.5F;
		rightHindLeg.rotationPointY -= 0.25F;
		rightHindLeg.rotationPointZ += 0.5F;
		leftHindLeg.rotationPointX += 1.5F;
		leftHindLeg.rotationPointZ -= 1;
		tail1.rotateAngleX += Utils.lerp(tailAmount, tail1.rotateAngleX, (float) -Math.PI / 6);
		tail1.rotateAngleZ -= tailAmount * (float) Math.PI / 18;
		tail1.rotationPointX += 1;
		tail1.rotationPointY += 0.5F;
		tail1.rotationPointZ -= 0.25F;
	}
}
