package ganymedes01.etfuturum.mixins.early.offhand.client;

import ganymedes01.etfuturum.client.gui.creative.SavedHotbars;
import ganymedes01.etfuturum.client.offhand.OffhandGui;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative extends InventoryEffectRenderer {

	@Shadow
	private static InventoryBasic field_147060_v; //The items of the selected tab
	@Shadow
	private static int selectedTabIndex;

	private MixinGuiContainerCreative(Container container) {
		super(container);
	}

	@Inject(method = "setCurrentCreativeTab", at = @At("RETURN"))
	private void moveOffhandSlot(CreativeTabs tab, CallbackInfo ci) {
		if (tab == CreativeTabs.tabInventory) {
			OffhandGui.moveCreativeSlot(inventorySlots.inventorySlots);
		}
	}

	@Inject(method = "drawGuiContainerBackgroundLayer", at = @At("RETURN"))
	private void drawOffhandSlot(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		if (selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()) {
			OffhandGui.drawSlot(this, guiLeft, guiTop, OffhandGui.getSlot(inventorySlots.inventorySlots));
		}
	}

	/**
	 * A copy of the item under the mouse goes into the off hand, like into the hotbar with its keys.
	 */
	@Inject(method = "handleMouseClick", at = @At("HEAD"), cancellable = true)
	private void copyToOffhand(Slot slot, int slotId, int button, int mode, CallbackInfo ci) {
		if (mode != 2 || button != Offhand.SWAP_BUTTON || slot == null || slot.inventory != field_147060_v) {
			return;
		}
		if (selectedTabIndex != CreativeTabs.tabInventory.getTabIndex() && slot.getHasStack() && !SavedHotbars.isLocked(slot.getStack())) {
			ItemStack stack = slot.getStack().copy();
			stack.stackSize = stack.getMaxStackSize();
			Offhand.set(mc.thePlayer, stack);
			mc.thePlayer.inventoryContainer.detectAndSendChanges();
		}
		ci.cancel();
	}

	/**
	 * The game only sends the hotbar.
	 */
	@Inject(method = "handleMouseClick", at = @At("RETURN"))
	private void sendOffhand(Slot slot, int slotId, int button, int mode, CallbackInfo ci) {
		if (mode == 2 && button == Offhand.SWAP_BUTTON) {
			mc.thePlayer.inventoryContainer.detectAndSendChanges();
		}
	}
}
