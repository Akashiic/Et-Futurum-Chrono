package ganymedes01.etfuturum.mixins.early.offhand.client;

import ganymedes01.etfuturum.client.offhand.OffhandKey;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer extends GuiScreen {

	@Shadow
	private Slot theSlot;

	@Shadow
	protected abstract void handleMouseClick(Slot slot, int slotId, int button, int mode);

	@Inject(method = "checkHotbarKeys", at = @At("HEAD"), cancellable = true)
	private void swapWithOffhand(int keyCode, CallbackInfoReturnable<Boolean> cir) {
		if (theSlot != null && OffhandKey.INSTANCE.is(keyCode) && Offhand.isAvailable(mc.thePlayer) && mc.thePlayer.inventory.getItemStack() == null) {
			handleMouseClick(theSlot, theSlot.slotNumber, Offhand.SWAP_BUTTON, 2);
			cir.setReturnValue(true);
		}
	}
}
