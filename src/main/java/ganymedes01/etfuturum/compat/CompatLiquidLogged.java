package ganymedes01.etfuturum.compat;

import com.gtnewhorizons.liquidlogged.api.FluidHolderPredicate;
import com.gtnewhorizons.liquidlogged.api.LiquidLoggedAPI;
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
import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockDecoratedPot;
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
import ganymedes01.etfuturum.blocks.BlockShelf;
import ganymedes01.etfuturum.blocks.BlockSmallDripleaf;
import ganymedes01.etfuturum.blocks.BlockWoodFence;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidRegistry;

public final class CompatLiquidLogged {

	/** Water only, as in vanilla. */
	private static final FluidHolderPredicate WATER_ONLY = (world, x, y, z, block, meta, fluid) -> fluid == FluidRegistry.WATER;

	private CompatLiquidLogged() {
	}

	/** Registers every enabled EFR block that is waterloggable in modern Minecraft. */
	public static void init() {
		for (ModBlocks entry : ModBlocks.VALUES) {
			if (entry.isEnabled() && isWaterloggable(entry.get())) {
				LiquidLoggedAPI.registerPredicate(entry.get(), WATER_ONLY);
			}
		}
	}

	/** Fills the block at this position with water if it can hold it; used by structure generation. */
	public static void fillWater(World world, int x, int y, int z) {
		if (LiquidLoggedAPI.canHold(world, x, y, z, FluidRegistry.WATER)) {
			LiquidLoggedAPI.setFluid(world, x, y, z, FluidRegistry.WATER);
		}
	}

	public static boolean isWaterlogged(IBlockAccess world, int x, int y, int z) {
		return LiquidLoggedAPI.getFluid(world, x, y, z) == FluidRegistry.WATER;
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
				|| block instanceof BlockBarrier; // also covers BlockLight
	}
}
