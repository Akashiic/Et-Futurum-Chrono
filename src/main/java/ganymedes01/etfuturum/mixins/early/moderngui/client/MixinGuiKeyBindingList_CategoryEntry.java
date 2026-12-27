package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.EnumChatFormatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.GuiKeyBindingList$CategoryEntry")
public class MixinGuiKeyBindingList_CategoryEntry {

	/** Name of the category */
	@Shadow
	@Final
	private String field_148285_b;

	@Inject(method = "drawEntry", at = @At("HEAD"), cancellable = true)
	private void drawModernEntry(int index, int x, int y, int listWidth, int height, Tessellator tessellator, int mouseX, int mouseY, boolean isHovered, CallbackInfo ci) {
		Minecraft mc = Minecraft.getMinecraft();
		if (ModernGuis.areActive() && mc.currentScreen != null) {
			FontRenderer font = mc.fontRenderer;
			String text = EnumChatFormatting.BOLD + "" + EnumChatFormatting.UNDERLINE + field_148285_b;
			font.drawStringWithShadow(text, mc.currentScreen.width / 2 - font.getStringWidth(text) / 2, y + height - 9, 0xFFFFFF);
			ci.cancel();
		}
	}
}
