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
import ganymedes01.etfuturum.blocks.BlockHangingPlant;
import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.blocks.BlockHeavyCore;
import ganymedes01.etfuturum.blocks.BlockIceCrystal;
import ganymedes01.etfuturum.blocks.BlockIronTrapdoor;
import ganymedes01.etfuturum.blocks.BlockLantern;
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
	 * Fills the block at this position with water if it can hold it. Has to be called after a block was placed into water by something else
	 * than a player.
	 */
	public static void fillWater(World world, int x, int y, int z) {
		if (ModsList.LIQUIDLOGGED.isLoaded()) {
			CompatLiquidLogged.fillWater(world, x, y, z);
		}
		if (ModsList.NEOSTATES.isLoaded() && hasWaterlogging()) {
			CompatNeoStates.fillWater(world, x, y, z);
		}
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
				|| block instanceof BlockHangingPlant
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
