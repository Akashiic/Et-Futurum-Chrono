package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.recipes.StonecutterRecipes;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.List;

public class ContainerStonecutter extends ContainerSelectionTable {

	private List<ItemStack> options = Collections.emptyList();
	private ItemStack lastInput;

	public ContainerStonecutter(InventoryPlayer inventory, World world, int x, int y, int z) {
		super(world, x, y, z, ModBlocks.STONECUTTER.get(), 1, "ui.stonecutter.take_result");
		addSlotToContainer(new Slot(input, 0, 20, 33));
		addResultAndPlayerSlots(inventory, 143, 33);
	}

	public List<ItemStack> getOptions() {
		return options;
	}

	@Override
	public int getOptionCount() {
		return options.size();
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		ItemStack stack = getInput(0);
		if (stack == null || lastInput == null || !stack.isItemEqual(lastInput)) {
			lastInput = stack == null ? null : stack.copy();
			options = stack == null ? Collections.emptyList() : StonecutterRecipes.getResults(stack);
			setSelected(NONE);
			updateResult();
		}
		super.onCraftMatrixChanged(inventory);
	}

	@Override
	protected void updateResult() {
		int selected = getSelected();
		result.setInventorySlotContents(0, getInput(0) != null && selected >= 0 && selected < options.size() ? options.get(selected).copy() : null);
	}

	@Override
	protected void onResultTaken() {
		input.decrStackSize(0, 1);
		updateResult();
	}

	@Override
	protected int getInputSlotFor(ItemStack stack) {
		return StonecutterRecipes.getResults(stack).isEmpty() ? -1 : 0;
	}
}
