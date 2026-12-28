package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.chat.ChatQueue;
import ganymedes01.etfuturum.client.gui.editor.GuiCommandBlockEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient {

	@Shadow
	private Minecraft gameController;

	@Inject(method = "handleTabComplete", at = @At("TAIL"))
	private void receiveSuggestions(S3APacketTabComplete packet, CallbackInfo ci) {
		if (gameController.currentScreen instanceof GuiCommandBlockEditor editor) {
			editor.receiveSuggestions(packet.func_149630_c());
		}
	}

	@WrapOperation(method = "handleChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiNewChat;printChatMessage(Lnet/minecraft/util/IChatComponent;)V"), require = 0)
	private void waitForMessage(GuiNewChat chat, IChatComponent message, Operation<Void> original) {
		if (!ChatQueue.add(message)) {
			original.call(chat, message);
		}
	}
}
