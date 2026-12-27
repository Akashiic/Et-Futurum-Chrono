package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiSlot.class)
public abstract class MixinGuiSlot {

	@Shadow
	@Final
	private Minecraft mc;
	@Shadow
	public int width;
	@Shadow
	public int top;
	@Shadow
	public int bottom;
	@Shadow
	public int left;
	@Shadow
	private float amountScrolled;

	@Unique
	private boolean etfuturum$isModern;

	@Shadow
	protected abstract int getContentHeight();

	/**
	 * MCP name: {@code getMaxScroll}
	 */
	@Shadow
	public abstract int func_148135_f();

	/**
	 * MCP name: {@code drawDecorations}
	 */
	@Shadow
	protected abstract void func_148142_b(int mouseX, int mouseY);

	@Shadow
	protected abstract int getScrollBarX();

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSlot;drawBackground()V", shift = At.Shift.AFTER))
	private void drawMenu(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		GuiScreen screen = mc.currentScreen;
		etfuturum$isModern = ModernGuis.isMenu(screen);
		if (etfuturum$isModern) {
			MenuBackground.draw(screen.width, screen.height);
		}
	}

	@Inject(method = "drawContainerBackground", at = @At("HEAD"), cancellable = true, remap = false)
	private void drawList(Tessellator tessellator, CallbackInfo ci) {
		if (etfuturum$isModern) {
			MenuBackground.drawList(left, top, width, bottom - top, (int) amountScrolled);
			ci.cancel();
		}
	}

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSlot;drawContainerBackground(Lnet/minecraft/client/renderer/Tessellator;)V", shift = At.Shift.AFTER, remap = false))
	private void startClipping(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (etfuturum$isModern) {
			MenuBackground.startClipping(left, top, width, bottom - top, mc.currentScreen.height);
		}
	}

	/**
	 * The entries were cut at the borders of the list, so there is no need to cover the ones that go out of it.
	 */
	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSlot;overlayBackground(IIII)V", ordinal = 0), cancellable = true)
	private void finishList(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (!etfuturum$isModern) {
			return;
		}
		MenuBackground.stopClipping();
		MenuBackground.drawListSeparators(left, top, width, bottom);
		int maxScroll = func_148135_f();
		if (maxScroll > 0) {
			int height = bottom - top;
			int scrollerHeight = Math.min(Math.max(height * height / getContentHeight(), 32), height - 8);
			int scrollerY = Math.max((int) amountScrolled * (height - scrollerHeight) / maxScroll + top, top);
			MenuBackground.drawScrollbar(getScrollBarX(), top, height, scrollerY, scrollerHeight);
		}
		func_148142_b(mouseX, mouseY);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		ci.cancel();
	}
}
