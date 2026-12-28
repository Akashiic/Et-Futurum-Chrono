package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.chat.ChatDraft;
import ganymedes01.etfuturum.client.chat.ChatQueue;
import ganymedes01.etfuturum.client.gui.modern.CommandSuggestions;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.TextFields;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shows a list of commands while the player writes one, instead of writing them in the chat.
 */
@Mixin(GuiChat.class)
public abstract class MixinGuiChat extends GuiScreen {

	@Unique
	private static final int MAX_SUGGESTIONS = 10;
	@Unique
	private static final int SUGGESTION_BACKGROUND = 0xD0000000;
	@Unique
	private static final String DRAFT_FORMAT = EnumChatFormatting.GRAY + "" + EnumChatFormatting.ITALIC;

	@Shadow
	protected GuiTextField inputField;
	@Shadow
	private String defaultInputFieldText;
	/** What the player didn't send before, while it was not changed. Otherwise null. */
	@Unique
	private String etfuturum$draft;
	@Unique
	private boolean etfuturum$isDone;
	@Unique
	private boolean etfuturum$isLeft;
	@Unique
	private CommandSuggestions etfuturum$suggestions;
	@Unique
	private String etfuturum$oldText;

	@Unique
	private boolean etfuturum$isDraft() {
		if (etfuturum$draft != null && !etfuturum$draft.equals(inputField.getText())) {
			etfuturum$draft = null;
		}
		return etfuturum$draft != null;
	}

	/**
	 * The one that is shown in beds is always closed by the game.
	 */
	@Unique
	private boolean etfuturum$hasDrafts() {
		Class<?> type = getClass();
		return type == GuiChat.class && ModernGuis.areActive();
	}

	@Inject(method = "initGui", at = @At("HEAD"))
	private void restoreText(CallbackInfo ci) {
		etfuturum$isDone = false;
		etfuturum$isLeft = false;
		if (!ModernGuis.areActive()) {
			return;
		}
		if (inputField != null) {
			//The size of the window changed, or the player comes back from another screen
			defaultInputFieldText = inputField.getText();
		} else if (etfuturum$hasDrafts()) {
			etfuturum$draft = ChatDraft.find(defaultInputFieldText);
			if (etfuturum$draft != null) {
				defaultInputFieldText = etfuturum$draft;
			}
		}
	}

	@Inject(method = "onGuiClosed", at = @At("TAIL"))
	private void saveDraft(CallbackInfo ci) {
		if (!etfuturum$hasDrafts() || inputField == null) {
			return;
		}
		if (etfuturum$isDone || etfuturum$isLeft && !ModernOption.SAVE_UNSENT_CHATS.isOn()) {
			ChatDraft.set(null);
		} else {
			ChatDraft.set(inputField.getText());
		}
	}

	@ModifyExpressionValue(method = "drawScreen", at = @At(value = "CONSTANT", args = "intValue=-2147483648"), require = 0)
	private int getBackground(int color) {
		return ModernGuis.areActive() ? TextBackground.getColor(color) : color;
	}

	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void drawQueueTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ChatQueue.isAt(mouseX, mouseY, height)) {
			WidgetTooltip.setPlain(true);
			drawHoveringText(fontRendererObj.listFormattedStringToWidth(I18n.format("chat.queue.tooltip"), Math.max(width / 2, 200)), mouseX, mouseY, fontRendererObj);
			WidgetTooltip.setPlain(false);
		}
	}

	@Inject(method = "initGui", at = @At("TAIL"))
	private void createSuggestions(CallbackInfo ci) {
		etfuturum$suggestions = ModernGuis.areActive() && mc.getNetHandler() != null ? new CommandSuggestions(fontRendererObj, inputField, false, MAX_SUGGESTIONS, SUGGESTION_BACKGROUND, height) : null;
	}

	@Inject(method = "updateScreen", at = @At("TAIL"))
	private void updateSuggestions(CallbackInfo ci) {
		if (etfuturum$suggestions != null) {
			etfuturum$suggestions.tick();
		}
	}

	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void useSuggestion(char character, int key, CallbackInfo ci) {
		if (etfuturum$suggestions != null) {
			etfuturum$oldText = inputField.getText();
			if (etfuturum$suggestions.keyTyped(key)) {
				ci.cancel();
				return;
			}
			if (key == Keyboard.KEY_BACK && etfuturum$isDraft()) {
				inputField.setText("");
				etfuturum$suggestions.update();
				ci.cancel();
				return;
			}
		}
		etfuturum$isLeft = key == Keyboard.KEY_ESCAPE;
		etfuturum$isDone = key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER;
	}

	@Inject(method = "keyTyped", at = @At("TAIL"))
	private void findSuggestions(char character, int key, CallbackInfo ci) {
		if (etfuturum$suggestions != null && !inputField.getText().equals(etfuturum$oldText)) {
			etfuturum$suggestions.setAllowed(key != Keyboard.KEY_UP && key != Keyboard.KEY_DOWN);
			etfuturum$suggestions.update();
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void clickSuggestion(int mouseX, int mouseY, int button, CallbackInfo ci) {
		if (etfuturum$suggestions != null && etfuturum$suggestions.mouseClicked(mouseX, mouseY, button) || button == 0 && ChatQueue.press(mouseX, mouseY, height)) {
			ci.cancel();
		}
	}

	@Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
	private void scrollSuggestions(CallbackInfo ci) {
		if (etfuturum$suggestions != null && Mouse.getEventDWheel() != 0 && etfuturum$suggestions.mouseScrolled(Mouse.getEventDWheel())) {
			ci.cancel();
		}
	}

	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiTextField;drawTextBox()V"))
	private void drawSuggestions(GuiTextField field, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (etfuturum$suggestions == null) {
			original.call(field);
		} else {
			TextFields.drawText(fontRendererObj, field, field.xPosition, field.yPosition, etfuturum$suggestions, etfuturum$isDraft() ? DRAFT_FORMAT : "");
			etfuturum$suggestions.draw(mouseX, mouseY);
		}
	}

	@Inject(method = "func_146406_a", at = @At("HEAD"), cancellable = true)
	private void receiveSuggestions(String[] answer, CallbackInfo ci) {
		if (etfuturum$suggestions != null && etfuturum$suggestions.receive(answer)) {
			ci.cancel();
		}
	}
}
