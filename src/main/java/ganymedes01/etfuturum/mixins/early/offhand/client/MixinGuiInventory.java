package ganymedes01.etfuturum.mixins.early.offhand.client;

import ganymedes01.etfuturum.client.offhand.OffhandGui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Container;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiInventory.class)
public abstract class MixinGuiInventory extends GuiContainer {

	private MixinGuiInventory(Container container) {
		super(container);
	}

	/**
	 * Before the player is drawn.
	 */
	@Inject(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiInventory;drawTexturedModalRect(IIIIII)V", ordinal = 0, shift = At.Shift.AFTER))
	private void drawOffhandSlot(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		OffhandGui.drawSlot(this, guiLeft, guiTop, OffhandGui.getSlot(inventorySlots.inventorySlots));
	}
}
