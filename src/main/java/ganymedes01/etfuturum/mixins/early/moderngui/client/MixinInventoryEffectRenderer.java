package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.gui.modern.EffectsPanel;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(InventoryEffectRenderer.class)
public abstract class MixinInventoryEffectRenderer extends GuiContainer {

	private MixinInventoryEffectRenderer(Container container) {
		super(container);
	}

	/**
	 * The effects are at the right side, so there is no need to make room for them at the left one.
	 */
	@ModifyExpressionValue(method = "initGui", at = @At(value = "INVOKE", target = "Ljava/util/Collection;isEmpty()Z", remap = false), require = 0)
	private boolean stayInTheMiddle(boolean hasNoEffects) {
		return hasNoEffects || ModernGuis.areActive();
	}

	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void drawEffects(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			List<String> tooltip = EffectsPanel.draw(mc, guiLeft + xSize, guiTop, width, mouseX, mouseY);
			if (tooltip != null) {
				func_146283_a(tooltip, mouseX, mouseY);
			}
		}
	}
}
