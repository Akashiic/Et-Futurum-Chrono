package ganymedes01.etfuturum.recipebook;

import ganymedes01.etfuturum.inventory.ContainerBlastFurnace;
import ganymedes01.etfuturum.inventory.ContainerSmoker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * The slots of a container that the recipe book fills.
 */
public final class RecipeGrid {

	public final RecipeBookType type;
	public final int width;
	public final int height;
	public final Slot[] slots;
	public final Slot result;
	/** It is null if it is not a furnace. */
	public final Slot fuel;

	private RecipeGrid(RecipeBookType type, int width, int height, Slot[] slots, Slot result, Slot fuel) {
		this.type = type;
		this.width = width;
		this.height = height;
		this.slots = slots;
		this.result = result;
		this.fuel = fuel;
	}

	/**
	 * @return null if the container has no recipe book, or if another mod has changed its slots.
	 */
	public static RecipeGrid of(Container container) {
		if (container instanceof ContainerWorkbench) {
			return ofCrafting(container, ((ContainerWorkbench) container).craftMatrix, 3);
		}
		if (container instanceof ContainerPlayer) {
			return ofCrafting(container, ((ContainerPlayer) container).craftMatrix, 2);
		}
		if (container instanceof ContainerFurnace) {
			return ofFurnace(container, RecipeBookType.FURNACE);
		}
		if (container instanceof ContainerBlastFurnace) {
			return ofFurnace(container, RecipeBookType.BLAST_FURNACE);
		}
		return container instanceof ContainerSmoker ? ofFurnace(container, RecipeBookType.SMOKER) : null;
	}

	private static RecipeGrid ofCrafting(Container container, IInventory matrix, int size) {
		Slot[] slots = new Slot[size * size];
		if (container.inventorySlots.size() <= slots.length) {
			return null;
		}
		for (int i = 0; i < slots.length; i++) {
			slots[i] = (Slot) container.inventorySlots.get(i + 1);
			if (slots[i].inventory != matrix || slots[i].getSlotIndex() != i) {
				return null;
			}
		}
		return new RecipeGrid(RecipeBookType.CRAFTING, size, size, slots, (Slot) container.inventorySlots.get(0), null);
	}

	private static RecipeGrid ofFurnace(Container container, RecipeBookType type) {
		if (container.inventorySlots.size() < 3) {
			return null;
		}
		return new RecipeGrid(type, 1, 1, new Slot[]{(Slot) container.inventorySlots.get(0)}, (Slot) container.inventorySlots.get(2),
				(Slot) container.inventorySlots.get(1));
	}

	public boolean fits(BookRecipe recipe) {
		return recipe.type == type && recipe.fits(width, height);
	}

	public AvailableItems getAvailableItems(EntityPlayer player) {
		AvailableItems available = new AvailableItems();
		for (ItemStack stack : player.inventory.mainInventory) {
			available.add(stack);
		}
		for (Slot slot : slots) {
			available.add(slot.getStack());
		}
		return available;
	}

	/**
	 * Whether what is in the slots now is this recipe.
	 */
	boolean hasRecipe(BookRecipe recipe, World world) {
		if (recipe.recipe != null) {
			return recipe.recipe.matches((InventoryCrafting) slots[0].inventory, world);
		}
		ItemStack stack = slots[0].getStack();
		return stack != null && recipe.accepts(0, ItemKeys.get(stack));
	}
}
