package ganymedes01.etfuturum.mixins.early.worldthumbnail.client;

import ganymedes01.etfuturum.client.loading.ModernLoadingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S07PacketRespawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient_Loading {

	@Shadow
	private Minecraft gameController;

	@Inject(method = "handleJoinGame", at = @At("HEAD"))
	private void joinWithPanorama(S01PacketJoinGame packet, CallbackInfo ci) {
		ModernLoadingScreen.stopOpeningWorld();
		ModernLoadingScreen.resetBackground();
	}

	@Inject(method = "handleRespawn", at = @At("HEAD"))
	private void startChangingDimension(S07PacketRespawn packet, CallbackInfo ci) {
		ModernLoadingScreen.startChangingDimension(gameController.thePlayer.dimension, packet.func_149082_c(), gameController.thePlayer.getHealth() <= 0F);
	}

	@Inject(method = "handleRespawn", at = @At("RETURN"))
	private void stopChangingDimension(S07PacketRespawn packet, CallbackInfo ci) {
		ModernLoadingScreen.stopChangingDimension();
	}
}
