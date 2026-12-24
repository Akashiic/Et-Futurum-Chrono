package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.elytra.IElytraPlayer;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.spear.SpearState;
import ganymedes01.etfuturum.spear.SpearType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * How spears are held, jabbed with and held forward, in the hand of others and in the own one.
 */
public final class SpearPose {

	private static final float PI = (float) Math.PI;
	private static final float RADIANS = PI / 180;
	private static final float FORWARD_MOVEMENT = 0.38F;
	private static final float HAND_DEPTH = 0.125F;
	private static final float HAND_HEIGHT = 0.03125F;

	private SpearPose() {
	}

	public static boolean isHeldBy(Entity entity) {
		return entity instanceof EntityLivingBase living && ItemSpear.isSpear(living.getHeldItem());
	}

	/**
	 * @return The ticks for which it is held forward, 0 if it isn't
	 */
	public static float getUseTime(EntityLivingBase holder, float partialTicks) {
		if (holder instanceof EntityPlayer player) {
			return player.isUsingItem() && ItemSpear.isSpear(player.getItemInUse()) ? player.getItemInUseDuration() + partialTicks : 0;
		}
		SpearState state = SpearState.peek(holder);
		return state == null || state.getUseTicks() == 0 ? 0 : state.getUseTicks() - 1 + partialTicks;
	}

	/**
	 * Replaces all that the model has done to the arms.
	 */
	public static void poseArms(ModelBiped model, EntityLivingBase holder, float limbSwing, float limbSwingAmount, float age) {
		ModelRenderer right = model.bipedRightArm;
		ModelRenderer left = model.bipedLeftArm;
		left.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * limbSwingAmount - (model.isRiding ? PI / 5 : 0);
		left.rotateAngleY = 0;
		left.rotateAngleZ = 0;
		boolean isGliding = holder instanceof IElytraPlayer player && player.etfu$isElytraFlying();
		right.rotateAngleX = MathHelper.clamp_float(-PI / 2 + model.bipedHead.rotateAngleX + 0.8F - (isGliding ? 55 * RADIANS : 0), -120 * RADIANS, 30 * RADIANS);
		right.rotateAngleY = MathHelper.clamp_float(model.bipedHead.rotateAngleY - 0.1F, -60 * RADIANS, 60 * RADIANS);
		right.rotateAngleZ = 0;

		ItemStack held = holder.getHeldItem();
		float useTime = getUseTime(holder, Minecraft.getMinecraft().timer.renderPartialTicks);
		if (useTime > 0) {
			Charge charge = new Charge(((ItemSpear) held.getItem()).getType(), useTime);
			right.rotateAngleX += RADIANS * (-40 * charge.raiseStart + 30 * charge.raiseMiddle - 20 * charge.raiseEnd + 20 * charge.lower + 10 * charge.raiseBack + 0.6F * charge.swaySlow * charge.swayStrength);
			right.rotateAngleY -= RADIANS * charge.swayFast * charge.swayStrength;
			right.rotateAngleZ -= RADIANS * charge.swaySlow * charge.swayStrength * 0.5F;
		}
		float swing = model.onGround;
		if (swing > 0) {
			if (!model.isChild) {
				float twist = MathHelper.sin(MathHelper.sqrt_float(swing) * PI * 2) * 0.2F;
				model.bipedBody.rotateAngleY = twist;
				right.rotationPointZ = MathHelper.sin(twist) * 5;
				right.rotationPointX = -MathHelper.cos(twist) * 5;
				left.rotationPointZ = -MathHelper.sin(twist) * 5;
				left.rotationPointX = MathHelper.cos(twist) * 5;
			}
			right.rotateAngleX += RADIANS * (90 * inOutSine(progress(swing, 0, 0.05F)) - 120 * inQuad(progress(swing, 0.05F, 0.2F)) + 30 * inOutExpo(progress(swing, 0.4F, 1)));
		}
		if (model.isSneak) {
			right.rotateAngleX += 0.4F;
			left.rotateAngleX += 0.4F;
		}
		WeaponPose.bob(right, left, age);
	}

	/**
	 * Moves the item in the hand of someone else.
	 */
	public static void transformInHand(EntityLivingBase holder, SpearType type, float partialTicks) {
		float swing = holder.getSwingProgress(partialTicks);
		float attack = inQuad(progress(swing, 0.05F, 0.2F));
		float retract = inOutExpo(progress(swing, 0.4F, 1));
		if (swing > 0) {
			rotateAround(-70 * (attack - retract), 1, 0, 0, 0, -HAND_DEPTH, HAND_DEPTH);
			GL11.glTranslatef(0, FORWARD_MOVEMENT * (attack - retract), 0);
		}
		float useTime = getUseTime(holder, partialTicks);
		if (useTime > 0) {
			Charge charge = new Charge(type, useTime);
			float hit = getHitStrength(holder, partialTicks);
			GL11.glTranslatef(0, -hit * 0.4F, -FORWARD_MOVEMENT * (1 - outBack(1 - charge.raise) - charge.raiseBack) + hit);
			rotateAround(-70 * (charge.raise - charge.raiseBack) + 40 * (attack - retract), 1, 0, 0, 0, -HAND_HEIGHT, HAND_DEPTH);
			rotateAround(90 * (charge.raise - charge.sway + 3 * retract + attack), 0, 1, 0, 0, 0, HAND_DEPTH);
		}
	}

	/**
	 * Moves the item in the own hand.
	 */
	public static void transformInOwnHand(EntityLivingBase holder, SpearType type, float partialTicks) {
		float useTime = getUseTime(holder, partialTicks);
		if (useTime > 0) {
			Charge charge = new Charge(type, useTime);
			GL11.glTranslatef(charge.raise * 0.15F - charge.raiseEnd * 0.05F - charge.sway * 0.1F + charge.swaySlow * 0.005F,
					(charge.raiseMiddle - charge.raise) * 0.075F + charge.swayFast * 0.01F,
					(charge.raiseStart - charge.raiseEnd) * 0.05F + charge.swaySlow * 0.005F);
			rotateAround(-65 * inOutBack(charge.raise) - 35 * charge.lower + 100 * charge.raiseBack - 0.5F * charge.swayFast, 1, 0, 0, 0, 0.1F, 0);
			rotateAround(90 * progress(charge.raise, 0.5F, 0.55F) - 90 * charge.sway - 2 * charge.swaySlow, 0, 1, 0, 0.15F, 0, 0);
			GL11.glTranslatef(0, -getHitStrength(holder, partialTicks), 0);
			return;
		}
		float swing = holder.getSwingProgress(partialTicks);
		if (swing > 0) {
			float start = inOutSine(progress(swing, 0, 0.05F));
			float middle = outBack(progress(swing, 0.05F, 0.2F));
			float end = inOutExpo(progress(swing, 0.4F, 1));
			GL11.glTranslatef(0.1F * (start - middle), -0.075F * (start - end), 0.65F * (start - middle));
			GL11.glRotatef(-70 * (start - end), 1, 0, 0);
			GL11.glTranslatef(0, 0, -0.25F * (end - middle));
		}
	}

	private static float getHitStrength(EntityLivingBase holder, float partialTicks) {
		SpearState state = SpearState.peek(holder);
		if (state == null) {
			return 0;
		}
		float ticks = state.getTicksSinceHit(holder, partialTicks);
		return 0.4F * (1 - pow4(1 - progress(ticks, 1, 3)) - inOutSine(progress(ticks, 3, 10)));
	}

	private static void rotateAround(float angle, float axisX, float axisY, float axisZ, float x, float y, float z) {
		GL11.glTranslatef(x, y, z);
		GL11.glRotatef(angle, axisX, axisY, axisZ);
		GL11.glTranslatef(-x, -y, -z);
	}

	private static float progress(float time, float start, float end) {
		return MathHelper.clamp_float((time - start) / (end - start), 0, 1);
	}

	private static float pow4(float x) {
		return x * x * x * x;
	}

	private static float inQuad(float x) {
		return x * x;
	}

	private static float inOutSine(float x) {
		return (1 - MathHelper.cos(PI * x)) / 2;
	}

	private static float inOutExpo(float x) {
		if (x <= 0 || x >= 1) {
			return x;
		}
		return (float) (x < 0.5F ? Math.pow(2, 20 * x - 10) / 2 : 1 - Math.pow(2, 10 - 20 * x) / 2);
	}

	private static float outBack(float x) {
		float rest = x - 1;
		return 1 + rest * rest * (2.70158F * rest + 1.70158F);
	}

	private static float inOutBack(float x) {
		if (x < 0.5F) {
			return 2 * x * x * (7.189819F * x - 2.5949094F);
		}
		float rest = 2 * x - 2;
		return (rest * rest * (3.5949094F * rest + 2.5949094F) + 2) / 2;
	}

	private static float outCubic(float x) {
		float rest = 1 - x;
		return 1 - rest * rest * rest;
	}

	private static float inOutElastic(float x) {
		if (x <= 0 || x >= 1) {
			return x;
		}
		double wave = Math.sin((20 * x - 11.125D) * Math.PI * 4 / 9);
		return (float) (x < 0.5F ? -Math.pow(2, 20 * x - 10) * wave / 2 : Math.pow(2, 10 - 20 * x) * wave / 2 + 1);
	}

	/**
	 * The parts of the movement while it is held forward, most of them from 0 to 1.
	 */
	private static final class Charge {

		private final float raise;
		private final float raiseStart;
		private final float raiseMiddle;
		private final float raiseEnd;
		/** Tilts to the side once it can't dismount anymore. */
		private final float sway;
		/** Sinks once it can't push back anymore. */
		private final float lower;
		/** Is held up again once it can't do damage anymore. */
		private final float raiseBack;
		private final float swayStrength;
		private final float swaySlow;
		private final float swayFast;

		private Charge(SpearType type, float time) {
			int swayEnd = type.delayTicks + type.dismountTicks;
			int lowerEnd = type.delayTicks + type.knockbackTicks;
			int raiseBackEnd = type.delayTicks + type.damageTicks;
			raise = progress(time, 0, type.delayTicks);
			raiseStart = progress(raise, 0, 0.5F);
			raiseMiddle = progress(raise, 0.5F, 0.8F);
			raiseEnd = progress(raise, 0.8F, 1);
			sway = progress(time, swayEnd - 20, swayEnd);
			lower = outCubic(inOutElastic(progress(time - 20, lowerEnd - 40, lowerEnd)));
			raiseBack = progress(time, raiseBackEnd - 5, raiseBackEnd);
			float swayRest = sway - 1;
			swayStrength = 2 * MathHelper.sqrt_float(1 - swayRest * swayRest) - 2 * (1 - MathHelper.sqrt_float(1 - raiseBack * raiseBack));
			swaySlow = MathHelper.sin(time * 19 * RADIANS) * swayStrength;
			swayFast = MathHelper.sin(time * 30 * RADIANS) * swayStrength;
		}
	}
}
