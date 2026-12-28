package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import ganymedes01.etfuturum.recipes.SmithingTableRecipes;
import ganymedes01.etfuturum.recipes.SmithingTableRecipes.SmithingTableRecipe;
import ganymedes01.etfuturum.trim.ArmorTrim;
import ganymedes01.etfuturum.trim.TrimMaterial;
import ganymedes01.etfuturum.trim.TrimPattern;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * The smithing table with a slot for templates. {@link ContainerSmithingTable} is the one without.
 */
public class ContainerSmithing extends ContainerTable {

	public static final int TEMPLATE = 0;
	public static final int BASE = 1;
	public static final int ADDITION = 2;

	private boolean usesTemplate;

	public ContainerSmithing(InventoryPlayer inventory, World world, int x, int y, int z) {
		super(world, x, y, z, ModBlocks.SMITHING_TABLE.get(), 3, "block.smithing_table.use");
		addSlotToContainer(new InputSlot(TEMPLATE, 8, 48));
		addSlotToContainer(new InputSlot(BASE, 26, 48));
		addSlotToContainer(new InputSlot(ADDITION, 44, 48));
		addResultAndPlayerSlots(inventory, 98, 48);
	}

	/**
	 * @return If the items can't be used together
	 */
	public boolean isInvalid() {
		return getInput(BASE) != null && getInput(ADDITION) != null && getResult() == null;
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		usesTemplate = false;
		result.setInventorySlotContents(0, craft());
		super.onCraftMatrixChanged(inventory);
	}

	private ItemStack craft() {
		ItemStack template = getInput(TEMPLATE);
		ItemStack base = getInput(BASE);
		ItemStack addition = getInput(ADDITION);
		if (base == null || addition == null) {
			return null;
		}
		if (template != null && !ItemSmithingTemplate.isNetheriteUpgrade(template)) {
			usesTemplate = true;
			return trim(ItemSmithingTemplate.getPattern(template), base, addition);
		}
		for (SmithingTableRecipe recipe : SmithingTableRecipes.getInstance().getRecipes()) {
			if (recipe.matches(base, addition)) {
				usesTemplate = recipe.isNetheriteUpgrade() && ConfigBlocksItems.netheriteUpgradeNeedsTemplate;
				return usesTemplate && template == null ? null : recipe.getResult(base);
			}
		}
		return null;
	}

	private static ItemStack trim(TrimPattern pattern, ItemStack base, ItemStack addition) {
		TrimMaterial material = TrimMaterial.byItem(addition);
		if (material == null || !ArmorTrim.canHaveTrim(base)) {
			return null;
		}
		ArmorTrim trim = new ArmorTrim(pattern, material);
		if (trim.isSame(ArmorTrim.get(base))) {
			return null;
		}
		ItemStack stack = base.copy();
		stack.stackSize = 1;
		trim.set(stack);
		return stack;
	}

	@Override
	protected void finishResult(EntityPlayer player, ItemStack stack) {
		OverworldAdvancementHandler.onSmithed(player, stack);
	}

	@Override
	protected void onResultTaken() {
		//Each change updates the result, and with it whether the template is used
		if (usesTemplate) {
			input.decrStackSize(TEMPLATE, 1);
		}
		input.decrStackSize(BASE, 1);
		input.decrStackSize(ADDITION, 1);
	}

	@Override
	protected int getInputSlotFor(ItemStack stack) {
		for (int slot = TEMPLATE; slot <= ADDITION; slot++) {
			if (getInput(slot) == null && accepts(slot, stack)) {
				return slot;
			}
		}
		for (int slot = TEMPLATE; slot <= ADDITION; slot++) {
			if (accepts(slot, stack) && stack.isItemEqual(getInput(slot)) && ItemStack.areItemStackTagsEqual(stack, getInput(slot))) {
				return slot;
			}
		}
		return -1;
	}

	private static boolean accepts(int slot, ItemStack stack) {
		if (slot == TEMPLATE) {
			return ItemSmithingTemplate.isTemplate(stack);
		}
		for (SmithingTableRecipe recipe : SmithingTableRecipes.getInstance().getRecipes()) {
			if (slot == BASE ? recipe.isInput(stack) : recipe.isMaterial(stack)) {
				return true;
			}
		}
		return slot == BASE ? ArmorTrim.canHaveTrim(stack) : TrimMaterial.byItem(stack) != null;
	}

	private class InputSlot extends Slot {

		private InputSlot(int index, int x, int y) {
			super(input, index, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return accepts(getSlotIndex(), stack);
		}
	}
}
