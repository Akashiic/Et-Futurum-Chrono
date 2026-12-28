package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.TitleLogo;
import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiMainMenu.class)
public class MixinGuiMainMenu extends GuiScreen {

	@Inject(method = "renderSkybox", at = @At("HEAD"), cancellable = true)
	private void drawPanorama(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			MenuBackground.drawPanorama(width, height);
			ci.cancel();
		}
	}

	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiMainMenu;drawGradientRect(IIIIII)V"))
	private void skipGradients(GuiMainMenu screen, int left, int top, int right, int bottom, int startColor, int endColor, Operation<Void> original) {
		if (!ModernGuis.areActive()) {
			original.call(screen, left, top, right, bottom, startColor, endColor);
		}
	}

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", shift = At.Shift.AFTER, remap = false, ordinal = 0))
	private void drawLogo(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			TitleLogo.draw(width);
		}
	}

	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiMainMenu;drawTexturedModalRect(IIIIII)V"))
	private void skipOldLogo(GuiMainMenu screen, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (!ModernGuis.areActive()) {
			original.call(screen, x, y, u, v, width, height);
		}
	}

	@ModifyConstant(method = "drawScreen", constant = @Constant(intValue = 90), require = 0)
	private int moveSplash(int x) {
		return ModernGuis.areActive() ? 123 : x;
	}

	@ModifyConstant(method = "drawScreen", constant = @Constant(floatValue = 70F), require = 0)
	private float raiseSplash(float y) {
		return ModernGuis.areActive() ? 69F : y;
	}

	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiMainMenu;drawCenteredString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V", ordinal = 0), require = 0)
	private void drawSplash(GuiMainMenu screen, FontRenderer font, String text, int x, int y, int color, Operation<Void> original) {
		if (!ModernOption.HIDE_SPLASH_TEXTS.isOn()) {
			original.call(screen, font, text, x, y, color);
		}
	}
}
