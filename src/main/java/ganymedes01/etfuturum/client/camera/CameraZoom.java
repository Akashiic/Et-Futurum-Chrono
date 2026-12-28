package ganymedes01.etfuturum.client.camera;

import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.pose.PlayerPoses;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBreakable;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockSoulSand;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * How far the third person camera can go. Blocks that can be looked through and plants don't stop it.
 */
public final class CameraZoom {

	/** Behind the back of a happy ghast, which would fill the screen otherwise */
	private static final float HAPPY_GHAST_DISTANCE = 8;
	private static final double NEAR_PLANE = 0.05D;
	private static final double MIN_JITTER = 0.1D;
	private static final double SNOW_LAYER = 0.125D;
	private static final int SNOW_LAYERS_MASK = 7;
	private static final float DEFAULT_EYES = 1.62F;

	private CameraZoom() {
	}

	/**
	 * @param distance Without blocks
	 */
	public static float getDistance(EntityLivingBase viewer, float distance, float partialTicks) {
		if (viewer.ridingEntity instanceof EntityHappyGhast) {
			distance = Math.max(distance, HAPPY_GHAST_DISTANCE);
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (viewer == mc.thePlayer && SpectatorMode.isSpectator(mc.thePlayer)) {
			return distance;
		}
		double x = viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks;
		double y = viewer.prevPosY + (viewer.posY - viewer.prevPosY) * partialTicks - viewer.yOffset + DEFAULT_EYES;
		double z = viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks;
		if (viewer instanceof EntityPlayer && ConfigFunctions.arePlayerPosesEnabled()) {
			y -= PlayerPoses.getState((EntityPlayer) viewer).getCameraDrop(partialTicks);
		}
		// The way the camera moves, which is where the player looks when it is in front
		Vec3 look = viewer.getLook(partialTicks);
		int side = mc.gameSettings.thirdPersonView == 2 ? 1 : -1;
		double jitter = getJitter(mc);
		for (int corner = 0; corner < 8; corner++) {
			double startX = x + ((corner & 1) * 2 - 1) * jitter;
			double startY = y + ((corner >> 1 & 1) * 2 - 1) * jitter;
			double startZ = z + ((corner >> 2 & 1) * 2 - 1) * jitter;
			distance = trace(viewer, startX, startY, startZ, look.xCoord * side, look.yCoord * side, look.zCoord * side, distance);
		}
		return distance;
	}

	private static double getJitter(Minecraft mc) {
		double up = Math.tan(Math.toRadians(mc.gameSettings.fovSetting) / 2);
		double side = up * mc.displayWidth / Math.max(1, mc.displayHeight);
		return Math.max(MIN_JITTER, NEAR_PLANE * Math.sqrt(1 + up * up + side * side));
	}

	private static float trace(EntityLivingBase viewer, double x, double y, double z, double dirX, double dirY, double dirZ, float distance) {
		Vec3 start = Vec3.createVectorHelper(x, y, z);
		Vec3 end = Vec3.createVectorHelper(x + dirX * distance, y + dirY * distance, z + dirZ * distance);
		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(y);
		int blockZ = MathHelper.floor_double(z);
		int stepX = dirX < 0 ? -1 : 1;
		int stepY = dirY < 0 ? -1 : 1;
		int stepZ = dirZ < 0 ? -1 : 1;
		double nextX = getFirstBorder(x, blockX, dirX);
		double nextY = getFirstBorder(y, blockY, dirY);
		double nextZ = getFirstBorder(z, blockZ, dirZ);
		double entered = 0;
		while (entered <= distance) {
			double hit = getHit(viewer, blockX, blockY, blockZ, start, end);
			if (hit < distance) {
				return (float) hit;
			}
			if (nextX <= nextY && nextX <= nextZ) {
				entered = nextX;
				nextX += Math.abs(1 / dirX);
				blockX += stepX;
			} else if (nextY <= nextZ) {
				entered = nextY;
				nextY += Math.abs(1 / dirY);
				blockY += stepY;
			} else {
				entered = nextZ;
				nextZ += Math.abs(1 / dirZ);
				blockZ += stepZ;
			}
		}
		return distance;
	}

	private static double getFirstBorder(double position, int block, double direction) {
		if (direction == 0) {
			return Double.MAX_VALUE;
		}
		return direction > 0 ? (block + 1 - position) / direction : (block - position) / direction;
	}

	/**
	 * @return The distance to the nearest box of the block, or a very high one
	 */
	private static double getHit(EntityLivingBase viewer, int x, int y, int z, Vec3 start, Vec3 end) {
		double nearest = Double.MAX_VALUE;
		for (AxisAlignedBB box : getBoxes(viewer, x, y, z)) {
			if (box.isVecInside(start)) {
				return 0;
			}
			MovingObjectPosition hit = box.calculateIntercept(start, end);
			if (hit != null) {
				nearest = Math.min(nearest, hit.hitVec.distanceTo(start));
			}
		}
		return nearest;
	}

	private static List<AxisAlignedBB> getBoxes(EntityLivingBase viewer, int x, int y, int z) {
		World world = viewer.worldObj;
		List<AxisAlignedBB> boxes = new ArrayList<>();
		Block block = world.getBlock(x, y, z);
		if (block.getMaterial() == Material.air || canLookThrough(block)) {
			return boxes;
		}
		if (block instanceof BlockSoulSand) {
			boxes.add(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
		} else if (block instanceof BlockSnow) {
			int layers = (world.getBlockMetadata(x, y, z) & SNOW_LAYERS_MASK) + 1;
			boxes.add(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + layers * SNOW_LAYER, z + 1));
		} else {
			block.addCollisionBoxesToList(world, x, y, z, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1), boxes, viewer);
			if (block instanceof BlockFence) {
				// Entities can't jump over it, but it isn't higher than it looks
				boxes.replaceAll(box -> AxisAlignedBB.getBoundingBox(box.minX, box.minY, box.minZ, box.maxX, Math.min(box.maxY, y + 1), box.maxZ));
			}
		}
		return boxes;
	}

	private static boolean canLookThrough(Block block) {
		return block instanceof BlockPane || block instanceof BlockCopperGrate || block instanceof BlockPowderSnow
				|| block instanceof BlockBreakable && block.getMaterial() == Material.glass;
	}
}
