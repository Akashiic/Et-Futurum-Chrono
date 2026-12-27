package ganymedes01.etfuturum.offhand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.offhand.OffhandGui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/**
 * The off hand in the inventory of the player.
 */
public class OffhandSlot extends Slot {

	private static final int X = 77;
	private static final int Y = 62;
	private static final int FIRST_INVENTORY_SLOT = 9;

	private final EntityPlayer player;

	public OffhandSlot(InventoryPlayer inventory, EntityPlayer player) {
		super(inventory, Offhand.INVENTORY_SLOT, X, Y);
		this.player = player;
	}

	@Override
	public boolean isItemValid(ItemStack stack) {
		return Offhand.isAvailable(player);
	}

	/**
	 * It isn't there on servers without an off hand.
	 */
	@Override
	@SideOnly(Side.CLIENT)
	public boolean func_111238_b/*isEnabled*/() {
		return Offhand.isAvailable(player);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getBackgroundIconIndex() {
		return Offhand.isAvailable(player) ? OffhandGui.getEmptySlotIcon() : null;
	}

	/**
	 * A shift click on a shield puts it into the off hand if that is empty.
	 *
	 * @return If it has been moved
	 */
	public static boolean takeFrom(Container container, EntityPlayer player, int index) {
		if (index < FIRST_INVENTORY_SLOT || index >= Offhand.CONTAINER_SLOT || !Offhand.isAvailable(player) || Offhand.get(player) != null) {
			return false;
		}
		Slot slot = container.getSlot(index);
		ItemStack stack = slot.getStack();
		if (!Offhand.prefersOffhand(stack) || !slot.canTakeStack(player)) {
			return false;
		}
		slot.putStack(null);
		Offhand.set(player, stack);
		return true;
	}

	/**
	 * What the key for the off hand does while the mouse is over a slot, like the keys of the hotbar.
	 */
	public static void swapWith(Slot slot, EntityPlayer player) {
		if (slot == null || slot.inventory == player.inventory && slot.getSlotIndex() == Offhand.INVENTORY_SLOT) {
			return;
		}
		ItemStack inHand = Offhand.get(player);
		ItemStack inSlot = slot.getStack();
		if (inSlot == null && inHand == null || inSlot != null && !slot.canTakeStack(player) || inHand != null && !slot.isItemValid(inHand)) {
			return;
		}
		if (inHand == null) {
			ItemStack taken = slot.decrStackSize(inSlot.stackSize);
			Offhand.set(player, taken);
			slot.onPickupFromSlot(player, taken);
			return;
		}
		int limit = Math.min(slot.getSlotStackLimit(), inHand.getMaxStackSize());
		ItemStack taken = inSlot == null ? null : slot.decrStackSize(inSlot.stackSize);
		if (inHand.stackSize > limit) {
			//The rest stays in the hand
			slot.putStack(inHand.splitStack(limit));
			if (taken != null && !player.inventory.addItemStackToInventory(taken.copy())) {
				player.dropPlayerItemWithRandomChoice(taken, true);
			}
		} else {
			Offhand.set(player, taken);
			slot.putStack(inHand);
		}
		if (taken != null) {
			slot.onPickupFromSlot(player, taken);
		}
	}
}
