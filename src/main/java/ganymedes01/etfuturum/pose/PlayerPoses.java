package ganymedes01.etfuturum.pose;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.ducks.IPosedPlayer;
import ganymedes01.etfuturum.elytra.IElytraPlayer;
import ganymedes01.etfuturum.network.PlayerPoseMessage;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Players lie down to swim, crawl where there is no room to stand, and are lower when they sneak. The server and the client of the player
 * find out the pose on their own, other clients are told.
 */
public final class PlayerPoses {

	public static final PlayerPoses INSTANCE = new PlayerPoses();

	/** What touches the player from outside does not count. */
	private static final double TOLERANCE = 0.001D;
	/** The client can still be in a low place when the server already knows that it has stopped swimming. */
	private static final int TICKS_UNTIL_TALLER = 5;

	private PlayerPoses() {
	}

	public static PoseState getState(EntityPlayer player) {
		return ((IPosedPlayer) player).etfuturum$getPoseState();
	}

	public static boolean isLying(EntityPlayer player) {
		return getState(player).pose == PlayerPose.LYING;
	}

	/**
	 * Lying outside of water
	 */
	public static boolean isCrawling(EntityPlayer player) {
		return isLying(player) && !player.isInWater();
	}

	public static void onTick(EntityPlayer player) {
		PoseState state = getState(player);
		//Not other players on a client
		if (player.isClientWorld()) {
			state.swimming = ConfigFunctions.enableSwimming && shouldSwim(player, state.swimming);
			update(player, state);
		}
		if (player.worldObj.isRemote) {
			state.animate(getEyeDrop(player));
		}
	}

	private static boolean shouldSwim(EntityPlayer player, boolean swimming) {
		return player.isSprinting() && player.isInWater() && !player.isRiding() && !player.capabilities.isFlying && !SpectatorMode.isSpectator(player)
				&& (swimming || isUnderWater(player));
	}

	/**
	 * @return If the eyes are in water, also in that of another block
	 */
	public static boolean isUnderWater(EntityPlayer player) {
		if (player.isInsideOfMaterial(Material.water)) {
			return true;
		}
		return player.isInWater() && CompatWater.isWaterlogged(player.worldObj, MathHelper.floor_double(player.posX),
				MathHelper.floor_double(player.posY + player.getEyeHeight()), MathHelper.floor_double(player.posZ));
	}

	private static void update(EntityPlayer player, PoseState state) {
		if (!hasHeightOf(player, state.pose)) {
			//It sleeps, is dead, or another mod has changed the size
			state.pose = PlayerPose.STANDING;
			state.swimming = false;
			return;
		}
		PlayerPose pose = choose(player, state);
		if (pose == state.pose) {
			state.ticksUntilTaller = TICKS_UNTIL_TALLER;
			return;
		}
		if (!player.worldObj.isRemote && pose.height > state.pose.height && state.ticksUntilTaller-- > 0) {
			return;
		}
		state.ticksUntilTaller = TICKS_UNTIL_TALLER;
		setPose(player, pose);
		if (!player.worldObj.isRemote) {
			((WorldServer) player.worldObj).getEntityTracker().func_151247_a(player, EtFuturum.networkWrapper.getPacketFrom(new PlayerPoseMessage(player.getEntityId(), pose)));
		}
	}

	public static void setPose(EntityPlayer player, PlayerPose pose) {
		PoseState state = getState(player);
		if (state.pose != pose && hasHeightOf(player, state.pose)) {
			state.pose = pose;
			((IPosedPlayer) player).etfuturum$resize(pose);
		}
	}

	private static boolean hasHeightOf(EntityPlayer player, PlayerPose pose) {
		return Math.abs(player.height - pose.height) < 0.01F;
	}

	private static PlayerPose choose(EntityPlayer player, PoseState state) {
		if (player.isRiding() || player.noClip || player.isPlayerSleeping() || !player.isEntityAlive() || SpectatorMode.isSpectator(player)) {
			return PlayerPose.STANDING;
		}
		PlayerPose wanted = PlayerPose.STANDING;
		if (state.swimming) {
			wanted = PlayerPose.LYING;
		} else if (ConfigFunctions.enableLowerSneaking && player.isSneaking() && !player.capabilities.isFlying) {
			wanted = PlayerPose.CROUCHING;
		}
		if (fits(player, wanted)) {
			return wanted;
		}
		if (ConfigFunctions.enableLowerSneaking && fits(player, PlayerPose.CROUCHING)) {
			return PlayerPose.CROUCHING;
		}
		if ((ConfigFunctions.enableCrawling || state.pose == PlayerPose.LYING) && fits(player, PlayerPose.LYING)) {
			return PlayerPose.LYING;
		}
		return state.pose;
	}

	private static boolean fits(EntityPlayer player, PlayerPose pose) {
		AxisAlignedBB box = player.boundingBox;
		AxisAlignedBB room = AxisAlignedBB.getBoundingBox(box.minX + TOLERANCE, box.minY + TOLERANCE, box.minZ + TOLERANCE,
				box.maxX - TOLERANCE, box.minY + pose.height - TOLERANCE, box.maxZ - TOLERANCE);
		return player.worldObj.getCollidingBoundingBoxes(player, room).isEmpty();
	}

	/**
	 * @return If the player has to sneak, although it doesn't want to
	 */
	public static boolean isForcedToSneak(EntityPlayer player) {
		return getState(player).pose == PlayerPose.CROUCHING && !player.capabilities.isFlying && !fits(player, PlayerPose.STANDING);
	}

	/**
	 * @return How much lower the eyes are than those of a player that stands
	 */
	public static float getEyeDrop(EntityPlayer player) {
		PlayerPose pose = getState(player).pose;
		if (pose == PlayerPose.STANDING) {
			return 0;
		}
		//Only the client of the player has its position at the eyes, and lowers it to sneak
		float eyes = player.yOffset > 0 ? player.yOffset - player.ySize : PlayerPose.STANDING.eyeHeight;
		return Math.max(0, eyes - pose.eyeHeight);
	}

	public static float lowerEyes(EntityPlayer player, float eyeHeight) {
		return player instanceof IElytraPlayer glider && glider.etfu$isElytraFlying() ? eyeHeight : eyeHeight - getEyeDrop(player);
	}

	/**
	 * Swimmers go to where they look.
	 */
	public static void steer(EntityPlayer player, boolean jumping) {
		if (!getState(player).swimming) {
			return;
		}
		double lookY = player.getLookVec().yCoord;
		if (lookY <= 0 || jumping || isWaterAt(player, 0.9D)) {
			player.motionY += (lookY - player.motionY) * (lookY < -0.2D ? 0.085D : 0.06D);
		}
	}

	private static boolean isWaterAt(EntityPlayer player, double height) {
		return CompatWater.isWater(player.worldObj, MathHelper.floor_double(player.posX), MathHelper.floor_double(player.boundingBox.minY + height), MathHelper.floor_double(player.posZ));
	}

	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.target instanceof EntityPlayer target && getState(target).pose != PlayerPose.STANDING
				&& event.entityPlayer instanceof EntityPlayerMP watcher && !(watcher instanceof FakePlayer) && watcher.playerNetServerHandler != null) {
			EtFuturum.networkWrapper.sendTo(new PlayerPoseMessage(target.getEntityId(), getState(target).pose), watcher);
		}
	}
}
