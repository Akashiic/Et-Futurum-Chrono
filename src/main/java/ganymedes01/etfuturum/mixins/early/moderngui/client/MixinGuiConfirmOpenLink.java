package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ConfirmLayout;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiConfirmOpenLink.class)
public class MixinGuiConfirmOpenLink {

	/** Whether it warns about links of people that are not trusted */
	@Shadow
	private boolean field_146360_u;

	@Inject(method = "drawScreen", at = @At("HEAD"))
	private void leaveSpaceForWarning(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		ConfirmLayout.hasWarning = field_146360_u;
	}

	@ModifyConstant(method = "drawScreen", constant = @Constant(intValue = 110))
	private int moveWarning(int y) {
		return ModernGuis.areActive() && ((Object) this).getClass() == GuiConfirmOpenLink.class ? ConfirmLayout.getWarningY() : y;
	}
}
