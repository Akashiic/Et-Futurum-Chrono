package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * A block without an inventory of its own, that turns the items of some slots into the one of the last of its slots.
 */
public abstract class ContainerTable extends Container {

	protected final World world;
	protected final IInventory input;
	protected final IInventory result = new InventoryCraftResult();
	private final Block block;
	private final int posX;
	private final int posY;
	private final int posZ;
	private final String takeSound;
	private int inventoryStart;
	private long lastSoundTime = -1;
	private boolean isTakingResult;

	protected ContainerTable(World world, int x, int y, int z, Block block, int inputs, String takeSound) {
		this.world = world;
		this.block = block;
		this.takeSound = takeSound;
		posX = x;
		posY = y;
		posZ = z;
		input = new InventoryBasic("", false, inputs) {
			@Override
			public void markDirty() {
				super.markDirty();
				onCraftMatrixChanged(this);
			}
		};
	}

	/**
	 * To be called after the input slots were added.
	 */
	protected final void addResultAndPlayerSlots(InventoryPlayer inventory, int resultX, int resultY) {
		addSlotToContainer(new ResultSlot(resultX, resultY));
		inventoryStart = inventorySlots.size();
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlotToContainer(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlotToContainer(new Slot(inventory, column, 8 + column * 18, 142));
		}
	}

	/**
	 * Uses up what the result was made of.
	 */
	protected abstract void onResultTaken();

	/**
	 * Makes the changes to the result that can only happen once, when it is really taken. Only called on the server.
	 */
	protected void finishResult(EntityPlayer player, ItemStack stack) {
	}

	/**
	 * @return The input slot where shift-clicking puts the item, or -1
	 */
	protected abstract int getInputSlotFor(ItemStack stack);

	public final ItemStack getInput(int slot) {
		return input.getStackInSlot(slot);
	}

	public final ItemStack getResult() {
		return result.getStackInSlot(0);
	}

	protected final void playSound(String sound) {
		if (!world.isRemote && lastSoundTime != world.getTotalWorldTime()) {
			lastSoundTime = world.getTotalWorldTime();
			world.playSoundEffect(posX + 0.5D, posY + 0.5D, posZ + 0.5D, Reference.MCAssetVer + ":" + sound, 1, 1);
		}
	}

	/**
	 * The client must not get a result that is only there until all the inputs are used up.
	 */
	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		if (!isTakingResult) {
			super.onCraftMatrixChanged(inventory);
		}
	}

	@Override
	public void onContainerClosed(EntityPlayer player) {
		super.onContainerClosed(player);
		if (!world.isRemote) {
			for (int i = 0; i < input.getSizeInventory(); i++) {
				ItemStack stack = input.getStackInSlotOnClosing(i);
				if (stack != null && !(player.isEntityAlive() && player.inventory.addItemStackToInventory(stack))) {
					player.dropPlayerItemWithRandomChoice(stack, false);
				}
			}
		}
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return world.getBlock(posX, posY, posZ) == block && player.getDistanceSq(posX + 0.5D, posY + 0.5D, posZ + 0.5D) <= 64;
	}

	@Override
	public boolean func_94530_a/*canMergeSlot*/(ItemStack stack, Slot slot) {
		return slot.inventory != result && super.func_94530_a(stack, slot);
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		boolean isResult = index == inventoryStart - 1;
		int inventoryEnd = inventoryStart + 36;
		ItemStack stack = slot.getStack();
		ItemStack original = stack.copy();
		if (isResult && !world.isRemote) {
			stack = original.copy();
			finishResult(player, stack);
		}
		if (index < inventoryStart) {
			if (!mergeItemStack(stack, inventoryStart, inventoryEnd, isResult)) {
				return null;
			}
			slot.onSlotChange(stack, original);
		} else {
			int inputSlot = getInputSlotFor(stack);
			if (inputSlot >= 0) {
				if (!mergeItemStack(stack, inputSlot, inputSlot + 1, false)) {
					return null;
				}
			} else {
				int hotbarStart = inventoryEnd - 9;
				boolean inHotbar = index >= hotbarStart;
				if (!mergeItemStack(stack, inHotbar ? inventoryStart : hotbarStart, inHotbar ? hotbarStart : inventoryEnd, false)) {
					return null;
				}
			}
		}
		if (isResult && stack.stackSize > 0) {
			player.dropPlayerItemWithRandomChoice(stack.copy(), false);
			stack.stackSize = 0;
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

	private class ResultSlot extends Slot {

		ResultSlot(int x, int y) {
			super(result, 0, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}

		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
			if (!world.isRemote && stack.stackSize > 0) { //Otherwise it was shift-clicked
				finishResult(player, stack);
			}
			isTakingResult = true;
			onResultTaken();
			isTakingResult = false;
			playSound(takeSound);
			super.onPickupFromSlot(player, stack);
		}
	}
}
