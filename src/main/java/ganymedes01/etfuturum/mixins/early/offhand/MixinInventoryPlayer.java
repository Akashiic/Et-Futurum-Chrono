package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.ducks.IOffhandInventory;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The stack of the off hand has its own field, so the main inventory keeps the size and the armor the numbers that mods expect.
 */
@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer implements IOffhandInventory {

	/** The slot that the Backhand mod used in saved inventories. */
	@Unique
	private static final int ETFUTURUM$BACKHAND_SLOT = 36;

	@Shadow
	public ItemStack[] mainInventory;
	@Shadow
	public int currentItem;
	@Shadow
	public EntityPlayer player;
	/** That of the main hand while the hands are swapped. */
	@Unique
	private ItemStack etfuturum$otherStack;
	/** The slot of the hotbar that the off hand uses now, or -1. */
	@Unique
	private int etfuturum$swappedSlot = -1;

	@Shadow
	public abstract int getInventoryStackLimit();

	@Shadow
	public abstract ItemStack getCurrentItem();

	@Override
	public ItemStack etfuturum$getOffhandStack() {
		return etfuturum$isSwapped() ? mainInventory[etfuturum$swappedSlot] : etfuturum$otherStack;
	}

	@Override
	public void etfuturum$setOffhandStack(ItemStack stack) {
		if (etfuturum$isSwapped()) {
			mainInventory[etfuturum$swappedSlot] = stack;
		} else {
			etfuturum$otherStack = stack;
		}
	}

	@Override
	public ItemStack etfuturum$getOtherStack() {
		return etfuturum$otherStack;
	}

	@Override
	public void etfuturum$setOtherStack(ItemStack stack) {
		etfuturum$otherStack = stack;
	}

	@Override
	public boolean etfuturum$isSwapped() {
		return etfuturum$swappedSlot >= 0;
	}

	@Override
	public boolean etfuturum$beginSwap() {
		if (etfuturum$isSwapped() || currentItem < 0 || currentItem >= InventoryPlayer.getHotbarSize()) {
			return false;
		}
		etfuturum$swappedSlot = currentItem;
		etfuturum$swapStacks();
		return true;
	}

	@Override
	public void etfuturum$endSwap() {
		if (etfuturum$otherStack != null && etfuturum$otherStack.stackSize <= 0) {
			//Used up by what was in the off hand
			etfuturum$otherStack = null;
		}
		etfuturum$swapStacks();
		etfuturum$swappedSlot = -1;
	}

	@Unique
	private void etfuturum$swapStacks() {
		ItemStack stack = mainInventory[etfuturum$swappedSlot];
		mainInventory[etfuturum$swappedSlot] = etfuturum$otherStack;
		etfuturum$otherStack = stack;
	}

	@Inject(method = "getStackInSlot", at = @At("HEAD"), cancellable = true)
	private void getOffhand(int slot, CallbackInfoReturnable<ItemStack> cir) {
		if (slot == Offhand.INVENTORY_SLOT) {
			cir.setReturnValue(etfuturum$getOffhandStack());
		}
	}

	@Inject(method = "setInventorySlotContents", at = @At("HEAD"), cancellable = true)
	private void setOffhand(int slot, ItemStack stack, CallbackInfo ci) {
		if (slot == Offhand.INVENTORY_SLOT) {
			etfuturum$setOffhandStack(stack);
			ci.cancel();
		}
	}

	@Inject(method = "decrStackSize", at = @At("HEAD"), cancellable = true)
	private void takeFromOffhand(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
		if (slot != Offhand.INVENTORY_SLOT) {
			return;
		}
		ItemStack stack = etfuturum$getOffhandStack();
		if (stack == null || stack.stackSize <= count) {
			etfuturum$setOffhandStack(null);
			cir.setReturnValue(stack);
			return;
		}
		cir.setReturnValue(stack.splitStack(count));
	}

	@Inject(method = "getStackInSlotOnClosing", at = @At("HEAD"), cancellable = true)
	private void takeOffhand(int slot, CallbackInfoReturnable<ItemStack> cir) {
		if (slot == Offhand.INVENTORY_SLOT) {
			cir.setReturnValue(etfuturum$getOffhandStack());
			etfuturum$setOffhandStack(null);
		}
	}

	@Inject(method = "writeToNBT", at = @At("RETURN"))
	private void saveOffhand(NBTTagList list, CallbackInfoReturnable<NBTTagList> cir) {
		ItemStack stack = etfuturum$getOffhandStack();
		if (stack != null) {
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setByte("Slot", (byte) Offhand.NBT_SLOT);
			stack.writeToNBT(nbt);
			list.appendTag(nbt);
		}
	}

	@Inject(method = "readFromNBT", at = @At("RETURN"))
	private void loadOffhand(NBTTagList list, CallbackInfo ci) {
		ItemStack offhand = null;
		ItemStack backhand = null;
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound nbt = list.getCompoundTagAt(i);
			int slot = nbt.getByte("Slot") & 255;
			if (slot == Offhand.NBT_SLOT) {
				offhand = ItemStack.loadItemStackFromNBT(nbt);
			} else if (slot == ETFUTURUM$BACKHAND_SLOT && mainInventory.length <= ETFUTURUM$BACKHAND_SLOT) {
				backhand = ItemStack.loadItemStackFromNBT(nbt);
			}
		}
		etfuturum$setOffhandStack(offhand == null ? backhand : offhand);
	}

	@Inject(method = "copyInventory", at = @At("RETURN"))
	private void copyOffhand(InventoryPlayer from, CallbackInfo ci) {
		etfuturum$setOffhandStack(ItemStack.copyItemStack(((IOffhandInventory) from).etfuturum$getOffhandStack()));
	}

	@Inject(method = "dropAllItems", at = @At("RETURN"))
	private void dropOffhand(CallbackInfo ci) {
		if (etfuturum$otherStack != null) {
			player.func_146097_a/*dropItem*/(etfuturum$otherStack, true, false);
			etfuturum$otherStack = null;
		}
	}

	@ModifyReturnValue(method = "clearInventory", at = @At("RETURN"))
	private int clearOffhand(int count, Item item, int damage) {
		ItemStack stack = etfuturum$otherStack;
		if (stack == null || item != null && stack.getItem() != item || damage > -1 && stack.getItemDamage() != damage) {
			return count;
		}
		etfuturum$otherStack = null;
		return count + stack.stackSize;
	}

	@ModifyReturnValue(method = "hasItem", at = @At("RETURN"))
	private boolean hasItemInOffhand(boolean found, Item item) {
		return found || etfuturum$otherStack != null && etfuturum$otherStack.getItem() == item;
	}

	@ModifyReturnValue(method = "hasItemStack", at = @At("RETURN"))
	private boolean hasStackInOffhand(boolean found, ItemStack stack) {
		return found || etfuturum$otherStack != null && etfuturum$otherStack.isItemEqual(stack);
	}

	/**
	 * Arrows are taken from the other hand first, as in newer versions, and everything else last.
	 */
	@WrapMethod(method = "consumeInventoryItem")
	private boolean consumeFromOffhand(Item item, Operation<Boolean> original) {
		boolean isInOffhand = etfuturum$otherStack != null && etfuturum$otherStack.getItem() == item;
		if ((!isInOffhand || item != Items.arrow) && original.call(item)) {
			return true;
		}
		if (isInOffhand && --etfuturum$otherStack.stackSize <= 0) {
			etfuturum$otherStack = null;
		}
		return isInOffhand;
	}

	/**
	 * Picked up items join those in the off hand, after those in the main hand and before all others.
	 */
	@Inject(method = "storePartialItemStack", at = @At("HEAD"), cancellable = true)
	private void storeInOffhand(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
		if (etfuturum$isSwapped() || !etfuturum$canMerge(etfuturum$otherStack, stack) || etfuturum$canMerge(getCurrentItem(), stack)) {
			return;
		}
		int space = Math.min(etfuturum$otherStack.getMaxStackSize(), getInventoryStackLimit()) - etfuturum$otherStack.stackSize;
		int moved = Math.min(space, stack.stackSize);
		etfuturum$otherStack.stackSize += moved;
		etfuturum$otherStack.animationsToGo = 5;
		cir.setReturnValue(stack.stackSize - moved);
	}

	@Unique
	private boolean etfuturum$canMerge(ItemStack stack, ItemStack added) {
		return stack != null && stack.getItem() == added.getItem() && stack.isStackable() && stack.stackSize < Math.min(stack.getMaxStackSize(), getInventoryStackLimit())
				&& (!stack.getHasSubtypes() || stack.getItemDamage() == added.getItemDamage()) && ItemStack.areItemStackTagsEqual(stack, added);
	}

	/**
	 * Items think that they are held, so that maps are filled in for example.
	 */
	@Inject(method = "decrementAnimations", at = @At("RETURN"))
	private void tickOffhand(CallbackInfo ci) {
		if (etfuturum$otherStack != null && !etfuturum$isSwapped()) {
			Offhand.run(player, () -> {
				ItemStack stack = getCurrentItem();
				if (stack != null) {
					stack.updateAnimation(player.worldObj, player, currentItem, true);
				}
			});
		}
	}
}
