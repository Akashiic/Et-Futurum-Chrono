package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatBukkit;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * How endermen take blocks and put them down, and which ones.
 */
public final class EndermanBlocks {

	private static final int TAKE_CHANCE = 20;
	private static final int PLACE_CHANCE = 2000;

	private EndermanBlocks() {
	}

	/**
	 * Adds the blocks of newer versions, of this mod and vanilla.
	 */
	public static void registerCarriable() {
		ModBlocks[] blocks = {
				ModBlocks.NYLIUM, ModBlocks.NETHER_FUNGUS, ModBlocks.NETHER_ROOTS,
				ModBlocks.COARSE_DIRT, ModBlocks.ROOTED_DIRT, ModBlocks.MUD, ModBlocks.MUDDY_MANGROVE_ROOTS, ModBlocks.MOSS_BLOCK, ModBlocks.PALE_MOSS_BLOCK,
				ModBlocks.CORNFLOWER, ModBlocks.LILY_OF_THE_VALLEY, ModBlocks.WITHER_ROSE, ModBlocks.TORCHFLOWER, ModBlocks.OPEN_EYEBLOSSOM, ModBlocks.CLOSED_EYEBLOSSOM,
				ModBlocks.GOLDEN_DANDELION, ModBlocks.CACTUS_FLOWER
		};
		for (ModBlocks block : blocks) {
			if (block.isEnabled()) {
				EntityEnderman.setCarriable(block.get(), true);
			}
		}
	}

	public static boolean isCarrying(EntityEnderman enderman) {
		return enderman.func_146080_bZ() != Blocks.air;
	}

	/**
	 * Has to be called in each tick.
	 */
	public static void update(EntityEnderman enderman) {
		boolean isCarrying = isCarrying(enderman);
		if (enderman.getRNG().nextInt(isCarrying ? PLACE_CHANCE : TAKE_CHANCE) != 0 || !enderman.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			return;
		}
		if (isCarrying) {
			place(enderman);
		} else {
			take(enderman);
		}
	}

	private static void take(EntityEnderman enderman) {
		World world = enderman.worldObj;
		Random rand = enderman.getRNG();
		int x = MathHelper.floor_double(enderman.posX - 2 + rand.nextDouble() * 4);
		int y = MathHelper.floor_double(enderman.posY + rand.nextDouble() * 3);
		int z = MathHelper.floor_double(enderman.posZ - 2 + rand.nextDouble() * 4);
		if (!world.blockExists(x, y, z)) {
			return;
		}
		Block block = world.getBlock(x, y, z);
		if (!EntityEnderman.getCarriable(block)) {
			return;
		}
		Vec3 from = Vec3.createVectorHelper(MathHelper.floor_double(enderman.posX) + 0.5D, y + 0.5D, MathHelper.floor_double(enderman.posZ) + 0.5D);
		MovingObjectPosition hit = world.rayTraceBlocks(from, Vec3.createVectorHelper(x + 0.5D, y + 0.5D, z + 0.5D));
		boolean isReachable = hit == null ? isSamePlace(from, x, z) : hit.blockX == x && hit.blockY == y && hit.blockZ == z;
		if (!isReachable || !CompatBukkit.canChangeBlock(enderman, x, y, z, Blocks.air, 0)) {
			return;
		}
		// not how it was turned, but which one it was
		int meta = block.getDamageValue(world, x, y, z);
		world.setBlockToAir(x, y, z);
		VibrationManager.emit(world, VibrationEvent.BLOCK_DESTROY, x, y, z, enderman, block);
		enderman.func_146081_a/*setCarriedBlock*/(block);
		enderman.setCarryingData(meta);
	}

	private static boolean isSamePlace(Vec3 from, int x, int z) {
		return MathHelper.floor_double(from.xCoord) == x && MathHelper.floor_double(from.zCoord) == z;
	}

	private static void place(EntityEnderman enderman) {
		World world = enderman.worldObj;
		Random rand = enderman.getRNG();
		int x = MathHelper.floor_double(enderman.posX - 1 + rand.nextDouble() * 2);
		int y = MathHelper.floor_double(enderman.posY + rand.nextDouble() * 2);
		int z = MathHelper.floor_double(enderman.posZ - 1 + rand.nextDouble() * 2);
		if (!world.blockExists(x, y, z) || !world.isAirBlock(x, y, z) || !isFullBlock(world, x, y - 1, z)) {
			return;
		}
		Block block = enderman.func_146080_bZ/*getCarriedBlock*/();
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
		if (block.canBlockStay(world, x, y, z) && world.getEntitiesWithinAABBExcludingEntity(enderman, box).isEmpty()
				&& CompatBukkit.canChangeBlock(enderman, x, y, z, block, enderman.getCarryingData())) {
			world.setBlock(x, y, z, block, enderman.getCarryingData(), 3);
			VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x, y, z, enderman, block);
			enderman.func_146081_a/*setCarriedBlock*/(Blocks.air);
			enderman.setCarryingData(0);
		}
	}

	private static boolean isFullBlock(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == Blocks.air || block == Blocks.bedrock) {
			return false;
		}
		AxisAlignedBB box = block.getCollisionBoundingBoxFromPool(world, x, y, z);
		return box != null && box.minX <= x && box.minY <= y && box.minZ <= z && box.maxX >= x + 1 && box.maxY >= y + 1 && box.maxZ >= z + 1;
	}

	/**
	 * @return Where the enderman would land if it teleports there is a bad place
	 */
	public static boolean isBadGround(World world, double x, double y, double z) {
		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(y);
		int blockZ = MathHelper.floor_double(z);
		if (!world.blockExists(blockX, blockY, blockZ)) {
			return true;
		}
		int minY = CompatBelowCore.getMinY(world);
		while (blockY > minY && !world.getBlock(blockX, blockY - 1, blockZ).getMaterial().blocksMovement()) {
			blockY--;
		}
		Block ground = world.getBlock(blockX, blockY - 1, blockZ);
		Block inside = world.getBlock(blockX, blockY, blockZ);
		return isDangerous(ground) || ground == Blocks.bedrock || isDangerous(inside);
	}

	private static boolean isDangerous(Block block) {
		return block == Blocks.fire || block == Blocks.cactus || block != Blocks.air && (block == ModBlocks.MAGMA.get() || block == ModBlocks.SWEET_BERRY_BUSH.get()
				|| block == ModBlocks.WITHER_ROSE.get() || block == ModBlocks.POWDER_SNOW.get() || block == ModBlocks.CAMPFIRE.get() || block == ModBlocks.SOUL_CAMPFIRE.get()
				|| block == ModBlocks.POINTED_DRIPSTONE.get() || block == ModBlocks.LAVA_CAULDRON.get() || block == ModBlocks.SULFUR_SPIKE.get() || block == ModBlocks.ICICLE.get());
	}

	public static void dropCarried(EntityEnderman enderman) {
		Block block = enderman.func_146080_bZ/*getCarriedBlock*/();
		Item item = Item.getItemFromBlock(block);
		if (item != null) {
			enderman.entityDropItem(new ItemStack(item, 1, item.getHasSubtypes() ? enderman.getCarryingData() : 0), 0);
		}
	}
}
