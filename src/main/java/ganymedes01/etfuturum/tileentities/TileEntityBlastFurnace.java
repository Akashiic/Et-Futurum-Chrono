package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockBlastFurnace;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.BlastFurnaceRecipes;
import net.minecraft.item.ItemStack;

public class TileEntityBlastFurnace extends TileEntityFastFurnace {

	@Override
	protected ItemStack getSmeltingResult(ItemStack input) {
		return BlastFurnaceRecipes.smelting().getSmeltingResult(input);
	}

	@Override
	protected float getSmeltingExperience(ItemStack result) {
		return BlastFurnaceRecipes.smelting().getSmeltingExperience(result);
	}

	@Override
	protected void updateBlock(boolean isLit) {
		BlockBlastFurnace.updateFurnaceBlockState(isLit, worldObj, xCoord, yCoord, zCoord);
	}

	@Override
	protected String getDefaultName() {
		return "container." + Reference.MOD_ID + ".blast_furnace";
	}
}
