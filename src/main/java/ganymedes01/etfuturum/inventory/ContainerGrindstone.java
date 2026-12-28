package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.enchantment.Curse;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Removes enchantments and repairs an item with another one of the same type.
 */
public class ContainerGrindstone extends Container {

	private static final int RESULT_SLOT = 2;
	private static final int INVENTORY_START = 3;
	private static final int INVENTORY_END = 39;
	private static final int REPAIR_BONUS = 5;

	private final World world;
	private final int posX;
	private final int posY;
	private final int posZ;
	private final IInventory input = new InventoryBasic("", false, 2) {
		@Override
		public void markDirty() {
			super.markDirty();
			onCraftMatrixChanged(this);
		}
	};
	private final IInventory result = new InventoryCraftResult();

	public ContainerGrindstone(InventoryPlayer inventory, World world, int x, int y, int z) {
		this.world = world;
		posX = x;
		posY = y;
		posZ = z;
		addSlotToContainer(new InputSlot(input, 0, 49, 19));
		addSlotToContainer(new InputSlot(input, 1, 49, 40));
		addSlotToContainer(new ResultSlot(result, 0, 129, 34));
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlotToContainer(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlotToContainer(new Slot(inventory, column, 8 + column * 18, 142));
		}
	}

	private static Map<Integer, Integer> getEnchantments(ItemStack stack) {
		@SuppressWarnings("unchecked")
		Map<Integer, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
		return enchantments;
	}

	/**
	 * Curses stay on the item.
	 *
	 * @param other Another item whose curses are added, or null
	 */
	private static ItemStack withoutEnchantments(ItemStack stack, ItemStack other) {
		Map<Integer, Integer> curses = getCurses(stack);
		if (other != null) {
			getCurses(other).forEach(curses::putIfAbsent);
		}
		if (stack.getItem() == Items.enchanted_book && curses.isEmpty()) {
			ItemStack book = new ItemStack(Items.book, stack.stackSize);
			if (stack.hasDisplayName()) {
				book.setStackDisplayName(stack.getDisplayName());
			}
			return book;
		}
		ItemStack plain = stack.copy();
		NBTTagCompound nbt = plain.getTagCompound();
		if (nbt != null) {
			nbt.removeTag("ench");
			nbt.removeTag("StoredEnchantments");
			nbt.removeTag("RepairCost");
			if (nbt.hasNoTags()) {
				plain.setTagCompound(null);
			}
		}
		if (!curses.isEmpty()) {
			EnchantmentHelper.setEnchantments(curses, plain);
			plain.setRepairCost((1 << curses.size()) - 1); // As if each of them had been added in an anvil
		}
		return plain;
	}

	private static Map<Integer, Integer> getCurses(ItemStack stack) {
		Map<Integer, Integer> curses = new LinkedHashMap<>(getEnchantments(stack));
		curses.keySet().removeIf(id -> !Curse.isCurse(Enchantment.enchantmentsList[id]));
		return curses;
	}

	private static ItemStack getResult(ItemStack first, ItemStack second) {
		if (first == null && second == null || first != null && first.stackSize > 1 || second != null && second.stackSize > 1) {
			return null;
		}
		if (first == null || second == null) {
			ItemStack stack = first == null ? second : first;
			return getEnchantments(stack).isEmpty() ? null : withoutEnchantments(stack, null);
		}
		if (first.getItem() != second.getItem()) {
			return null;
		}
		ItemStack merged = first.copy();
		if (first.isItemStackDamageable()) {
			int durability = Math.max(first.getMaxDamage(), second.getMaxDamage());
			int remaining = first.getMaxDamage() - first.getItemDamageForDisplay() + second.getMaxDamage() - second.getItemDamageForDisplay() + durability * REPAIR_BONUS / 100;
			merged.setItemDamage(Math.max(durability - remaining, 0));
		} else {
			if (first.getMaxStackSize() < 2 || !ItemStack.areItemStacksEqual(first, second)) {
				return null;
			}
			merged.stackSize = 2;
		}
		return withoutEnchantments(merged, second);
	}

	/**
	 * @return If there are items that can't be used together
	 */
	public boolean isInvalid() {
		return (input.getStackInSlot(0) != null || input.getStackInSlot(1) != null) && result.getStackInSlot(0) == null;
	}

	private int getExperience() {
		int amount = 0;
		for (int i = 0; i < input.getSizeInventory(); i++) {
			ItemStack stack = input.getStackInSlot(i);
			if (stack != null) {
				for (Map.Entry<Integer, Integer> entry : getEnchantments(stack).entrySet()) {
					Enchantment enchantment = Enchantment.enchantmentsList[entry.getKey()];
					if (enchantment != null && !Curse.isCurse(enchantment)) {
						amount += enchantment.getMinEnchantability(entry.getValue());
					}
				}
			}
		}
		if (amount <= 0) {
			return 0;
		}
		int half = (amount + 1) / 2;
		return half + world.rand.nextInt(half);
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		result.setInventorySlotContents(0, getResult(input.getStackInSlot(0), input.getStackInSlot(1)));
		super.onCraftMatrixChanged(inventory);
	}

	@Override
	public void onContainerClosed(EntityPlayer player) {
		super.onContainerClosed(player);
		if (!world.isRemote) {
			for (int i = 0; i < input.getSizeInventory(); i++) {
				ItemStack stack = input.getStackInSlotOnClosing(i);
				if (stack != null) {
					player.dropPlayerItemWithRandomChoice(stack, false);
				}
			}
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return world.getBlock(posX, posY, posZ) == ModBlocks.GRINDSTONE.get() && player.getDistanceSq(posX + 0.5D, posY + 0.5D, posZ + 0.5D) <= 64;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		if (index < INVENTORY_START) {
			if (!mergeItemStack(stack, INVENTORY_START, INVENTORY_END, index == RESULT_SLOT)) {
				return null;
			}
			slot.onSlotChange(stack, original);
		} else if (!InputSlot.accepts(stack) || !moveToInput(stack)) {
			int hotbarStart = INVENTORY_END - 9;
			boolean inHotbar = index >= hotbarStart;
			if (!mergeItemStack(stack, inHotbar ? INVENTORY_START : hotbarStart, inHotbar ? hotbarStart : INVENTORY_END, false)) {
				return null;
			}
		}
		if (stack.stackSize == 0) {
			slot.putStack(null);
		} else {
			slot.onSlotChanged();
		}
		if (stack.stackSize == original.stackSize) {
			return null;
		}
		slot.onPickupFromSlot(player, stack);
		return original;
	}

	private boolean moveToInput(ItemStack stack) {
		return (input.getStackInSlot(0) == null || input.getStackInSlot(1) == null) && mergeItemStack(stack, 0, RESULT_SLOT, false);
	}

	private static class InputSlot extends Slot {

		InputSlot(IInventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		static boolean accepts(ItemStack stack) {
			return stack.isItemStackDamageable() || !getEnchantments(stack).isEmpty();
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return accepts(stack);
		}
	}

	private class ResultSlot extends Slot {

		ResultSlot(IInventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}

		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
			if (!world.isRemote) {
				int experience = getExperience();
				while (experience > 0) {
					int split = EntityXPOrb.getXPSplit(experience);
					experience -= split;
					world.spawnEntityInWorld(new EntityXPOrb(world, posX + 0.5D, posY + 0.5D, posZ + 0.5D, split));
				}
				world.playSoundEffect(posX + 0.5D, posY + 0.5D, posZ + 0.5D, Reference.MCAssetVer + ":block.grindstone.use", 1, world.rand.nextFloat() * 0.1F + 0.9F);
			}
			input.setInventorySlotContents(0, null);
			input.setInventorySlotContents(1, null);
			super.onPickupFromSlot(player, stack);
		}
	}
}
