package ganymedes01.etfuturum.entities;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.world.World;

/**
 * The color that the child of two parents gets.
 */
public final class DyeMixing {

	private DyeMixing() {
	}

	/**
	 * @param first  Metadata of a dye
	 * @param second Metadata of a dye
	 * @return What both make when crafted together, or one of them if they can't be mixed
	 */
	public static int mix(World world, int first, int second) {
		InventoryCrafting grid = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return false;
			}
		}, 2, 1);
		grid.setInventorySlotContents(0, new ItemStack(Items.dye, 1, first));
		grid.setInventorySlotContents(1, new ItemStack(Items.dye, 1, second));
		ItemStack mixed = CraftingManager.getInstance().findMatchingRecipe(grid, world);
		if (mixed != null && mixed.getItem() == Items.dye) {
			return mixed.getItemDamage();
		}
		return world.rand.nextBoolean() ? first : second;
	}
}
