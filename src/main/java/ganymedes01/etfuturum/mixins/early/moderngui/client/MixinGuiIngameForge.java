package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GuiIngameForge.class, remap = false)
public class MixinGuiIngameForge {

	/**
	 * The frame of the selected slot is one pixel higher, so that it goes around the slot.
	 */
	@WrapOperation(method = "renderHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/GuiIngameForge;drawTexturedModalRect(IIIIII)V", ordinal = 1, remap = true), require = 0)
	private void drawWholeSelection(GuiIngameForge gui, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		original.call(gui, x, y, u, v, width, ModernGuis.areActive() && height == 22 ? 23 : height);
	}
}
