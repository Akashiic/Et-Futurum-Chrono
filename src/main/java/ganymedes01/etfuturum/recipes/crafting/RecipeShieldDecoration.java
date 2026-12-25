package ganymedes01.etfuturum.recipes.crafting;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.items.ItemShield;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/**
 * A shield takes over the patterns of a banner, once.
 */
public class RecipeShieldDecoration implements IRecipe {

	@Override
	public boolean matches(InventoryCrafting inventory, World world) {
		return getCraftingResult(inventory) != null;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inventory) {
		ItemStack shield = null;
		ItemStack banner = null;
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			ItemStack stack = inventory.getStackInSlot(i);
			if (stack == null) {
				continue;
			}
			if (shield == null && ItemShield.isShield(stack) && !ItemShield.hasBanner(stack)) {
				shield = stack;
			} else if (banner == null && stack.getItem() == ModBlocks.BANNER.getItem()) {
				banner = stack;
			} else {
				return null;
			}
		}
		return shield == null || banner == null ? null : ItemShield.decorate(shield, banner);
	}

	@Override
	public int getRecipeSize() {
		return 2;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return ModItems.SHIELD.newItemStack();
	}
}
