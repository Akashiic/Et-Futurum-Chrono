package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.items.ItemBannerPattern;
import ganymedes01.etfuturum.recipes.crafting.RecipeAddPattern;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import ganymedes01.etfuturum.tileentities.TileEntityBanner.EnumBannerPattern;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContainerLoom extends ContainerSelectionTable {

	public static final int BANNER = 0;
	public static final int DYE = 1;
	public static final int PATTERN = 2;
	private static final int MAX_PATTERNS = 6;

	private List<EnumBannerPattern> patterns = Collections.emptyList();

	public ContainerLoom(InventoryPlayer inventory, World world, int x, int y, int z) {
		super(world, x, y, z, ModBlocks.LOOM.get(), 3, "ui.loom.take_result");
		addSlotToContainer(new InputSlot(BANNER, 13, 26));
		addSlotToContainer(new InputSlot(DYE, 33, 26));
		addSlotToContainer(new InputSlot(PATTERN, 23, 45));
		addResultAndPlayerSlots(inventory, 143, 57);
	}

	/**
	 * @return The patterns that need no item: those which are drawn in the crafting table with dye alone
	 */
	private static List<EnumBannerPattern> getFreePatterns() {
		List<EnumBannerPattern> patterns = new ArrayList<>();
		for (EnumBannerPattern pattern : EnumBannerPattern.values()) { //Not VALUES, to have those of other mods
			if (pattern.hasValidCrafting() && !pattern.hasCraftingStack()) {
				patterns.add(pattern);
			}
		}
		return patterns;
	}

	public List<EnumBannerPattern> getPatterns() {
		return patterns;
	}

	@Override
	public int getOptionCount() {
		return patterns.size();
	}

	public boolean hasMaxPatterns() {
		return getInput(BANNER) != null && TileEntityBanner.getPatterns(getInput(BANNER)) >= MAX_PATTERNS;
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		int selected = getSelected();
		EnumBannerPattern old = selected >= 0 && selected < patterns.size() ? patterns.get(selected) : null;
		if (getInput(BANNER) == null || getInput(DYE) == null || hasMaxPatterns()) {
			patterns = Collections.emptyList();
		} else if (getInput(PATTERN) == null) {
			patterns = getFreePatterns();
		} else {
			patterns = Collections.singletonList(ItemBannerPattern.getPattern(getInput(PATTERN)));
		}
		setSelected(patterns.size() == 1 ? 0 : patterns.indexOf(old));
		updateResult();
		super.onCraftMatrixChanged(inventory);
	}

	@Override
	protected void updateResult() {
		int selected = getSelected();
		ItemStack stack = null;
		if (selected >= 0 && selected < patterns.size()) {
			stack = getInput(BANNER).copy();
			stack.stackSize = 1;
			TileEntityBanner.addPattern(stack, patterns.get(selected), RecipeAddPattern.getDyeIndex(getInput(DYE)));
		}
		result.setInventorySlotContents(0, stack);
	}

	@Override
	protected void onResultTaken() {
		input.decrStackSize(BANNER, 1);
		input.decrStackSize(DYE, 1);
	}

	@Override
	protected int getInputSlotFor(ItemStack stack) {
		if (stack.getItem() == Item.getItemFromBlock(ModBlocks.BANNER.get())) {
			return BANNER;
		}
		if (ModItems.BANNER_PATTERN.isEnabled() && stack.getItem() == ModItems.BANNER_PATTERN.get()) {
			return PATTERN;
		}
		return RecipeAddPattern.isDye(stack) ? DYE : -1;
	}

	private class InputSlot extends Slot {

		private InputSlot(int index, int x, int y) {
			super(input, index, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return getInputSlotFor(stack) == getSlotIndex();
		}
	}
}
