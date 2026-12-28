package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(targets = "net.minecraft.client.gui.inventory.GuiBeacon$Button")
public abstract class MixinGuiBeacon_Button extends GuiButton {

	@Shadow
	private boolean field_146142_r;

	private MixinGuiBeacon_Button(int id, int x, int y, String text) {
		super(id, x, y, text);
	}

	@WrapOperation(method = "drawButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiBeacon$Button;drawTexturedModalRect(IIIIII)V", ordinal = 0))
	private void drawBackground(@Coerce GuiButton button, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (ModernGuis.areActive()) {
			String state = !enabled ? "_disabled" : field_146142_r/*isSelected*/ ? "_selected" : field_146123_n/*isHovered*/ ? "_highlighted" : "";
			GuiSprites.draw("container/beacon/button" + state, x, y, width, height);
		} else {
			original.call(button, x, y, u, v, width, height);
		}
	}

	@WrapOperation(method = "drawButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiBeacon$Button;drawTexturedModalRect(IIIIII)V", ordinal = 1))
	private void drawIcon(@Coerce GuiButton button, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (ModernGuis.areActive() && id < 0) {
			GuiSprites.draw(id == -1 ? "container/beacon/confirm" : "container/beacon/cancel", x, y, width, height);
		} else {
			original.call(button, x, y, u, v, width, height);
		}
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}
}
