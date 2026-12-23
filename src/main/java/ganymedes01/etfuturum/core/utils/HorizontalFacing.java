package ganymedes01.etfuturum.core.utils;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The horizontal directions as numbers from 0 to 3, clockwise from north. The models of
 * {@link ganymedes01.etfuturum.client.model.quad.QuadModel#inAllDirections()} have the same order.
 */
public final class HorizontalFacing {

	private static final ForgeDirection[] DIRECTIONS = {ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST};

	private HorizontalFacing() {
	}

	public static ForgeDirection getDirection(int facing) {
		return DIRECTIONS[facing & 3];
	}

	/**
	 * @return The direction from the block to the entity that places it
	 */
	public static int getFacingTowards(Entity placer) {
		return MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
	}

	/**
	 * @return The direction as a number, or -1 if it isn't horizontal
	 */
	public static int getFacing(ForgeDirection direction) {
		return switch (direction) {
			case NORTH -> 0;
			case EAST -> 1;
			case SOUTH -> 2;
			case WEST -> 3;
			default -> -1;
		};
	}

	/**
	 * For blocks with slots next to each other on the front.
	 *
	 * @return The slot that was clicked, from left to right, or -1 if it wasn't the front
	 */
	public static int getColumn(int facing, int side, float hitX, float hitZ, int columns) {
		if (getFacing(ForgeDirection.getOrientation(side)) != (facing & 3)) {
			return -1;
		}
		float position = switch (facing & 3) {
			case 0 -> 1 - hitX;
			case 1 -> 1 - hitZ;
			case 2 -> hitX;
			default -> hitZ;
		};
		return MathHelper.clamp_int((int) (position * columns), 0, columns - 1);
	}

	/**
	 * @return A copy of each box for each direction, the first index is the direction
	 */
	public static float[][][] turnBoxes(float[]... boxes) {
		float[][][] result = new float[4][boxes.length][];
		for (int i = 0; i < boxes.length; i++) {
			float[] box = boxes[i];
			result[0][i] = box;
			for (int facing = 1; facing < 4; facing++) {
				box = new float[]{16 - box[5], box[1], box[0], 16 - box[2], box[4], box[3]};
				result[facing][i] = box;
			}
		}
		return result;
	}

	/**
	 * Sets the bounds of a block to a box that is given in pixels for the direction north.
	 */
	public static void setBlockBounds(Block block, int facing, float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
		float startX = minX / 16;
		float startZ = minZ / 16;
		float endX = maxX / 16;
		float endZ = maxZ / 16;
		switch (facing & 3) {
			case 0 -> block.setBlockBounds(startX, minY / 16, startZ, endX, maxY / 16, endZ);
			case 1 -> block.setBlockBounds(1 - endZ, minY / 16, startX, 1 - startZ, maxY / 16, endX);
			case 2 -> block.setBlockBounds(1 - endX, minY / 16, 1 - endZ, 1 - startX, maxY / 16, 1 - startZ);
			case 3 -> block.setBlockBounds(startZ, minY / 16, 1 - endX, endZ, maxY / 16, 1 - startX);
		}
	}
}
