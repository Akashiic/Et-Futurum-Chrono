package ganymedes01.etfuturum.recipes.crafting;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.items.ItemBundle;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/**
 * The bundle keeps what is in it.
 */
public class RecipeBundleDye extends ShapelessOreRecipe {

	private final int color;

	/**
	 * @param color The damage of the wool of that color
	 */
	public RecipeBundleDye(int color) {
		super(ModItems.BUNDLE.newItemStack(1, color + 1), ModItems.BUNDLE.newItemStack(1, OreDictionary.WILDCARD_VALUE), ModRecipes.ore_dyes[15 - color]);
		this.color = color;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inventory) {
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			ItemStack stack = inventory.getStackInSlot(i);
			if (ItemBundle.isBundle(stack)) {
				if (stack.getItemDamage() == color + 1) {
					return null;
				}
				ItemStack result = stack.copy();
				result.setItemDamage(color + 1);
				return result;
			}
		}
		return null;
	}
}
