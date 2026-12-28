package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.ducks.IZombifiedPiglin;
import ganymedes01.etfuturum.entities.EntityAbstractPiglin;
import ganymedes01.etfuturum.entities.EntityPiglin;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

import java.util.UUID;

/**
 * Piglins, piglin brutes, zombie pigmen, and the armor of all of them. Babies have a shape of their own.
 */
public class ModelPiglin extends ModelBiped {

	private static final float PI = (float) Math.PI;
	private static final float RADIANS = PI / 180;
	private static final float BABY_EAR_ANGLE = 5 * RADIANS;
	private static final float ADULT_EAR_ANGLE = 30 * RADIANS;

	/** Without the behavior of newer versions, angry zombie pigmen are faster, and that is all that clients know about their anger. */
	private static final UUID PIGMAN_ANGER = UUID.fromString("49455A49-7EC5-45BA-B886-3B90B23A1718");

	private final boolean isBaby;
	private final boolean isBabyArmor;
	private final AnimatedPart root = new AnimatedPart(this);
	private AnimatedPart leftEar;
	private AnimatedPart rightEar;
	private float partialTicks;

	private ModelPiglin(boolean isBaby, boolean isArmor) {
		this.isBaby = isBaby;
		isBabyArmor = isBaby && isArmor;
		textureWidth = 64;
		textureHeight = isArmor ? 32 : 64;
	}

	/**
	 * The mob itself.
	 */
	public static ModelPiglin createSkin(boolean isBaby) {
		ModelPiglin model = new ModelPiglin(isBaby, false);
		if (isBaby) {
			model.addBabyParts();
		} else {
			model.addAdultParts();
		}
		model.bipedHeadwear.showModel = false;
		return model;
	}

	public static ModelPiglin createArmor(boolean isBaby, float grow) {
		ModelPiglin model = new ModelPiglin(isBaby, true);
		model.addArmorParts(grow);
		return model;
	}

	private void setParts(AnimatedPart head, AnimatedPart hat, AnimatedPart body, AnimatedPart rightArm, AnimatedPart leftArm, AnimatedPart rightLeg, AnimatedPart leftLeg) {
		bipedHead = head;
		bipedHeadwear = hat;
		bipedBody = body;
		bipedRightArm = rightArm;
		bipedLeftArm = leftArm;
		bipedRightLeg = rightLeg;
		bipedLeftLeg = leftLeg;
	}

	private void addAdultParts() {
		AnimatedPart head = root.child("head", 0, 0, 0)
				.box(0, 0, -5, -8, -4, 10, 8, 8)
				.box(31, 1, -2, -4, -5, 4, 4, 1)
				.box(2, 4, 2, -2, -5, 1, 2, 1)
				.box(2, 0, -3, -2, -5, 1, 2, 1);
		leftEar = head.child("left_ear", 4.5F, -6, 0, 0, 0, -ADULT_EAR_ANGLE).box(51, 6, 0, 0, -2, 1, 5, 4);
		rightEar = head.child("right_ear", -4.5F, -6, 0, 0, 0, ADULT_EAR_ANGLE).box(39, 6, -1, 0, -2, 1, 5, 4);
		setParts(head, root.child("hat", 0, 0, 0),
				root.child("body", 0, 0, 0).box(16, 16, -4, 0, -2, 8, 12, 4).box(16, 32, -4, 0, -2, 8, 12, 4, 0.25F),
				root.child("right_arm", -5, 2, 0).box(40, 16, -3, -2, -2, 4, 12, 4).box(40, 32, -3, -2, -2, 4, 12, 4, 0.25F),
				root.child("left_arm", 5, 2, 0).box(32, 48, -1, -2, -2, 4, 12, 4).box(48, 48, -1, -2, -2, 4, 12, 4, 0.25F),
				root.child("right_leg", -1.9F, 12, 0).box(0, 16, -2, 0, -2, 4, 12, 4).box(0, 32, -2, 0, -2, 4, 12, 4, 0.25F),
				root.child("left_leg", 1.9F, 12, 0).box(16, 48, -2, 0, -2, 4, 12, 4).box(0, 48, -2, 0, -2, 4, 12, 4, 0.25F));
	}

	private void addBabyParts() {
		AnimatedPart head = root.child("head", 0, 15, 0)
				.box(21, 30, -1.5F, -3, -4.5F, 3, 3, 1)
				.box(0, 0, -4.5F, -6, -3.5F, 9, 6, 7);
		leftEar = head.child("left_ear", 4.2F, -4, 0, 0, 0, -BABY_EAR_ANGLE);
		leftEar.child("left_ear_box", 1, 1.75F, 0, 0, 0, -0.6109F).box(0, 21, -0.5F, -3, -2, 1, 6, 4);
		rightEar = head.child("right_ear", -4.2F, -4, 0, 0, 0, BABY_EAR_ANGLE);
		rightEar.child("right_ear_box", -1, 1.75F, 0, 0, 0, 0.6109F).box(18, 13, -0.5F, -3, -2, 1, 6, 4);
		setParts(head, root.child("hat", 0, 0, 0),
				root.child("body", 0, 18, -0.5F).box(0, 13, -3, -3, -1, 6, 5, 3),
				root.child("right_arm", -4, 15, 0).box(10, 30, -1, 0, -1.5F, 2, 5, 3),
				root.child("left_arm", 4, 15, 0).box(28, 13, -1, 0, -1.5F, 2, 5, 3),
				root.child("right_leg", -1.5F, 20, 0).box(22, 23, -1.5F, 0, -1.5F, 3, 4, 3),
				root.child("left_leg", 1.5F, 20, 0).box(10, 23, -1.5F, 0, -1.5F, 3, 4, 3));
	}

	private void addArmorParts(float grow) {
		float shoulder = isBaby ? 15 : 0;
		float hip = isBaby ? 20 : 12;
		//The boxes of babies are shrunk to the size of their body
		float shoulderX = isBaby ? 4 : 5;
		float armX = isBaby ? -2 : -3;
		float armY = isBaby ? 0 : -2;
		setParts(root.child("head", 0, shoulder, 0).box(0, 0, -4, -8, -4, 8, 8, 8, grow),
				root.child("hat", 0, shoulder, 0).box(32, 0, -4, -8, -4, 8, 8, 8, grow + 0.5F),
				root.child("body", 0, shoulder, 0).box(16, 16, -4, 0, -2, 8, 12, 4, grow),
				root.child("right_arm", -shoulderX, isBaby ? 15 : 2, 0).box(40, 16, armX, armY, -2, 4, 12, 4, grow),
				root.child("left_arm", shoulderX, isBaby ? 15 : 2, 0).mirroredBox(40, 16, -4 - armX, armY, -2, 4, 12, 4, grow),
				root.child("right_leg", isBaby ? -1.5F : -1.9F, hip, 0).box(0, 16, -2, 0, -2, 4, 12, 4, grow),
				root.child("left_leg", isBaby ? 1.5F : 1.9F, hip, 0).mirroredBox(0, 16, -2, 0, -2, 4, 12, 4, grow));
	}

	private static void scale(Object part, float x, float y, float z) {
		AnimatedPart animated = (AnimatedPart) part;
		animated.scaleX = x;
		animated.scaleY = y;
		animated.scaleZ = z;
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		root.render(scale);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		root.resetAll();
		if (isBabyArmor) {
			scale(bipedHead, 1.125F, 0.75F, 0.875F);
			scale(bipedHeadwear, 1.125F, 0.75F, 0.875F);
			scale(bipedBody, 0.75F, 0.4167F, 0.75F);
			scale(bipedRightArm, 0.5F, 0.4167F, 0.75F);
			scale(bipedLeftArm, 0.5F, 0.4167F, 0.75F);
			scale(bipedRightLeg, 0.75F, 0.3333F, 0.75F);
			scale(bipedLeftLeg, 0.75F, 0.3333F, 0.75F);
		}
		bipedHead.rotateAngleY = headYaw * RADIANS;
		bipedHead.rotateAngleX = headPitch * RADIANS;
		walk(limbSwing, limbSwingAmount);
		boolean hasWeapon = entity instanceof EntityLivingBase living && living.getHeldItem() != null;
		if (hasWeapon) {
			bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F - PI / 10;
		}
		if (entity instanceof EntityAbstractPiglin piglin) {
			pose(piglin, age);
		} else {
			punch();
			boolean isAngry = entity instanceof IZombifiedPiglin zombified && zombified.etfuturum$isAggressive() || entity instanceof EntityLivingBase living && living.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getModifier(PIGMAN_ANGER) != null;
			WeaponPose.stretchOut(bipedRightArm, bipedLeftArm, isBaby && hasWeapon ? 0 : isAngry ? -PI / 1.5F : -PI / 2.25F, onGround);
			WeaponPose.bob(bipedRightArm, bipedLeftArm, age);
		}
		if (SpearPose.isHeldBy(entity)) {
			SpearPose.poseArms(this, (EntityLivingBase) entity, limbSwing, limbSwingAmount, age);
		}
		if (leftEar != null && !(entity instanceof EntityPiglin piglin && piglin.isDancing())) {
			float angle = isBaby ? BABY_EAR_ANGLE : ADULT_EAR_ANGLE;
			float speed = age * 0.1F + limbSwing * 0.5F;
			float strength = 0.08F + limbSwingAmount * 0.4F;
			leftEar.rotateAngleZ = -angle - MathHelper.cos(speed * 1.2F) * strength;
			rightEar.rotateAngleZ = angle + MathHelper.cos(speed) * strength;
		}
		bipedHeadwear.rotationPointX = bipedHead.rotationPointX;
		bipedHeadwear.rotationPointY = bipedHead.rotationPointY;
		bipedHeadwear.rotateAngleX = bipedHead.rotateAngleX;
		bipedHeadwear.rotateAngleY = bipedHead.rotateAngleY;
	}

	private void walk(float limbSwing, float limbSwingAmount) {
		float swing = MathHelper.cos(limbSwing * 0.6662F);
		bipedRightArm.rotateAngleX = -swing * limbSwingAmount;
		bipedLeftArm.rotateAngleX = swing * limbSwingAmount;
		if (isRiding) {
			bipedRightArm.rotateAngleX -= PI / 5;
			bipedLeftArm.rotateAngleX -= PI / 5;
			bipedRightLeg.rotateAngleX = bipedLeftLeg.rotateAngleX = -1.4137167F;
			bipedRightLeg.rotateAngleY = PI / 10;
			bipedLeftLeg.rotateAngleY = -PI / 10;
			bipedRightLeg.rotateAngleZ = 0.07853982F;
			bipedLeftLeg.rotateAngleZ = -0.07853982F;
		} else {
			bipedRightLeg.rotateAngleX = swing * 1.4F * limbSwingAmount;
			bipedLeftLeg.rotateAngleX = -swing * 1.4F * limbSwingAmount;
		}
	}

	private void pose(EntityAbstractPiglin piglin, float age) {
		EntityAbstractPiglin.ArmPose pose = piglin.getArmPose();
		if (pose == EntityAbstractPiglin.ArmPose.ATTACKING_WITH_MELEE_WEAPON && onGround > 0) {
			WeaponPose.swingDown(bipedRightArm, bipedLeftArm, onGround, age);
			return;
		}
		punch();
		if (piglin instanceof EntityPiglin thrower && onGround <= 0) {
			punch(bipedLeftArm, bipedRightArm, thrower.getOffhandSwing(partialTicks), -1);
		}
		WeaponPose.bob(bipedRightArm, bipedLeftArm, age);
		switch (pose) {
			case ATTACKING_WITH_MELEE_WEAPON -> bipedRightArm.rotateAngleX = -1.8F;
			case CROSSBOW_HOLD -> CrossbowPose.hold(bipedHead, bipedRightArm, bipedLeftArm);
			case CROSSBOW_CHARGE -> CrossbowPose.charge(bipedRightArm, bipedLeftArm, ((EntityPiglin) piglin).getCrossbowCharge(partialTicks));
			case ADMIRING_ITEM -> {
				bipedHead.rotateAngleX = 0.5F;
				bipedHead.rotateAngleY = 0;
				bipedLeftArm.rotateAngleX = -0.9F;
				bipedLeftArm.rotateAngleY = 0.5F;
			}
			case DANCING -> dance(age / 60);
			default -> {
			}
		}
	}

	private void dance(float time) {
		float beat = MathHelper.sin(time * 40);
		if (rightEar != null) {
			rightEar.rotateAngleZ = PI / 6 + MathHelper.sin(time * 30) * 10 * RADIANS;
			leftEar.rotateAngleZ = -PI / 6 - MathHelper.cos(time * 30) * 10 * RADIANS;
		}
		bipedHead.rotationPointX += MathHelper.sin(time * 10);
		bipedHead.rotationPointY += beat + 0.4F;
		bipedRightArm.rotateAngleZ = (70 + MathHelper.cos(time * 40) * 10) * RADIANS;
		bipedLeftArm.rotateAngleZ = -bipedRightArm.rotateAngleZ;
		bipedRightArm.rotationPointY += beat * 0.5F - 0.5F;
		bipedLeftArm.rotationPointY += beat * 0.5F + 0.5F;
		bipedBody.rotationPointY += beat * 0.35F;
	}

	private void punch() {
		punch(bipedRightArm, bipedLeftArm, onGround, 1);
	}

	/**
	 * The normal hit, with the whole upper body.
	 *
	 * @param side -1 if it is mirrored
	 */
	private void punch(ModelRenderer hand, ModelRenderer otherHand, float progress, int side) {
		if (progress <= 0) {
			return;
		}
		float turn = MathHelper.sin(MathHelper.sqrt_float(progress) * PI * 2) * 0.2F * side;
		bipedBody.rotateAngleY = turn;
		float armRadius = isBaby ? 2.5F : 5;
		bipedRightArm.rotationPointX = -MathHelper.cos(turn) * armRadius;
		bipedRightArm.rotationPointZ = MathHelper.sin(turn) * armRadius;
		bipedLeftArm.rotationPointX = -bipedRightArm.rotationPointX;
		bipedLeftArm.rotationPointZ = -bipedRightArm.rotationPointZ;
		float rest = (1 - progress) * (1 - progress);
		float hit = MathHelper.sin((1 - rest * rest) * PI);
		float reach = MathHelper.sin(progress * PI) * (0.7F - bipedHead.rotateAngleX) * 0.75F;
		hand.rotateAngleX -= hit * 1.2F + reach;
		hand.rotateAngleY = turn * 3;
		hand.rotateAngleZ = -MathHelper.sin(progress * PI) * 0.4F * side;
		otherHand.rotateAngleY = turn;
		otherHand.rotateAngleX += turn * side;
	}
}
