package ganymedes01.etfuturum.client.gui;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.items.BundleContents;
import ganymedes01.etfuturum.items.ItemBundle;
import ganymedes01.etfuturum.network.BundleSelectHandler;
import ganymedes01.etfuturum.network.BundleSelectMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.inventory.Slot;

/**
 * The mouse wheel selects what a bundle under the mouse gives.
 */
public final class BundleSelection {

	/** Where something is selected. */
	private static Slot selectedSlot;

	private BundleSelection() {
	}

	public static void scroll(Slot slot, int wheel) {
		if (slot == null || !ItemBundle.isBundle(slot.getStack())) {
			return;
		}
		BundleContents contents = new BundleContents(slot.getStack());
		int count = contents.getShownCount();
		if (count > 0) {
			select(slot, Math.floorMod(Math.max(contents.getSelected() - Integer.signum(wheel), -1), count));
			selectedSlot = slot;
		}
	}

	/**
	 * @param slot The slot under the mouse, or null
	 */
	public static void onHover(Slot slot) {
		if (selectedSlot != null && slot != selectedSlot) {
			if (ItemBundle.isBundle(selectedSlot.getStack()) && BundleContents.hasSelection(selectedSlot.getStack())) {
				select(selectedSlot, BundleContents.NONE_SELECTED);
			}
			selectedSlot = null;
		}
	}

	private static void select(Slot slot, int index) {
		BundleSelectHandler.select(slot.getStack(), index);
		Minecraft mc = Minecraft.getMinecraft();
		//In creative mode the client tells the server what is in the slots
		if (!(mc.currentScreen instanceof GuiContainerCreative)) {
			EtFuturum.networkWrapper.sendToServer(new BundleSelectMessage(mc.thePlayer.openContainer.windowId, slot.slotNumber, index));
		}
	}
}
