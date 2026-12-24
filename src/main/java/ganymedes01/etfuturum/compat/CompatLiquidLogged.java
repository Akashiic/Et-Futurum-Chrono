package ganymedes01.etfuturum.compat;

import com.gtnewhorizons.liquidlogged.api.FluidHolderPredicate;
import com.gtnewhorizons.liquidlogged.api.LiquidLoggedAPI;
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
		CompatWater.forEachWaterloggable(block -> LiquidLoggedAPI.registerPredicate(block, WATER_ONLY));
	}

	/** Fills the block at this position with water if it can hold it; used by structure generation. */
	public static void fillWater(World world, int x, int y, int z) {
		if (LiquidLoggedAPI.canHold(world, x, y, z, FluidRegistry.WATER)) {
			LiquidLoggedAPI.setFluid(world, x, y, z, FluidRegistry.WATER);
		}
	}

	public static boolean removeWater(World world, int x, int y, int z) {
		if (!isWaterlogged(world, x, y, z)) {
			return false;
		}
		// What setFluid returns does not tell if the fluid was removed
		LiquidLoggedAPI.setFluid(world, x, y, z, null);
		return !isWaterlogged(world, x, y, z);
	}

	public static boolean isWaterlogged(IBlockAccess world, int x, int y, int z) {
		return LiquidLoggedAPI.getFluid(world, x, y, z) == FluidRegistry.WATER;
	}
}
