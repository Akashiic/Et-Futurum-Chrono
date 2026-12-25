package ganymedes01.etfuturum.pose;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

/**
 * Players step onto what is 0.6 blocks high, and only stop at edges when they sneak if it goes down further than that.
 */
public final class PlayerMovement {

	private static final float OLD_STEP_HEIGHT = 0.5F;
	private static final float STEP_HEIGHT = 0.6F;

	private PlayerMovement() {
	}

	/**
	 * Other mods change the step height too, then theirs stays.
	 */
	public static void updateStepHeight(EntityPlayer player) {
		if (player.stepHeight == OLD_STEP_HEIGHT) {
			player.stepHeight = STEP_HEIGHT;
		}
	}

	/**
	 * @return How far players step down without falling. That of the server is not used for steps and always 0.
	 */
	public static float getStepHeight(EntityPlayer player) {
		return Math.max(player.stepHeight, STEP_HEIGHT);
	}

	/**
	 * @return If a player that has just left the ground could still step back down to it
	 */
	public static boolean isAboveGround(EntityPlayer player, double motionY) {
		float stepHeight = getStepHeight(player);
		if (motionY > 0 || player.capabilities.isFlying || player.fallDistance >= stepHeight) {
			return false;
		}
		AxisAlignedBB below = player.boundingBox.getOffsetBoundingBox(0, player.fallDistance - stepHeight, 0);
		return !player.worldObj.getCollidingBoundingBoxes(player, below).isEmpty();
	}
}
