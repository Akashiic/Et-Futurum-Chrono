package ganymedes01.etfuturum.entities.ai.walking;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BaseSpeleothem;
import ganymedes01.etfuturum.blocks.BlockBerryBush;
import ganymedes01.etfuturum.blocks.BlockBigDripleaf;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockHoney;
import ganymedes01.etfuturum.blocks.BlockLavaCauldron;
import ganymedes01.etfuturum.blocks.BlockMagma;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.blocks.BlockWitherRose;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

/**
 * What single blocks are for those who walk.
 */
final class GroundTypes {

	private static final int DOOR_OPEN_FLAG = 4;
	private static final int DOOR_TOP_FLAG = 8;

	private GroundTypes() {
	}

	static GroundType get(World world, Block block, int x, int y, int z) {
		Material material = block.getMaterial();
		if (material == Material.air) {
			return GroundType.OPEN;
		} else if (block.isNormalCube()) {
			return block instanceof BlockMagma ? GroundType.FIRE : material == Material.leaves ? GroundType.LEAVES : GroundType.BLOCKED;
		} else if (material == Material.water) {
			return GroundType.WATER;
		} else if (material == Material.lava) {
			return GroundType.LAVA;
		} else if (block instanceof BlockTrapDoor || block instanceof BlockLilyPad || block instanceof BlockBigDripleaf) {
			return GroundType.DROP_DOWN;
		} else if (block instanceof BlockPowderSnow) {
			return GroundType.POWDER_SNOW;
		} else if (material == Material.cactus || block instanceof BlockBerryBush) {
			return GroundType.DAMAGING;
		} else if (block instanceof BlockWitherRose || block instanceof BaseSpeleothem) {
			return GroundType.DAMAGE_CAUTIOUS;
		} else if (block instanceof BlockHoney) {
			return GroundType.STICKY;
		} else if (block instanceof BlockRailBase) {
			return GroundType.RAIL;
		} else if (block.isLeaves(world, x, y, z)) {
			return GroundType.LEAVES;
		} else if (material == Material.fire || block instanceof BlockMagma || block instanceof BlockLavaCauldron
				|| block instanceof BlockCampfire && BlockCampfire.isLit(world.getBlockMetadata(x, y, z))) {
			return GroundType.FIRE;
		} else if (block instanceof BlockDoor) {
			if (isDoorOpen(world, x, y, z)) {
				return GroundType.DOOR_OPEN;
			}
			return material == Material.iron ? GroundType.DOOR_IRON_CLOSED : GroundType.DOOR_WOOD_CLOSED;
		} else if (block instanceof BlockFence || block instanceof BlockWall || block.getRenderType() == 11 || block.getRenderType() == 32
				|| block instanceof BlockFenceGate && !BlockFenceGate.isFenceGateOpen(world.getBlockMetadata(x, y, z))) {
			return GroundType.FENCE;
		}
		return !(block instanceof BlockCampfire) && block.getBlocksMovement(world, x, y, z)
				|| block.getCollisionBoundingBoxFromPool(world, x, y, z) == null ? GroundType.OPEN : GroundType.BLOCKED;
	}

	private static boolean isDoorOpen(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return ((meta & DOOR_TOP_FLAG) != 0 ? world.getBlockMetadata(x, y - 1, z) & DOOR_OPEN_FLAG : meta & DOOR_OPEN_FLAG) != 0;
	}
}
