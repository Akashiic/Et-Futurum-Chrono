package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionSlider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = {"net.minecraft.client.gui.GuiOptionSlider", "net.minecraft.client.gui.GuiScreenOptionsSounds$Button"})
public abstract class MixinGuiSliders extends GuiButton {

	private MixinGuiSliders() {
		super(0, 0, 0, null);
	}

	/**
	 * Draws the handle like a button that the mouse is over.
	 */
	@ModifyConstant(method = "mouseDragged", constant = @Constant(intValue = 66))
	private int highlightHandle(int v) {
		return ModernGuis.areActive() && field_146123_n ? 86 : v;
	}
}
