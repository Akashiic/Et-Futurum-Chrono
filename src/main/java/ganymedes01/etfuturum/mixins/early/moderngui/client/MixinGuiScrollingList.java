package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import cpw.mods.fml.client.GuiScrollingList;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiScrollingList.class, remap = false)
public abstract class MixinGuiScrollingList {

	private static final String DRAW_GRADIENT = "Lcpw/mods/fml/client/GuiScrollingList;drawGradientRect(IIIIII)V";

	@Shadow
	@Final
	private Minecraft client;
	@Shadow
	@Final
	protected int listWidth;
	@Shadow
	@Final
	protected int top;
	@Shadow
	@Final
	protected int bottom;
	@Shadow
	@Final
	protected int left;
	@Shadow
	private float scrollDistance;

	@Unique
	private boolean etfuturum$isModern;

	@Shadow
	protected abstract int getContentHeight();

	@Shadow
	protected abstract void func_27257_b(int mouseX, int mouseY);

	/**
	 * What is drawn next is the old background, which is left out by not letting it change any color.
	 */
	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lcpw/mods/fml/client/GuiScrollingList;applyScrollLimits()V", shift = At.Shift.AFTER))
	private void drawList(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		GuiScreen screen = client.currentScreen;
		etfuturum$isModern = ModernGuis.isMenu(screen);
		if (etfuturum$isModern) {
			MenuBackground.draw(screen.width, screen.height);
			MenuBackground.drawList(left, top, listWidth, bottom - top, (int) scrollDistance);
			MenuBackground.startClipping(left, top, listWidth, bottom - top, screen.height);
			if (client.theWorld == null) {
				GL11.glColorMask(false, false, false, false);
			}
		}
	}

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()I", ordinal = 0, shift = At.Shift.AFTER, remap = true))
	private void showColorsAgain(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (etfuturum$isModern) {
			GL11.glColorMask(true, true, true, true);
		}
	}

	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = DRAW_GRADIENT))
	private void skipOldBackground(GuiScrollingList list, int left, int top, int right, int bottom, int startColor, int endColor, Operation<Void> original) {
		if (!etfuturum$isModern) {
			original.call(list, left, top, right, bottom, startColor, endColor);
		}
	}

	@Inject(method = "drawScreen", at = @At(value = "FIELD", target = "Lcpw/mods/fml/client/GuiScrollingList;client:Lnet/minecraft/client/Minecraft;", ordinal = 2), cancellable = true)
	private void finishList(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (!etfuturum$isModern) {
			return;
		}
		MenuBackground.stopClipping();
		MenuBackground.drawListSeparators(left, top, listWidth, bottom);
		int height = bottom - top;
		int maxScroll = getContentHeight() - (height - 4);
		if (maxScroll > 0) {
			int scrollerHeight = Math.min(Math.max(height * height / getContentHeight(), 32), height - 8);
			int scrollerY = Math.max((int) scrollDistance * (height - scrollerHeight) / maxScroll + top, top);
			MenuBackground.drawScrollbar(left + listWidth - 6, top, height, scrollerY, scrollerHeight);
		}
		func_27257_b(mouseX, mouseY);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		ci.cancel();
	}
}
