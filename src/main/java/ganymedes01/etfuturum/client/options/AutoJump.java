package ganymedes01.etfuturum.client.options;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds out if the player walks towards a block that is high enough to need a jump and low enough for one.
 */
public final class AutoJump {

	private static final float MIN_MOVEMENT = 0.001F;
	/** How much the player can look away from where the movement goes */
	private static final float MIN_FACING = -0.15F;
	private static final float LOOK_AHEAD_STEPS = 7;
	private static final float JUMP_HEIGHT = 1.2F;
	private static final float HEIGHT_FOR_EACH_LEVEL = 0.75F;
	/** Of the lines that look for obstacles, just above what can be walked up */
	private static final double LINE_HEIGHT = 0.51D;
	private static final float STEP_HEIGHT = 0.5F;
	/** Boxes can be higher than their block */
	private static final double MAX_BOX_HEIGHT = 1.5D;

	private AutoJump() {
	}

	/**
	 * @param movedX How much the player has moved in this tick
	 */
	public static boolean isNeeded(EntityPlayerSP player, double movedX, double movedZ) {
		if (!ModernOption.AUTO_JUMP.isOn() || !player.onGround || player.isSneaking() || player.ridingEntity != null
				|| player.movementInput.moveForward == 0 && player.movementInput.moveStrafe == 0) {
			return false;
		}
		World world = player.worldObj;
		int x = MathHelper.floor_double(player.posX);
		int z = MathHelper.floor_double(player.posZ);
		double feet = player.boundingBox.minY;
		if (ModBlocks.HONEY_BLOCK.isEnabled() && world.getBlock(x, MathHelper.floor_double(feet - LINE_HEIGHT), z) == ModBlocks.HONEY_BLOCK.get()) {
			return false;
		}
		float speed = player.getAIMoveSpeed();
		float yaw = player.rotationYaw * (float) Math.PI / 180F;
		float sin = MathHelper.sin(yaw);
		float cos = MathHelper.cos(yaw);
		double directionX = movedX;
		double directionZ = movedZ;
		if (movedX * movedX + movedZ * movedZ <= MIN_MOVEMENT) {
			//Something is in the way already
			float strafe = speed * player.movementInput.moveStrafe;
			float forward = speed * player.movementInput.moveForward;
			directionX = strafe * cos - forward * sin;
			directionZ = forward * cos + strafe * sin;
			if (directionX * directionX + directionZ * directionZ <= MIN_MOVEMENT) {
				return false;
			}
		}
		double length = Math.sqrt(directionX * directionX + directionZ * directionZ);
		directionX /= length;
		directionZ /= length;
		float lookLength = MathHelper.cos(player.rotationPitch * (float) Math.PI / 180F);
		if (-sin * lookLength * directionX + cos * lookLength * directionZ < MIN_FACING) {
			return false;
		}
		int ceiling = MathHelper.floor_double(player.boundingBox.maxY);
		if (!isFree(player, x, ceiling, z) || !isFree(player, x, ceiling + 1, z)) {
			return false;
		}
		float jumpHeight = JUMP_HEIGHT;
		if (player.isPotionActive(Potion.jump)) {
			jumpHeight += (player.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * HEIGHT_FOR_EACH_LEVEL;
		}
		double distance = Math.max(speed * LOOK_AHEAD_STEPS, length);
		double endX = player.posX + movedX + directionX * distance;
		double endZ = player.posZ + movedZ + directionZ * distance;
		double height = player.boundingBox.maxY - feet;
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(Math.min(player.posX, endX), feet, Math.min(player.posZ, endZ), Math.max(player.posX, endX), feet + height, Math.max(player.posZ, endZ))
				.expand(player.width, 0, player.width);
		//One line for each side of the player
		double sideX = -directionZ * player.width * 0.5F;
		double sideZ = directionX * player.width * 0.5F;
		for (Object object : new ArrayList<Object>(world.getCollidingBoundingBoxes(player, area))) {
			AxisAlignedBB box = (AxisAlignedBB) object;
			double line = feet + LINE_HEIGHT;
			if (line > box.minY && line < box.maxY && (intersects(box, player.posX - sideX, player.posZ - sideZ, endX - sideX, endZ - sideZ)
					|| intersects(box, player.posX + sideX, player.posZ + sideZ, endX + sideX, endZ + sideZ))) {
				return canJumpOn(player, box, x, ceiling + 1, z, feet, jumpHeight);
			}
		}
		return false;
	}

	/**
	 * Only looks at the rectangle around the line, like newer versions.
	 */
	private static boolean intersects(AxisAlignedBB box, double startX, double startZ, double endX, double endZ) {
		return box.minX < Math.max(startX, endX) && box.maxX > Math.min(startX, endX) && box.minZ < Math.max(startZ, endZ) && box.maxZ > Math.min(startZ, endZ);
	}

	private static boolean canJumpOn(EntityPlayerSP player, AxisAlignedBB obstacle, int x, int ceiling, int z, double feet, float jumpHeight) {
		double top = obstacle.maxY;
		int obstacleX = MathHelper.floor_double((obstacle.minX + obstacle.maxX) / 2);
		int obstacleY = MathHelper.floor_double((obstacle.minY + obstacle.maxY) / 2);
		int obstacleZ = MathHelper.floor_double((obstacle.minZ + obstacle.maxZ) / 2);
		for (int steps = 1; steps < jumpHeight; steps++) {
			for (AxisAlignedBB box : getBoxes(player, obstacleX, obstacleY + steps, obstacleZ)) {
				top = Math.max(top, box.maxY);
			}
			if (top - feet > jumpHeight || steps > 1 && !isFree(player, x, ++ceiling, z)) {
				return false;
			}
		}
		return top - feet > STEP_HEIGHT && top - feet <= jumpHeight;
	}

	private static boolean isFree(EntityPlayerSP player, int x, int y, int z) {
		return getBoxes(player, x, y, z).isEmpty();
	}

	private static List<AxisAlignedBB> getBoxes(EntityPlayerSP player, int x, int y, int z) {
		List<AxisAlignedBB> boxes = new ArrayList<>();
		Block block = player.worldObj.getBlock(x, y, z);
		block.addCollisionBoxesToList(player.worldObj, x, y, z, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + MAX_BOX_HEIGHT, z + 1), boxes, player);
		return boxes;
	}
}
