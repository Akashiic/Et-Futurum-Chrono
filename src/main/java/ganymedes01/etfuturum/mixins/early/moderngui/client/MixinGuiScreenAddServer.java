package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenAddServer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A new server doesn't need a name, which is then the one that is shown where it is written.
 */
@Mixin(GuiScreenAddServer.class)
public class MixinGuiScreenAddServer extends GuiScreen {

	@Shadow
	@Final
	private GuiScreen field_146310_a;
	@Shadow
	@Final
	private ServerData field_146311_h;
	/** The address */
	@Shadow
	private GuiTextField field_146308_f;
	/** The name */
	@Shadow
	private GuiTextField field_146309_g;

	@Unique
	private boolean etfuturum$isNew;
	@Unique
	private boolean etfuturum$isOpen;

	@Inject(method = "initGui", at = @At("TAIL"))
	private void etfuturum$replaceFields(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		String defaultName = I18n.format("selectServer.defaultName");
		if (!etfuturum$isOpen) {
			etfuturum$isOpen = true;
			etfuturum$isNew = field_146311_h.serverIP.isEmpty();
		}
		ModernTextField name = new ModernTextField(fontRendererObj, width / 2 - 100, 66, 200, 20).setHint(defaultName);
		String text = field_146309_g.getText();
		name.setText(etfuturum$isNew && text.equals(defaultName) ? "" : text);
		name.setFocused(true);
		field_146309_g = name;
		ModernTextField address = new ModernTextField(fontRendererObj, width / 2 - 100, 106, 200, 20);
		address.setMaxStringLength(128);
		address.setText(field_146308_f.getText());
		field_146308_f = address;
		etfuturum$update();
	}

	@Unique
	private void etfuturum$update() {
		String address = field_146308_f.getText();
		((GuiButton) buttonList.get(0)).enabled = !address.isEmpty() && address.split(":").length > 0;
	}

	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void etfuturum$goBack(char character, int key, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		if (key == Keyboard.KEY_ESCAPE) {
			field_146310_a.confirmClicked(false, 0);
			ci.cancel();
		}
	}

	@Inject(method = "keyTyped", at = @At("TAIL"))
	private void etfuturum$allowEmptyName(char character, int key, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			etfuturum$update();
		}
	}

	@Inject(method = "actionPerformed", at = @At("HEAD"))
	private void etfuturum$giveName(GuiButton button, CallbackInfo ci) {
		if (button.id == 0 && button.enabled && ModernGuis.areActive() && field_146309_g.getText().isEmpty()) {
			field_146309_g.setText(I18n.format("selectServer.defaultName"));
		}
	}

	@Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
	private void etfuturum$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		ci.cancel();
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format(etfuturum$isNew ? "manageServer.add.title" : "manageServer.edit.title"), width / 2, 17, 0xFFFFFF);
		drawString(fontRendererObj, I18n.format("addServer.enterName"), width / 2 - 99, 53, 0xA0A0A0);
		drawString(fontRendererObj, I18n.format("addServer.enterIp"), width / 2 - 99, 94, 0xA0A0A0);
		field_146309_g.drawTextBox();
		field_146308_f.drawTextBox();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
