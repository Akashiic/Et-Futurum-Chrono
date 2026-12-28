package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockSmoker;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.SmokerRecipes;
import net.minecraft.item.ItemStack;

public class TileEntitySmoker extends TileEntityFastFurnace {

	@Override
	protected ItemStack getSmeltingResult(ItemStack input) {
		return SmokerRecipes.smelting().getSmeltingResult(input);
	}

	@Override
	protected float getSmeltingExperience(ItemStack result) {
		return SmokerRecipes.smelting().getSmeltingExperience(result);
	}

	@Override
	protected void updateBlock(boolean isLit) {
		BlockSmoker.updateFurnaceBlockState(isLit, worldObj, xCoord, yCoord, zCoord);
	}

	@Override
	protected String getDefaultName() {
		return "container." + Reference.MOD_ID + ".smoker";
	}
}
