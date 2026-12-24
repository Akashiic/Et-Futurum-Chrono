package ganymedes01.etfuturum.mixins.early.bundles.client;

import ganymedes01.etfuturum.client.gui.BundleSelection;
import ganymedes01.etfuturum.client.gui.BundleTooltip;
import ganymedes01.etfuturum.ducks.IHoveredSlot;
import ganymedes01.etfuturum.items.ItemBundle;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreen.class)
public class MixinGuiScreen {

	@Inject(method = "handleMouseInput", at = @At("HEAD"))
	private void selectInBundle(CallbackInfo ci) {
		if (this instanceof IHoveredSlot gui && Mouse.getEventDWheel() != 0) {
			BundleSelection.scroll(gui.etfuturum$getHoveredSlot(), Mouse.getEventDWheel());
		}
	}

	@Inject(method = "renderToolTip", at = @At("HEAD"), cancellable = true)
	private void drawBundleTooltip(ItemStack stack, int x, int y, CallbackInfo ci) {
		if (ItemBundle.isBundle(stack)) {
			GuiScreen screen = (GuiScreen) (Object) this;
			BundleTooltip.INSTANCE.draw(stack, x, y, screen.width, screen.height);
			ci.cancel();
		}
	}
}
