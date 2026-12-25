package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.elytra.IElytraPlayer;
import ganymedes01.etfuturum.pose.PlayerPoses;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Players that swim or crawl.
 */
public final class SwimPose {

	private static final float PI = (float) Math.PI;
	/** The arms go around once in this distance. */
	private static final float STROKE = 26;
	private static final float SPREAD_END = 14;
	private static final float PULL_END = 22;
	private static final float SPREAD = 1.8707964F;

	/** The arm in front of the camera stays where it is. */
	public static boolean isFirstPerson;

	private SwimPose() {
	}

	private static float getAmount(EntityPlayer player, float partialTicks) {
		if (isFirstPerson || player.isPlayerSleeping() || EtFuturumPlayer.get(player).isSpinAttacking() || isGliding(player)) {
			return 0;
		}
		return PlayerPoses.getState(player).getSwimAmount(partialTicks);
	}

	private static boolean isGliding(EntityPlayer player) {
		return player instanceof IElytraPlayer glider && glider.etfu$isElytraFlying();
	}

	public static void rotate(EntityPlayer player, float partialTicks) {
		float amount = getAmount(player, partialTicks);
		if (amount <= 0) {
			return;
		}
		float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
		GL11.glRotatef(amount * (player.isInWater() ? -90 - pitch : -90), 1, 0, 0);
		if (PlayerPoses.isLying(player)) {
			GL11.glTranslatef(0, -1, 0.3F);
		}
	}

	public static void poseLimbs(ModelBiped model, EntityPlayer player, float limbSwing) {
		float amount = getAmount(player, Minecraft.getMinecraft().timer.renderPartialTicks);
		if (amount <= 0) {
			return;
		}
		model.bipedHead.rotateAngleX = turn(amount, model.bipedHead.rotateAngleX, -PI / 4);
		model.bipedHeadwear.rotateAngleX = model.bipedHead.rotateAngleX;
		if (!player.isUsingItem() && !player.isEating() && !model.aimedBow) {
			poseArms(model, amount, model.onGround > 0 || SpearPose.isHeldBy(player) ? 0 : amount, limbSwing % STROKE);
		}
		model.bipedLeftLeg.rotateAngleX = blend(amount, model.bipedLeftLeg.rotateAngleX, 0.3F * MathHelper.cos(limbSwing / 3 + PI));
		model.bipedRightLeg.rotateAngleX = blend(amount, model.bipedRightLeg.rotateAngleX, 0.3F * MathHelper.cos(limbSwing / 3));
	}

	private static void poseArms(ModelBiped model, float left, float right, float stroke) {
		float x = 0;
		float z;
		if (stroke < SPREAD_END) {
			z = SPREAD * spread(stroke) / spread(SPREAD_END);
		} else if (stroke < PULL_END) {
			float pulled = (stroke - SPREAD_END) / (PULL_END - SPREAD_END);
			x = PI / 2 * pulled;
			z = SPREAD * (1 - pulled);
		} else {
			x = PI / 2 * (1 - (stroke - PULL_END) / (STROKE - PULL_END));
			z = 0;
		}
		model.bipedLeftArm.rotateAngleX = turn(left, model.bipedLeftArm.rotateAngleX, x);
		model.bipedLeftArm.rotateAngleY = turn(left, model.bipedLeftArm.rotateAngleY, PI);
		model.bipedLeftArm.rotateAngleZ = turn(left, model.bipedLeftArm.rotateAngleZ, PI + z);
		model.bipedRightArm.rotateAngleX = blend(right, model.bipedRightArm.rotateAngleX, x);
		model.bipedRightArm.rotateAngleY = blend(right, model.bipedRightArm.rotateAngleY, PI);
		model.bipedRightArm.rotateAngleZ = blend(right, model.bipedRightArm.rotateAngleZ, PI - z);
	}

	private static float spread(float stroke) {
		return -65 * stroke + stroke * stroke;
	}

	private static float blend(float amount, float from, float to) {
		return from + (to - from) * amount;
	}

	/**
	 * Takes the shorter way around.
	 */
	private static float turn(float amount, float from, float to) {
		float way = (to - from) % (2 * PI);
		if (way < -PI) {
			way += 2 * PI;
		}
		if (way >= PI) {
			way -= 2 * PI;
		}
		return from + way * amount;
	}
}
