package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.KeyCategories;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.GuiKeyBindingList$KeyEntry")
public class MixinGuiKeyBindingList_KeyEntry {

	@Shadow
	@Final
	private KeyBinding field_148282_b;
	/** Name of the key binding */
	@Shadow
	@Final
	private String field_148283_c;
	@Shadow
	@Final
	private GuiButton btnChangeKeyBinding;
	@Shadow
	@Final
	private GuiButton btnReset;

	/**
	 * The name is on the left side and the buttons are on the right side. A key with more than one use has a yellow line beside it.
	 */
	@Inject(method = "drawEntry", at = @At("HEAD"), cancellable = true)
	private void drawModernEntry(int index, int x, int y, int listWidth, int height, Tessellator tessellator, int mouseX, int mouseY, boolean isHovered, CallbackInfo ci) {
		Minecraft mc = Minecraft.getMinecraft();
		GuiScreen screen = mc.currentScreen;
		if (!ModernGuis.areActive() || screen == null) {
			return;
		}
		int middle = screen.width / 2;
		btnReset.enabled = field_148282_b.getKeyCode() != field_148282_b.getKeyCodeDefault();
		etfuturum$draw(mc, btnReset, middle + 118, y - 2, mouseX, mouseY);

		boolean isShared = etfuturum$isShared(mc.gameSettings.keyBindings);
		String key = GameSettings.getKeyDisplayString(field_148282_b.getKeyCode());
		if (screen instanceof GuiControls && ((GuiControls) screen).buttonId == field_148282_b) {
			key = EnumChatFormatting.YELLOW + "> " + EnumChatFormatting.WHITE + EnumChatFormatting.UNDERLINE + key + EnumChatFormatting.YELLOW + " <";
		} else if (isShared) {
			key = EnumChatFormatting.YELLOW + "[ " + EnumChatFormatting.WHITE + key + EnumChatFormatting.YELLOW + " ]";
		}
		btnChangeKeyBinding.displayString = key;
		etfuturum$draw(mc, btnChangeKeyBinding, middle + 38, y - 2, mouseX, mouseY);
		mc.fontRenderer.drawStringWithShadow(field_148283_c, middle - 168, y + height / 2 - 4, 0xFFFFFF);
		if (isShared) {
			Gui.drawRect(middle + 32, y - 1, middle + 35, y + height, 0xFFFFFF00);
		}
		ci.cancel();
	}

	@Unique
	private static void etfuturum$draw(Minecraft mc, GuiButton button, int x, int y, int mouseX, int mouseY) {
		button.xPosition = x;
		button.yPosition = y;
		button.height = 20;
		button.drawButton(mc, mouseX, mouseY);
	}

	@Unique
	private boolean etfuturum$isShared(KeyBinding[] keyBindings) {
		if (field_148282_b.getKeyCode() == 0) {
			return false;
		}
		for (KeyBinding other : keyBindings) {
			if (other != field_148282_b && !KeyCategories.isHidden(other) && other.getKeyCode() == field_148282_b.getKeyCode()) {
				return true;
			}
		}
		return false;
	}
}
