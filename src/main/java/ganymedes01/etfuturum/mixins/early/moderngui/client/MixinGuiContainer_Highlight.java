package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Slots are lit behind their item too. The one of {@code drawScreen} is the only gradient in the screens of containers.
 */
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer_Highlight {

	@Shadow
	protected abstract boolean isMouseOverSlot(Slot slot, int mouseX, int mouseY);

	/**
	 * MCP name: {@code drawSlot}
	 */
	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;func_146977_a(Lnet/minecraft/inventory/Slot;)V"), require = 0)
	private void drawBehindItem(int mouseX, int mouseY, float partialTicks, CallbackInfo ci, @Local Slot slot) {
		if (ModernGuis.areActive() && slot.func_111238_b() && isMouseOverSlot(slot, mouseX, mouseY)) {
			etfuturum$draw("container/slot_highlight_back", slot.xDisplayPosition, slot.yDisplayPosition);
		}
	}

	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGradientRect(IIIIII)V"), require = 0)
	private void drawOverItem(GuiContainer screen, int left, int top, int right, int bottom, int startColor, int endColor, Operation<Void> original) {
		if (ModernGuis.areActive() && right - left == 16 && bottom - top == 16) {
			etfuturum$draw("container/slot_highlight_front", left, top);
		} else {
			original.call(screen, left, top, right, bottom, startColor, endColor);
		}
	}

	private static void etfuturum$draw(String sprite, int x, int y) {
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.draw(sprite, x - 4, y - 4, 24, 24);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_LIGHTING);
	}
}
