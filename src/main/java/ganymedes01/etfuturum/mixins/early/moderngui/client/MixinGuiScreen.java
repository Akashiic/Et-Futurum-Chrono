package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreen.class)
public class MixinGuiScreen {

	@Shadow
	public Minecraft mc;
	@Shadow
	public int width;
	@Shadow
	public int height;

	@Inject(method = "drawWorldBackground", at = @At("HEAD"), cancellable = true)
	private void drawMenuInWorld(int tint, CallbackInfo ci) {
		if (mc.theWorld != null && ModernGuis.isMenu((GuiScreen) (Object) this)) {
			MenuBackground.draw(width, height);
			ci.cancel();
		}
	}

	/** Tooltips that don't fit in the right side go this much to the left. */
	@ModifyConstant(method = "drawHoveringText", constant = @Constant(intValue = 28), remap = false, require = 0)
	private int getTooltipMove(int move) {
		return ModernGuis.areActive() ? 24 : move;
	}

	/** The space below tooltips. */
	@ModifyConstant(method = "drawHoveringText", constant = @Constant(intValue = 6), remap = false, require = 0)
	private int getTooltipMargin(int margin) {
		return ModernGuis.areActive() ? 3 : margin;
	}

	/** The space below the first line. */
	@ModifyConstant(method = "drawHoveringText", constant = @Constant(intValue = 2, ordinal = 0), remap = false, require = 0)
	private int getTooltipSpace(int space) {
		return WidgetTooltip.isPlain() ? 0 : space;
	}

	@WrapOperation(method = "drawHoveringText", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I", remap = true), remap = false, require = 0)
	private int drawTooltipLine(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		return original.call(font, text, x, WidgetTooltip.moveLine(y), color);
	}

	@Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
	private void drawMenu(int tint, CallbackInfo ci) {
		if (ModernGuis.isMenu((GuiScreen) (Object) this)) {
			MenuBackground.draw(width, height);
			ci.cancel();
		}
	}
}
