package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.worlds.ServerMover;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Has the places of newer versions, and moves the servers.
 */
@Mixin(GuiMultiplayer.class)
public abstract class MixinGuiMultiplayer extends GuiScreen implements ServerMover {

	@Shadow
	private GuiScreen field_146798_g;
	@Shadow
	private ServerSelectionList field_146803_h;
	@Shadow
	private ServerList field_146804_i;

	/**
	 * MCP name: {@code selectServer}
	 */
	@Shadow
	public abstract void func_146790_a(int index);

	@Override
	public int etfuturum$countServers() {
		return field_146804_i.countServers();
	}

	@Override
	public void etfuturum$moveServer(int from, int to) {
		field_146804_i.swapServers(from, to);
		field_146803_h.func_148195_a(field_146804_i);
		func_146790_a(to);
	}

	@ModifyExpressionValue(method = "initGui", at = @At(value = "CONSTANT", args = "intValue=32"))
	private int etfuturum$modifyTop(int top) {
		return ModernGuis.areActive() ? 33 : top;
	}

	@ModifyExpressionValue(method = "initGui", at = @At(value = "CONSTANT", args = "intValue=64"))
	private int etfuturum$modifyBottom(int distance) {
		return ModernGuis.areActive() ? 60 : distance;
	}

	@ModifyExpressionValue(method = "drawScreen", at = @At(value = "CONSTANT", args = "intValue=20"))
	private int etfuturum$modifyTitle(int y) {
		return ModernGuis.areActive() ? 12 : y;
	}

	@Inject(method = "initGui", at = @At("TAIL"))
	private void etfuturum$arrange(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		int left = width / 2 - 154;
		for (Object object : buttonList) {
			GuiButton button = (GuiButton) object;
			switch (button.id) {
				case 1:
					etfuturum$place(button, left, height - 52, 100);
					break;
				case 4:
					etfuturum$place(button, left + 104, height - 52, 100);
					break;
				case 3:
					etfuturum$place(button, left + 208, height - 52, 100);
					break;
				case 7:
					etfuturum$place(button, left, height - 28, 74);
					break;
				case 2:
					etfuturum$place(button, left + 78, height - 28, 74);
					break;
				case 8:
					etfuturum$place(button, left + 156, height - 28, 74);
					break;
				case 0:
					etfuturum$place(button, left + 234, height - 28, 74);
					button.displayString = I18n.format("gui.back");
					break;
				default:
					break;
			}
		}
	}

	@Unique
	private static void etfuturum$place(GuiButton button, int x, int y, int width) {
		button.xPosition = x;
		button.yPosition = y;
		button.width = width;
	}

	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void etfuturum$goBack(char character, int key, CallbackInfo ci) {
		if (key == Keyboard.KEY_ESCAPE && ModernGuis.areActive()) {
			mc.displayGuiScreen(field_146798_g);
			ci.cancel();
		}
	}
}
