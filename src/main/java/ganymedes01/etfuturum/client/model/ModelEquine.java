package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.MathHelper;

/**
 * Horses, donkeys and mules of newer versions, and the armor and saddles that are drawn over them.
 */
public class ModelEquine extends AnimatedModel<EntityHorse> {

	protected static final float PI = (float) Math.PI;
	private static final float MAX_YAW = 20;

	protected AnimatedPart body;
	protected AnimatedPart head;
	protected AnimatedPart tail;
	protected AnimatedPart rightHindLeg;
	protected AnimatedPart leftHindLeg;
	protected AnimatedPart rightFrontLeg;
	protected AnimatedPart leftFrontLeg;
	private AnimatedPart rightChest, leftChest;
	private AnimatedPart rightReins, leftReins;

	/** How the legs move when it rears up. */
	protected float rearingHindAngle = PI / 12;
	protected float rearingFrontAngle = -PI / 3;
	protected float rearingFrontRise = 12;
	protected float rearingFrontShift = 4;
	protected float tailAngle = PI / 6;
	protected float tailShift = 1;

	protected ModelEquine() {
		super(64, 64);
	}

	private ModelEquine(boolean isDonkey, float grow) {
		this();
		body = root.child("body", 0, 11, 5).box(0, 32, -5, -8, -17, 10, 10, 22, 0.05F);
		tail = body.child("tail", 0, -5, 2, PI / 6).box(42, 36, -1.5F, 0, 0, 3, 14, 4, grow);
		head = root.child("head", 0, 4, -12, PI / 6).box(0, 35, -2.05F, -6, -2, 4, 12, 7).box(0, 13, -3, -11, -2, 6, 5, 7, grow).box(56, 36, -1, -11, 5.01F, 2, 16, 2, grow)
				.box(0, 25, -2, -11, -7, 4, 5, 5, grow);
		if (isDonkey) {
			head.child("left_ear", 1.25F, -10, 4, PI / 12, 0, PI / 12).box(0, 12, -1, -7, 0, 2, 7, 1);
			head.child("right_ear", -1.25F, -10, 4, PI / 12, 0, -PI / 12).box(0, 12, -1, -7, 0, 2, 7, 1);
			leftChest = body.child("left_chest", 6, -8, 0, 0, -PI / 2, 0).box(26, 21, -4, 0, -2, 8, 8, 3);
			rightChest = body.child("right_chest", -6, -8, 0, 0, PI / 2, 0).box(26, 21, -4, 0, -2, 8, 8, 3);
		} else {
			head.box(19, 16, 0.55F, -13, 4, 2, 3, 1, -0.001F).box(19, 16, -2.55F, -13, 4, 2, 3, 1, -0.001F);
		}
		leftHindLeg = root.child("left_hind_leg", 4, 14, 7).mirroredBox(48, 21, -3, -1.01F, -1, 4, 11, 4, grow);
		rightHindLeg = root.child("right_hind_leg", -4, 14, 7).box(48, 21, -1, -1.01F, -1, 4, 11, 4, grow);
		leftFrontLeg = root.child("left_front_leg", 4, 14, -10).mirroredBox(48, 21, -3, -1.01F, -1.9F, 4, 11, 4, grow);
		rightFrontLeg = root.child("right_front_leg", -4, 14, -10).box(48, 21, -1, -1.01F, -1.9F, 4, 11, 4, grow);
	}

	public static ModelEquine createHorse() {
		return new ModelEquine(false, 0);
	}

	public static ModelEquine createDonkey() {
		return new ModelEquine(true, 0);
	}

	public static ModelEquine createArmor() {
		return new ModelEquine(false, 0.1F);
	}

	public static ModelEquine createSaddle() {
		ModelEquine model = createHorse();
		model.body.box(26, 0, -5, -8, -9, 10, 9, 9, 0.5F);
		model.head.box(29, 5, 2, -9, -6, 1, 2, 2).box(29, 5, -3, -9, -6, 1, 2, 2).box(1, 1, -3, -11, -1.9F, 6, 5, 6, 0.22F).box(19, 0, -2, -11, -4, 4, 5, 2, 0.2F);
		model.leftReins = model.head.child("left_reins", 0, 0, 0, -PI / 6).box(32, 2, 3.1F, -6, -8, 0, 3, 16);
		model.rightReins = model.head.child("right_reins", 0, 0, 0, -PI / 6).box(32, 2, -3.1F, -6, -8, 0, 3, 16);
		return model;
	}

	@Override
	protected void animate(EntityHorse horse, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float partialTicks = age - horse.ticksExisted;
		float eating = horse.getGrassEatingAmount(partialTicks);
		float rearing = horse.getRearingAmount(partialTicks);
		float standing = 1 - rearing;
		if (leftChest != null) {
			leftChest.showModel = rightChest.showModel = horse.isChested();
		}
		if (leftReins != null) {
			leftReins.showModel = rightReins.showModel = horse.riddenByEntity != null;
		}

		float pitch = headPitch * RADIANS;
		if (limbSwingAmount > 0.2F) {
			pitch += MathHelper.cos(limbSwing * 0.8F) * 0.15F * limbSwingAmount;
		}
		head.rotateAngleX = getHeadAngle(pitch, eating, rearing, horse.func_110201_q/*getMouthOpenness*/(partialTicks), age);
		head.rotateAngleY = MathHelper.clamp_float(headYaw, -MAX_YAW, MAX_YAW) * RADIANS * (rearing + 1 - Math.max(rearing, eating));
		moveHead(eating, rearing);

		body.rotateAngleX = -PI / 4 * rearing;
		float step = MathHelper.cos((horse.isInWater() ? 0.2F : 1) * limbSwing * 0.6662F + PI) * limbSwingAmount * standing;
		float kick = MathHelper.cos(age * 0.6F + PI);
		leftHindLeg.rotateAngleX = rearingHindAngle * rearing - step * 0.5F;
		rightHindLeg.rotateAngleX = rearingHindAngle * rearing + step * 0.5F;
		leftFrontLeg.rotateAngleX = (rearingFrontAngle + kick) * rearing + step * 0.8F;
		rightFrontLeg.rotateAngleX = (rearingFrontAngle - kick) * rearing - step * 0.8F;
		leftFrontLeg.rotationPointY -= rearingFrontRise * rearing;
		leftFrontLeg.rotationPointZ += rearingFrontShift * rearing;
		rightFrontLeg.rotationPointY = leftFrontLeg.rotationPointY;
		rightFrontLeg.rotationPointZ = leftFrontLeg.rotationPointZ;

		tail.rotateAngleX = tailAngle + limbSwingAmount * 0.75F;
		tail.rotationPointY += limbSwingAmount * tailShift;
		tail.rotationPointZ += limbSwingAmount * 2 * tailShift;
		tail.rotateAngleY = horse.field_110278_bp/*tailCounter*/ > 0 ? MathHelper.cos(age * 0.7F) : 0;
	}

	protected float getHeadAngle(float pitch, float eating, float rearing, float feeding, float age) {
		return rearing * (PI / 12 + pitch) + eating * (2.1817F + MathHelper.sin(age) * 0.05F)
				+ (1 - Math.max(rearing, eating)) * (PI / 6 + pitch + feeding * MathHelper.sin(age) * 0.05F);
	}

	protected void moveHead(float eating, float rearing) {
		head.rotationPointY += Utils.lerp(eating, -8 * rearing, 7);
		head.rotationPointZ = Utils.lerp(rearing, head.rotationPointZ, -4);
	}
}
