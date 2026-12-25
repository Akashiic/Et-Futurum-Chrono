package ganymedes01.etfuturum.mixins.early.bundles.client;

import ganymedes01.etfuturum.client.gui.BundleSelection;
import ganymedes01.etfuturum.ducks.IHoveredSlot;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiContainer.class)
public class MixinGuiContainer implements IHoveredSlot {

	@Shadow
	private Slot theSlot;

	@Override
	public Slot etfuturum$getHoveredSlot() {
		return theSlot;
	}

	@Inject(method = "drawScreen", at = @At("RETURN"))
	private void leaveBundle(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		BundleSelection.onHover(theSlot);
	}
}
