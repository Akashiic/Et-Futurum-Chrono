package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BaseLeaves;
import ganymedes01.etfuturum.blocks.BaseSlab;
import ganymedes01.etfuturum.blocks.BaseSpeleothem;
import ganymedes01.etfuturum.blocks.BaseStairs;
import ganymedes01.etfuturum.blocks.BaseTrapdoor;
import ganymedes01.etfuturum.blocks.BaseWall;
import ganymedes01.etfuturum.blocks.BlockAmethystCluster;
import ganymedes01.etfuturum.blocks.BlockBarrier;
import ganymedes01.etfuturum.blocks.BlockBigDripleaf;
import ganymedes01.etfuturum.blocks.BlockBigDripleafStem;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockCandle;
import ganymedes01.etfuturum.blocks.BlockChain;
import ganymedes01.etfuturum.blocks.BlockConduit;
import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockCoralPlant;
import ganymedes01.etfuturum.blocks.BlockDecoratedPot;
import ganymedes01.etfuturum.blocks.BlockDriedGhast;
import ganymedes01.etfuturum.blocks.BlockHangingPropagule;
import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.blocks.BlockHeavyCore;
import ganymedes01.etfuturum.blocks.BlockIceCrystal;
import ganymedes01.etfuturum.blocks.BlockIronTrapdoor;
import ganymedes01.etfuturum.blocks.BlockLantern;
import ganymedes01.etfuturum.blocks.BlockLight;
import ganymedes01.etfuturum.blocks.BlockLightningRod;
import ganymedes01.etfuturum.blocks.BlockMangroveRoots;
import ganymedes01.etfuturum.blocks.BlockModernWoodFence;
import ganymedes01.etfuturum.blocks.BlockMultiface;
import ganymedes01.etfuturum.blocks.BlockScaffolding;
import ganymedes01.etfuturum.blocks.BlockSculkSensor;
import ganymedes01.etfuturum.blocks.BlockSculkShrieker;
import ganymedes01.etfuturum.blocks.BlockSeaPickle;
import ganymedes01.etfuturum.blocks.BlockShelf;
import ganymedes01.etfuturum.blocks.BlockSmallDripleaf;
import ganymedes01.etfuturum.blocks.BlockWoodFence;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.function.Consumer;

/**
 * Water in the same place as a block. It needs Neo States or LiquidLogged, without them only the water around a block counts.
 */
public final class CompatWater {

	private static final int[] ALL_FACES = {63};
	private static final int[] BOTTOM = {1 << ForgeDirection.DOWN.ordinal()};
	private static final int[] TOP = {1 << ForgeDirection.UP.ordinal()};

	private CompatWater() {
	}

	public static void init() {
		if (ModsList.LIQUIDLOGGED.isLoaded()) {
			CompatLiquidLogged.init();
		}
		if (ModsList.NEOSTATES.isLoaded()) {
			CompatNeoStates.init();
		}
	}

	/**
	 * @return If blocks can be filled with water
	 */
	public static boolean hasWaterlogging() {
		return ModsList.LIQUIDLOGGED.isLoaded() || ModsList.NEOSTATES.isLoaded() && CompatNeoStates.isWaterloggingEnabled();
	}

	/**
	 * @return If there is a full block of water, either a source or falling water
	 */
	public static boolean isFullWater(IBlockAccess world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block != Blocks.water && block != Blocks.flowing_water) {
			return false;
		}
		int meta = world.getBlockMetadata(x, y, z);
		return meta == 0 || meta >= 8;
	}

	/**
	 * @return If the block at this position is filled with water
	 */
	public static boolean isWaterlogged(IBlockAccess world, int x, int y, int z) {
		return ModsList.LIQUIDLOGGED.isLoaded() && CompatLiquidLogged.isWaterlogged(world, x, y, z)
				|| ModsList.NEOSTATES.isLoaded() && world.getBlock(x, y, z).getMaterial() != Material.water && CompatNeoStates.isWaterAt(world, x, y, z);
	}

	/**
	 * @return If there is water at this position, with or without another block
	 */
	public static boolean isWater(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y, z).getMaterial() == Material.water || isWaterlogged(world, x, y, z);
	}

	/**
	 * For blocks that only work in water.
	 *
	 * @return If the block is filled with water, or below water if blocks can't be filled with it
	 */
	public static boolean isSubmerged(IBlockAccess world, int x, int y, int z) {
		return isWaterlogged(world, x, y, z) || !hasWaterlogging() && isWater(world, x, y + 1, z);
	}

	/**
	 * @return If there is water in the block or on any side of it
	 */
	public static boolean touchesWater(World world, int x, int y, int z) {
		if (isWaterlogged(world, x, y, z)) {
			return true;
		}
		for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
			if (isWater(world, x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @return If a bucket can pour its water into the block at this position
	 */
	public static boolean canPourInto(World world, int x, int y, int z) {
		return ModsList.NEOSTATES.isLoaded() && CompatNeoStates.canHoldWater(world.getBlock(x, y, z));
	}

	/**
	 * Fills the block at this position with water if it can hold it. Has to be called after a block was placed into water by something else
	 * than a player.
	 */
	public static void fillWater(World world, int x, int y, int z) {
		if (ModsList.LIQUIDLOGGED.isLoaded()) {
			CompatLiquidLogged.fillWater(world, x, y, z);
		}
		if (ModsList.NEOSTATES.isLoaded() && hasWaterlogging()) {
			CompatNeoStates.setWater(world, x, y, z, true);
		}
	}

	/**
	 * Takes the water out of the block at this position, the block stays.
	 *
	 * @return If there was water in it
	 */
	public static boolean removeWater(World world, int x, int y, int z) {
		boolean removed = false;
		if (ModsList.LIQUIDLOGGED.isLoaded()) {
			removed = CompatLiquidLogged.removeWater(world, x, y, z);
		}
		if (ModsList.NEOSTATES.isLoaded()) {
			removed |= CompatNeoStates.setWater(world, x, y, z, false);
		}
		return removed;
	}

	/**
	 * For blocks that disappear without {@link World#setBlockToAir}.
	 *
	 * @return What is left at this position without the block: its water, or air
	 */
	public static Block getBlockLeftBehind(IBlockAccess world, int x, int y, int z) {
		return isWaterlogged(world, x, y, z) ? Blocks.flowing_water : Blocks.air;
	}

	/**
	 * Calls it for each enabled block that can be filled with water in newer versions.
	 */
	static void forEachWaterloggable(Consumer<Block> action) {
		for (ModBlocks entry : ModBlocks.VALUES) {
			if (entry.isEnabled() && isWaterloggable(entry.get())) {
				action.accept(entry.get());
			}
		}
	}

	/**
	 * Water can't flow out of a block through a side that is completely closed.
	 *
	 * @return A bit for each closed side, for each metadata. The last value is also for each higher metadata. Null if the sides are open, or
	 * already known because of the vanilla class of the block.
	 */
	static int[] getClosedFaces(Block block) {
		if (block instanceof BlockCopperGrate || block instanceof BlockMangroveRoots || block instanceof BlockBarrier && !(block instanceof BlockLight)) {
			return ALL_FACES;
		}
		if (block instanceof BlockSculkSensor || block instanceof BlockSculkShrieker || block instanceof BlockCampfire) {
			return BOTTOM;
		}
		if (block instanceof BlockScaffolding) {
			return TOP;
		}
		if (block instanceof BlockShelf) {
			int[] back = new int[16];
			for (int meta = 0; meta < back.length; meta++) {
				back[meta] = 1 << HorizontalFacing.getDirection(meta + 2).ordinal();
			}
			return back;
		}
		return null;
	}

	private static boolean isWaterloggable(Block block) {
		if (block instanceof BaseSlab) {
			return !block.isOpaqueCube(); // double slabs are opaque
		}
		return block instanceof BaseStairs
				|| block instanceof BaseWall
				|| block instanceof BaseTrapdoor
				|| block instanceof BlockIronTrapdoor
				|| block instanceof BlockWoodFence
				|| block instanceof BlockModernWoodFence
				|| block instanceof BlockWoodSign
				|| block instanceof BaseLeaves
				|| block instanceof BlockLantern
				|| block instanceof BlockChain
				|| block instanceof BlockCopperGrate
				|| block instanceof BlockLightningRod
				|| block instanceof BaseSpeleothem
				|| block instanceof BlockIceCrystal
				|| block == ModBlocks.HANGING_ROOTS.get()
				|| block instanceof BlockHangingPropagule
				|| block instanceof BlockSmallDripleaf
				|| block instanceof BlockBigDripleaf
				|| block instanceof BlockBigDripleafStem
				|| block instanceof BlockAmethystCluster
				|| block instanceof BlockMultiface
				|| block instanceof BlockSculkSensor
				|| block instanceof BlockSculkShrieker
				|| block instanceof BlockMangroveRoots
				|| block instanceof BlockCandle
				|| block instanceof BlockHangingSign
				|| block instanceof BlockShelf
				|| block instanceof BlockCampfire
				|| block instanceof BlockDecoratedPot
				|| block instanceof BlockScaffolding
				|| block instanceof BlockCopperChest
				|| block instanceof BlockCopperGolemStatue
				|| block instanceof BlockHeavyCore
				|| block instanceof BlockCoralPlant
				|| block instanceof BlockSeaPickle
				|| block instanceof BlockConduit
				|| block instanceof BlockDriedGhast
				|| block instanceof BlockBarrier; // also covers BlockLight
	}
}
