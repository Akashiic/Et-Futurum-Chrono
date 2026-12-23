package ganymedes01.etfuturum.recipes.crafting;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import ganymedes01.etfuturum.tileentities.TileEntityDecoratedPot;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/**
 * A pot made of four bricks or sherds, each of them becomes one side.
 */
public class RecipeDecoratedPot implements IRecipe {

	private static final int GRID_SIZE = 9;
	/** The slots of the back, left, right and front. */
	private static final int[] SLOTS = {1, 3, 5, 7};

	private static String[] getSherds(InventoryCrafting grid) {
		if (grid.getSizeInventory() != GRID_SIZE) {
			return null;
		}
		int items = 0;
		for (int slot = 0; slot < GRID_SIZE; slot++) {
			if (grid.getStackInSlot(slot) != null) {
				items++;
			}
		}
		if (items != SLOTS.length) {
			return null;
		}
		String[] sherds = new String[SLOTS.length];
		for (int i = 0; i < SLOTS.length; i++) {
			sherds[i] = ItemPotterySherd.getPattern(grid.getStackInSlot(SLOTS[i]));
			if (sherds[i] == null) {
				return null;
			}
		}
		return sherds;
	}

	@Override
	public boolean matches(InventoryCrafting grid, World world) {
		return getSherds(grid) != null;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting grid) {
		String[] sherds = getSherds(grid);
		return sherds == null ? null : TileEntityDecoratedPot.withSherds(getRecipeOutput(), sherds);
	}

	@Override
	public int getRecipeSize() {
		return GRID_SIZE;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return ModBlocks.DECORATED_POT.newItemStack();
	}
}
