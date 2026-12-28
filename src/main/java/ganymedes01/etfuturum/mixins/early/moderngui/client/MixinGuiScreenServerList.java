package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenServerList;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreenServerList.class)
public class MixinGuiScreenServerList extends GuiScreen {

	@Shadow
	@Final
	private GuiScreen field_146303_a;
	@Shadow
	private GuiTextField field_146302_g;

	@Inject(method = "initGui", at = @At("TAIL"))
	private void etfuturum$replaceField(CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			ModernTextField address = new ModernTextField(fontRendererObj, width / 2 - 100, 116, 200, 20);
			address.setMaxStringLength(128);
			address.setText(field_146302_g.getText());
			address.setFocused(true);
			field_146302_g = address;
		}
	}

	/**
	 * Of the text above the field, which is the only one that is not in the middle.
	 */
	@ModifyExpressionValue(method = "drawScreen", at = @At(value = "CONSTANT", args = "intValue=100", ordinal = 0))
	private int etfuturum$moveLabel(int distance) {
		return ModernGuis.areActive() ? 99 : distance;
	}

	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void etfuturum$goBack(char character, int key, CallbackInfo ci) {
		if (key == Keyboard.KEY_ESCAPE && ModernGuis.areActive()) {
			field_146303_a.confirmClicked(false, 0);
			ci.cancel();
		}
	}
}
