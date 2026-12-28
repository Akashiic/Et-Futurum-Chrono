package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.CommandSuggestions;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.TextFields;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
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
public class MixinGuiChat extends GuiScreen {

	@Unique
	private static final int MAX_SUGGESTIONS = 10;
	@Unique
	private static final int SUGGESTION_BACKGROUND = 0xD0000000;

	@Shadow
	protected GuiTextField inputField;
	@Unique
	private CommandSuggestions etfuturum$suggestions;
	@Unique
	private String etfuturum$oldText;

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
			}
		}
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
		if (etfuturum$suggestions != null && etfuturum$suggestions.mouseClicked(mouseX, mouseY, button)) {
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
			TextFields.drawText(fontRendererObj, field, field.xPosition, field.yPosition, etfuturum$suggestions);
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
