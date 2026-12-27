package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Locale;

@Mixin(GuiLanguage.class)
public abstract class MixinGuiLanguage extends GuiScreen {

	private static final String DRAW_TEXT = "Lnet/minecraft/client/gui/GuiLanguage;drawCenteredString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V";

	@Shadow
	protected GuiScreen field_146453_a;
	@Shadow
	@Final
	private LanguageManager field_146454_h;

	@Unique
	private GuiTextField etfuturum$search;
	@Unique
	private GuiSlot etfuturum$list;

	/**
	 * The class of the list can't be seen from here.
	 */
	@WrapOperation(method = "initGui", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiLanguage$List;registerScrollButtons(II)V"))
	private void keepList(@Coerce GuiSlot list, int up, int down, Operation<Void> original) {
		original.call(list, up, down);
		etfuturum$list = list;
	}

	@Inject(method = "initGui", at = @At("TAIL"))
	private void arrangeButtons(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			etfuturum$search = null;
			return;
		}
		for (Object object : buttonList) {
			GuiButton button = (GuiButton) object;
			button.xPosition = button.id == 100 ? width / 2 - 154 : width / 2 + 4;
			button.yPosition = height - 28;
		}
		String text = etfuturum$search == null ? "" : etfuturum$search.getText();
		etfuturum$search = new GuiTextField(fontRendererObj, width / 2 - 100, 17, 200, 15);
		etfuturum$search.setText(text);
		etfuturum$search.setFocused(true);
		etfuturum$list.func_148122_a(width, height, 36, height - 53);
		etfuturum$filter();
	}

	/**
	 * The first text is the title, and the second one is the warning.
	 */
	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = DRAW_TEXT))
	private void moveTexts(GuiLanguage screen, FontRenderer font, String text, int x, int y, int color, Operation<Void> original) {
		if (!ModernGuis.areActive()) {
			original.call(screen, font, text, x, y, color);
		} else if (y == 16) {
			original.call(screen, font, I18n.format("options.language.title"), x, 4, color);
		} else {
			original.call(screen, font, text, x, height - 45, 0xBABABA);
		}
	}

	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void drawSearch(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (etfuturum$search != null) {
			etfuturum$search.drawTextBox();
			if (etfuturum$search.getText().isEmpty()) {
				String hint = EnumChatFormatting.ITALIC + I18n.format("gui.language.search");
				fontRendererObj.drawStringWithShadow(hint, width / 2 - 96, 21, 0x808080);
			}
		}
	}

	@Unique
	private void etfuturum$filter() {
		List<String> codes = ((GuiLanguageListAccessor) etfuturum$list).etfuturum$getCodes();
		codes.clear();
		String text = etfuturum$search.getText().toLowerCase(Locale.ROOT);
		for (Object object : field_146454_h.getLanguages()) {
			Language language = (Language) object;
			if (language.toString().toLowerCase(Locale.ROOT).contains(text)) {
				codes.add(language.getLanguageCode());
			}
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (etfuturum$search != null && keyCode != Keyboard.KEY_ESCAPE) {
			if (etfuturum$search.textboxKeyTyped(typedChar, keyCode)) {
				etfuturum$filter();
			}
		} else if (etfuturum$search != null) {
			mc.displayGuiScreen(field_146453_a);
		} else {
			super.keyTyped(typedChar, keyCode);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		if (etfuturum$search != null) {
			etfuturum$search.mouseClicked(mouseX, mouseY, button);
		}
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (etfuturum$search != null) {
			etfuturum$search.updateCursorCounter();
		}
	}
}
