package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityWarden;
import net.minecraft.util.MathHelper;

import java.util.Map;

public class ModelWarden extends AnimatedModel<EntityWarden> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("warden");

	private static final float PI = (float) Math.PI;

	/**
	 * What of it is visible, the other parts exist but are empty.
	 */
	public enum Parts {
		ALL, TENDRILS, BODY, LIMBS, WITHOUT_RIBS;

		private boolean hasBody() {
			return this != TENDRILS && this != LIMBS;
		}

		private boolean hasLimbs() {
			return this != TENDRILS && this != BODY;
		}

		private boolean hasTendrils() {
			return this == ALL || this == TENDRILS;
		}
	}

	private final AnimatedPart body;
	private final AnimatedPart head;
	private final AnimatedPart rightTendril, leftTendril;
	private final AnimatedPart rightArm, leftArm;
	private final AnimatedPart rightLeg, leftLeg;

	public ModelWarden(Parts visible) {
		super(128, 128);
		AnimatedPart bone = root.child("bone", 0, 24, 0);
		body = bone.child("body", 0, -21, 0);
		AnimatedPart rightRibs = body.child("right_ribcage", -7, -2, -4);
		AnimatedPart leftRibs = body.child("left_ribcage", 7, -2, -4);
		head = body.child("head", 0, -13, 0);
		rightTendril = head.child("right_tendril", -8, -12, 0);
		leftTendril = head.child("left_tendril", 8, -12, 0);
		rightArm = body.child("right_arm", -13, -13, 1);
		leftArm = body.child("left_arm", 13, -13, 1);
		rightLeg = bone.child("right_leg", -5.9F, -13, 0);
		leftLeg = bone.child("left_leg", 5.9F, -13, 0);
		if (visible.hasBody()) {
			body.box(0, 0, -9, -13, -4, 18, 21, 11);
		}
		if (visible == Parts.ALL) {
			rightRibs.box(90, 11, -2, -11, -0.1F, 9, 21, 0);
			leftRibs.mirroredBox(90, 11, -7, -11, -0.1F, 9, 21, 0, 0);
		}
		if (visible.hasTendrils()) {
			rightTendril.box(52, 32, -16, -13, 0, 16, 16, 0);
			leftTendril.box(58, 0, 0, -13, 0, 16, 16, 0);
		}
		if (visible.hasLimbs()) {
			head.box(0, 32, -8, -16, -5, 16, 16, 10);
			rightArm.box(44, 50, -4, 0, -4, 8, 28, 8);
			leftArm.box(0, 58, -4, 0, -4, 8, 28, 8);
			rightLeg.box(76, 48, -3.1F, 0, -3, 6, 13, 6);
			leftLeg.box(76, 76, -2.9F, 0, -3, 6, 13, 6);
		}
	}

	@Override
	protected void animate(EntityWarden warden, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		walk(limbSwing * 0.8662F, limbSwingAmount);

		float sway = MathHelper.cos(age * 0.1F);
		float lean = MathHelper.sin(age * 0.1F);
		head.rotateAngleZ += 0.06F * sway;
		head.rotateAngleX += 0.06F * lean;
		body.rotateAngleZ += 0.025F * lean;
		body.rotateAngleX += 0.025F * sway;

		float tendrils = warden.getTendrilGlow(age - warden.ticksExisted) * (float) Math.cos(age * 2.25D) * PI * 0.1F;
		leftTendril.rotateAngleX = tendrils;
		rightTendril.rotateAngleX = -tendrils;

		ANIMATIONS.get("attack").apply(root, warden.attackAnimation, age);
		ANIMATIONS.get("sonic_boom").apply(root, warden.sonicBoomAnimation, age);
		ANIMATIONS.get("dig").apply(root, warden.digAnimation, age);
		ANIMATIONS.get("emerge").apply(root, warden.emergeAnimation, age);
		ANIMATIONS.get("roar").apply(root, warden.roarAnimation, age);
		ANIMATIONS.get("sniff").apply(root, warden.sniffAnimation, age);
	}

	private void walk(float step, float speed) {
		float strength = Math.min(0.5F, 3 * speed);
		float weakStrength = Math.min(0.35F, strength);
		float cos = MathHelper.cos(step);
		float sin = MathHelper.sin(step);
		head.rotateAngleZ += 0.3F * sin * strength;
		head.rotateAngleX += 1.2F * MathHelper.cos(step + PI / 2) * weakStrength;
		body.rotateAngleZ = 0.1F * sin * strength;
		body.rotateAngleX = cos * weakStrength;
		leftLeg.rotateAngleX = cos * strength;
		rightLeg.rotateAngleX = MathHelper.cos(step + PI) * strength;
		leftArm.rotateAngleX = -0.8F * cos * strength;
		rightArm.rotateAngleX = -0.8F * sin * strength;
	}
}
