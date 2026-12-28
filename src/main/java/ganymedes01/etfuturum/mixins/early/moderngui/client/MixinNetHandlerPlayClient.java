package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.editor.GuiCommandBlockEditor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S3APacketTabComplete;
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
}
