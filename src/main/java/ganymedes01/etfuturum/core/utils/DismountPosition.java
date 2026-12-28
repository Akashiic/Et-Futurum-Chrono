package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityNewBoatSeat;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Where someone lands who gets off something.
 */
public final class DismountPosition {

	private static final double NO_FLOOR = Double.NEGATIVE_INFINITY;
	private static final float SQRT_2 = 1.4142135F;
	private static final float[] STRIDER_TURNS = {0, -22.5F, 22.5F, -45, 45};
	private static final int[] MINECART_HEIGHTS = {0, 1, -1};
	private static final double HORSE_JUMP_LIMIT = 0.75D;

	private DismountPosition() {
	}

	/**
	 * @return The given position on the client and if the vehicle isn't one of the game
	 */
	public static Vec3 findForMob(Entity rider, Entity vehicle, double x, double y, double z) {
		Vec3 position = rider instanceof EntityLivingBase living && !rider.worldObj.isRemote ? find(living, vehicle) : null;
		return position == null ? Vec3.createVectorHelper(x, y, z) : position;
	}

	/**
	 * @return null if the vehicle isn't one of the game
	 */
	public static Vec3 find(EntityLivingBase rider, Entity vehicle) {
		if (vehicle instanceof EntityNewBoatSeat seat) {
			vehicle = seat.getBoat();
		}
		if (vehicle == null || !isKnown(vehicle)) {
			return null;
		}
		if (vehicle.isDead) {
			Vec3 seat = Vec3.createVectorHelper(rider.posX, Math.max(rider.boundingBox.minY, vehicle.boundingBox.minY), rider.posZ);
			if (fits(rider, seat)) {
				return seat;
			}
		}
		Vec3 position = null;
		if (vehicle instanceof EntityNewBoat || vehicle instanceof EntityBoat) {
			position = besideBoat(rider, vehicle);
		} else if (vehicle instanceof EntityMinecart) {
			position = besideMinecart(rider, vehicle);
		} else if (vehicle instanceof EntityHorse) {
			position = besideHorse(rider, vehicle, 90);
			if (position == null) {
				position = besideHorse(rider, vehicle, -90);
			}
			return position == null ? Vec3.createVectorHelper(vehicle.posX, vehicle.boundingBox.minY, vehicle.posZ) : position;
		} else if (vehicle instanceof EntityStrider) {
			position = besideStrider(rider, vehicle);
		} else if (vehicle instanceof EntityAnimal && !(vehicle instanceof EntityHappyGhast)) {
			position = besideAnimal(rider, vehicle);
		}
		return position == null ? Vec3.createVectorHelper(vehicle.posX, vehicle.boundingBox.maxY, vehicle.posZ) : position;
	}

	private static boolean isKnown(Entity vehicle) {
		return vehicle instanceof EntityNewBoat || vehicle.getClass() == EntityBoat.class
				|| vehicle instanceof EntityMinecart && vehicle.getClass().getName().startsWith("net.minecraft.") || ModernMobs.isKnown(vehicle);
	}

	private static Vec3 besideBoat(EntityLivingBase rider, Entity boat) {
		Vec3 side = getOffset(boat.width * SQRT_2, rider.width, rider.rotationYaw);
		double x = boat.posX + side.xCoord;
		double z = boat.posZ + side.zCoord;
		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(boat.boundingBox.maxY);
		int blockZ = MathHelper.floor_double(z);
		if (boat.worldObj.getBlock(blockX, blockY - 1, blockZ).getMaterial() == Material.water) {
			return null;
		}
		for (int y = blockY; y >= blockY - 1; y--) {
			double floor = getFloor(rider, blockX, y, blockZ, false);
			if (isValid(floor)) {
				Vec3 position = Vec3.createVectorHelper(x, y + floor, z);
				if (fits(rider, position)) {
					return position;
				}
			}
		}
		return null;
	}

	private static Vec3 besideMinecart(EntityLivingBase rider, Entity minecart) {
		int x = MathHelper.floor_double(minecart.posX);
		int y = MathHelper.floor_double(minecart.boundingBox.minY);
		int z = MathHelper.floor_double(minecart.posZ);
		//The yaw of a minecart is that of its right side
		int[][] offsets = getOffsets(getDirection(minecart.rotationYaw) + 1);
		for (int up : MINECART_HEIGHTS) {
			for (int[] offset : offsets) {
				Vec3 position = getCenter(rider, x + offset[0], y + up, z + offset[1], true);
				if (position != null) {
					return position;
				}
			}
		}
		return null;
	}

	private static Vec3 besideAnimal(EntityLivingBase rider, Entity animal) {
		int x = MathHelper.floor_double(animal.posX);
		int y = MathHelper.floor_double(animal.boundingBox.minY);
		int z = MathHelper.floor_double(animal.posZ);
		for (int[] offset : getOffsets(getDirection(animal.rotationYaw))) {
			Vec3 position = getCenter(rider, x + offset[0], y, z + offset[1], false);
			if (position != null) {
				return position;
			}
		}
		return null;
	}

	private static Vec3 besideHorse(EntityLivingBase rider, Entity horse, float turn) {
		Vec3 side = getOffset(horse.width, rider.width, horse.rotationYaw + turn);
		double x = horse.posX + side.xCoord;
		double z = horse.posZ + side.zCoord;
		int blockX = MathHelper.floor_double(x);
		int blockZ = MathHelper.floor_double(z);
		double limit = horse.boundingBox.maxY + HORSE_JUMP_LIMIT;
		for (int y = MathHelper.floor_double(horse.boundingBox.minY); y < limit; y++) {
			double floor = getFloor(rider, blockX, y, blockZ, false);
			if (y + floor > limit) {
				break;
			}
			if (isValid(floor)) {
				Vec3 position = Vec3.createVectorHelper(x, y + floor, z);
				if (fits(rider, position)) {
					return position;
				}
			}
		}
		return null;
	}

	private static Vec3 besideStrider(EntityLivingBase rider, Entity strider) {
		double top = strider.boundingBox.maxY;
		double bottom = strider.boundingBox.minY - 0.5D;
		for (float turn : STRIDER_TURNS) {
			Vec3 side = getOffset(strider.width, rider.width, rider.rotationYaw + turn);
			int x = MathHelper.floor_double(strider.posX + side.xCoord);
			int z = MathHelper.floor_double(strider.posZ + side.zCoord);
			int y = MathHelper.floor_double(top);
			for (double height = top; height > bottom; height--) {
				if (strider.worldObj.getBlock(x, y, z).getMaterial() != Material.lava) {
					Vec3 position = getCenter(rider, x, y, z, false);
					if (position != null) {
						return position;
					}
				}
				y--;
			}
		}
		return null;
	}

	private static Vec3 getCenter(EntityLivingBase rider, int x, int y, int z, boolean ignoreClimbable) {
		double floor = getFloor(rider, x, y, z, ignoreClimbable);
		if (!isValid(floor)) {
			return null;
		}
		Vec3 position = Vec3.createVectorHelper(x + 0.5D, y + floor, z + 0.5D);
		return fits(rider, position) ? position : null;
	}

	/**
	 * @return The way out of something in a direction, to where both don't touch
	 */
	private static Vec3 getOffset(double width, double riderWidth, float yaw) {
		double distance = (width + riderWidth + 1.0E-5D) / 2;
		float x = -MathHelper.sin(yaw * (float) Math.PI / 180);
		float z = MathHelper.cos(yaw * (float) Math.PI / 180);
		float scale = Math.max(Math.abs(x), Math.abs(z));
		return Vec3.createVectorHelper(x * distance / scale, 0, z * distance / scale);
	}

	private static int getDirection(float yaw) {
		return MathHelper.floor_double(yaw * 4 / 360 + 0.5D);
	}

	/**
	 * First the sides, then those behind and in front.
	 *
	 * @param direction South, west, north, east
	 */
	private static int[][] getOffsets(int direction) {
		int[] forward = getStep(direction);
		int[] right = getStep(direction + 1);
		return new int[][]{
				{right[0], right[1]},
				{-right[0], -right[1]},
				{right[0] - forward[0], right[1] - forward[1]},
				{-right[0] - forward[0], -right[1] - forward[1]},
				{right[0] + forward[0], right[1] + forward[1]},
				{forward[0] - right[0], forward[1] - right[1]},
				{-forward[0], -forward[1]},
				{forward[0], forward[1]}
		};
	}

	private static int[] getStep(int direction) {
		switch (direction & 3) {
			case 0:
				return new int[]{0, 1};
			case 1:
				return new int[]{-1, 0};
			case 2:
				return new int[]{0, -1};
			default:
				return new int[]{1, 0};
		}
	}

	private static boolean isValid(double floor) {
		return floor != NO_FLOOR && floor < 1;
	}

	/**
	 * @return The height of what one stands on in a block, which can be the top of the block below
	 */
	private static double getFloor(EntityLivingBase rider, int x, int y, int z, boolean ignoreClimbable) {
		double top = getTop(rider, x, y, z, ignoreClimbable);
		if (top != NO_FLOOR) {
			return top;
		}
		double below = getTop(rider, x, y - 1, z, ignoreClimbable);
		return below >= 1 ? below - 1 : NO_FLOOR;
	}

	private static double getTop(EntityLivingBase rider, int x, int y, int z, boolean ignoreClimbable) {
		World world = rider.worldObj;
		Block block = world.getBlock(x, y, z);
		if (ignoreClimbable && (block.isLadder(world, x, y, z, rider)
				|| block instanceof BlockTrapDoor && BlockTrapDoor.func_150118_d(world.getBlockMetadata(x, y, z)))) {
			return NO_FLOOR;
		}
		List<AxisAlignedBB> boxes = new ArrayList<>();
		block.addCollisionBoxesToList(world, x, y, z, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 2, z + 1), boxes, rider);
		double top = NO_FLOOR;
		for (AxisAlignedBB box : boxes) {
			top = Math.max(top, box.maxY - y);
		}
		return top;
	}

	private static boolean fits(EntityLivingBase rider, Vec3 position) {
		double radius = rider.width / 2;
		return rider.worldObj.func_147461_a(AxisAlignedBB.getBoundingBox(position.xCoord - radius, position.yCoord, position.zCoord - radius,
				position.xCoord + radius, position.yCoord + rider.height, position.zCoord + radius)).isEmpty();
	}
}
