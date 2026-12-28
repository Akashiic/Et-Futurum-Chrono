package ganymedes01.etfuturum.compat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.api.PlayerPoseAPI;
import ganymedes01.etfuturum.api.elytra.IElytraPlayer;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.offhand.Offhand;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.reflect.Method;

/**
 * 3D Futura Engine draws players with models of its own, which don't take the pose of ModelBiped. They would let the arm hang while it holds
 * up a shield, and everything about the place of the shield relies on that arm.
 */
public final class CompatFutura3D {

	private static final float PIXEL = 0.0625F;

	private static final String RIGHT_FOREARM = "RightForeArm";
	private static final String LEFT_FOREARM = "LeftForeArm";
	/** The bone that both arms are attached to. */
	private static final String SHOULDERS = "Arm";

	/** The models with the skin of the player. Others have their own way to let the arms hang. */
	private static final String STEVE = "builtin:misc/2_steve";
	private static final String ALEX = "builtin:misc/1_alex";

	private static boolean isLoaded;

	private final Method modelKey;
	private final Method locator;
	private final Method setArmPose;
	private final Method setBonePose;

	private CompatFutura3D() throws ReflectiveOperationException {
		Class<?> api = Class.forName("com.akashic.futura.api.FuturaModels");
		modelKey = api.getMethod("modelKey", EntityPlayer.class);
		locator = api.getMethod("locator", EntityPlayer.class, String.class);
		setArmPose = api.getMethod("setArmPose", EntityPlayer.class, float[].class, float[].class);
		setBonePose = api.getMethod("setBonePose", EntityPlayer.class, String[].class, float[].class, float.class);
	}

	public static void register() {
		try {
			MinecraftForge.EVENT_BUS.register(new CompatFutura3D());
			isLoaded = true;
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.error("This version of 3D Futura Engine can't be told how players hold a shield: " + e);
		}
	}

	/**
	 * It draws the item in the off hand the same way as the other one, without a mirror image.
	 *
	 * @return If the stack is drawn into the left hand now, and nothing has mirrored that
	 */
	public static boolean isInUnmirroredLeftHand(EntityPlayer player, ItemStack stack) {
		//The renderer of this mod swaps the hands while it draws the off hand
		return isLoaded && !Offhand.isSwapped(player) && stack == Offhand.get(player);
	}

	@SubscribeEvent
	public void onRenderPlayer(RenderPlayerEvent.Pre event) {
		EntityPlayer player = event.entityPlayer;
		if (event.isCanceled() || !isUpright(player)) {
			return;
		}
		try {
			boolean isRaised = player.isUsingItem() && ItemShield.isShield(player.getItemInUse());
			boolean holdsMain = holdsStill(player, false);
			boolean holdsOffhand = holdsStill(player, true);
			if (isRaised || (holdsMain || holdsOffhand) && hasSkinOfPlayer(player)) {
				boolean raisesOffhand = isRaised && Offhand.isUsing(player);
				pose(player, event.renderer.modelBipedMain, event.partialRenderTick, holdsMain || isRaised && !raisesOffhand, holdsOffhand || raisesOffhand);
			}
		} catch (ReflectiveOperationException e) {
			Logger.error("Could not tell 3D Futura Engine how " + player.getCommandSenderName() + " holds a shield: " + e);
			MinecraftForge.EVENT_BUS.unregister(this);
		}
	}

	private static boolean isUpright(EntityPlayer player) {
		String pose = PlayerPoseAPI.getPose(player);
		return player.isEntityAlive() && !player.isPlayerSleeping() && !PlayerPoseAPI.SWIMMING.equals(pose) && !PlayerPoseAPI.CRAWLING.equals(pose)
				&& !EtFuturumPlayer.get(player).isSpinAttacking() && !(player instanceof IElytraPlayer elytra && elytra.etfu$isElytraFlying());
	}

	/**
	 * @return If there is a shield in that hand, and the arm isn't busy with a swing
	 */
	private static boolean holdsStill(EntityPlayer player, boolean offhand) {
		return ItemShield.isShield(offhand ? Offhand.get(player) : player.getHeldItem()) && !(player.isSwingInProgress && Offhand.getState(player).isSwinging() == offhand);
	}

	private boolean hasSkinOfPlayer(EntityPlayer player) throws ReflectiveOperationException {
		Object key = modelKey.invoke(null, player);
		return STEVE.equals(key) || ALEX.equals(key);
	}

	/**
	 * Gives it the arms that the model of the game would have.
	 */
	private void pose(EntityPlayer player, ModelBiped model, float partialTicks, boolean main, boolean offhand) throws ReflectiveOperationException {
		float bodyYaw = interpolate(player.prevRenderYawOffset, player.renderYawOffset, partialTicks);
		float headYaw = interpolate(player.prevRotationYawHead, player.rotationYawHead, partialTicks);
		float headPitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
		float limbSwingAmount = Math.min(player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * partialTicks, 1);

		//RenderPlayer sets all of these again after the event
		model.heldItemRight = model.heldItemLeft = 1;
		model.aimedBow = false;
		model.isSneak = player.isSneaking();
		model.isRiding = player.isRiding();
		model.onGround = 0;
		model.setRotationAngles(player.limbSwing - player.limbSwingAmount * (1 - partialTicks), limbSwingAmount, player.ticksExisted + partialTicks, MathHelper.wrapAngleTo180_float(headYaw - bodyYaw), headPitch, PIXEL, player);
		model.heldItemRight = model.heldItemLeft = 0;

		//Screens turn the player, and only the last pose in the world is known
		boolean isInScreen = RenderManager.instance.playerViewY == 180 && Minecraft.getMinecraft().currentScreen != null;
		float[] shoulders = isInScreen ? null : (float[]) locator.invoke(null, player, SHOULDERS);
		//It draws the main hand of everyone on the right
		boolean isMirrored = ClientSkinOptions.isLeftHanded(player);
		float[] right = main ? getAngles(isMirrored ? model.bipedLeftArm : model.bipedRightArm, isMirrored, shoulders, bodyYaw) : null;
		float[] left = offhand ? getAngles(isMirrored ? model.bipedRightArm : model.bipedLeftArm, isMirrored, shoulders, bodyYaw) : null;
		setArmPose.invoke(null, player, right, left);
		String[] forearms = main && offhand ? new String[]{RIGHT_FOREARM, LEFT_FOREARM} : new String[]{main ? RIGHT_FOREARM : LEFT_FOREARM};
		setBonePose.invoke(null, player, forearms, new float[forearms.length * 3], 1F);
	}

	private static float[] getAngles(ModelRenderer arm, boolean isMirrored, float[] shoulders, float bodyYaw) {
		int side = isMirrored ? -1 : 1;
		float[] angles = {arm.rotateAngleX, arm.rotateAngleY * side, arm.rotateAngleZ * side};
		return shoulders == null ? angles : relativeTo(shoulders, bodyYaw, angles);
	}

	private static float interpolate(float previous, float current, float partialTicks) {
		return previous + MathHelper.wrapAngleTo180_float(current - previous) * partialTicks;
	}

	/**
	 * The arms of ModelBiped are not attached to its body, but these are, and they would follow when it leans.
	 *
	 * @param shoulders The matrix of the bone that the arm is attached to, by columns
	 * @param angles Those of the arm of ModelBiped, which is turned around the z axis first, then y and x
	 * @return The angles that make it point the same way from there
	 */
	private static float[] relativeTo(float[] shoulders, float bodyYaw, float[] angles) {
		//ModelBiped is drawn upside down, half a turn around the z axis away from the other model
		float[][] arm = multiply(multiply(rotationZ(angles[2]), rotationY(-angles[1])), rotationX(-angles[0]));
		float[][] world = multiply(rotationY((float) Math.toRadians(180 - bodyYaw)), arm);
		float[][] local = new float[3][3];
		for (int column = 0; column < 3; column++) {
			int start = column * 4;
			float length = MathHelper.sqrt_float(shoulders[start] * shoulders[start] + shoulders[start + 1] * shoulders[start + 1] + shoulders[start + 2] * shoulders[start + 2]);
			if (length < 1.0E-4F) {
				return angles;
			}
			//The inverse of a rotation is its transpose
			for (int i = 0; i < 3; i++) {
				local[column][i] = (shoulders[start] * world[0][i] + shoulders[start + 1] * world[1][i] + shoulders[start + 2] * world[2][i]) / length;
			}
		}
		float x = (float) Math.atan2(local[2][1], local[2][2]);
		float y = (float) Math.asin(MathHelper.clamp_float(-local[2][0], -1, 1));
		float z = (float) Math.atan2(local[1][0], local[0][0]);
		return new float[]{-x, -y, z};
	}

	private static float[][] rotationX(float angle) {
		float sin = (float) Math.sin(angle);
		float cos = (float) Math.cos(angle);
		return new float[][]{{1, 0, 0}, {0, cos, -sin}, {0, sin, cos}};
	}

	private static float[][] rotationY(float angle) {
		float sin = (float) Math.sin(angle);
		float cos = (float) Math.cos(angle);
		return new float[][]{{cos, 0, sin}, {0, 1, 0}, {-sin, 0, cos}};
	}

	private static float[][] rotationZ(float angle) {
		float sin = (float) Math.sin(angle);
		float cos = (float) Math.cos(angle);
		return new float[][]{{cos, -sin, 0}, {sin, cos, 0}, {0, 0, 1}};
	}

	private static float[][] multiply(float[][] a, float[][] b) {
		float[][] product = new float[3][3];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				product[i][j] = a[i][0] * b[0][j] + a[i][1] * b[1][j] + a[i][2] * b[2][j];
			}
		}
		return product;
	}
}
