package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMultiplayer;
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
	/** Whether the entries are in the middle when there is space for all of them */
	@Shadow
	private boolean field_148163_i;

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

	@Shadow
	public abstract int getListWidth();

	@Shadow
	protected abstract boolean isSelected(int index);

	/**
	 * Whether the rows can be selected, and not only the buttons inside of them.
	 */
	@Unique
	private boolean etfuturum$canSelect() {
		return etfuturum$isModern && mc.currentScreen instanceof GuiMultiplayer;
	}

	@ModifyExpressionValue(method = "drawSelectionBox", at = @At(value = "CONSTANT", args = "intValue=8421504"))
	private int modifyOutline(int color) {
		return etfuturum$canSelect() ? 0xFFFFFF : color;
	}

	@Inject(method = "drawSelectionBox", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiSlot;drawSlot(IIIILnet/minecraft/client/renderer/Tessellator;II)V"))
	private void drawHoveredOutline(int x, int listY, int mouseX, int mouseY, CallbackInfo ci, @Local(ordinal = 5) int index, @Local(ordinal = 6) int y, @Local(ordinal = 7) int height) {
		int listWidth = getListWidth();
		int outlineX = left + width / 2 - listWidth / 2;
		if (etfuturum$canSelect() && !isSelected(index) && mouseY >= top && mouseY < bottom
				&& mouseX >= outlineX && mouseX < outlineX + listWidth && mouseY >= y - 2 && mouseY < y + height + 2) {
			MenuList.drawOutline(outlineX, y - 2, listWidth, height + 4, false);
		}
	}

	/**
	 * Few entries stay at the top, instead of in the middle.
	 */
	@Inject(method = "drawScreen", at = @At("HEAD"))
	private void startAtTop(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.isMenu(mc.currentScreen)) {
			field_148163_i = false;
		}
	}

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
