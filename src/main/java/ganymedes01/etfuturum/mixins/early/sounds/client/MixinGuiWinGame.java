package ganymedes01.etfuturum.mixins.early.sounds.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiWinGame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiWinGame.class)
public class MixinGuiWinGame extends GuiScreen {

	/**
	 * The game is paused in singleplayer, and then neither the music nor the sounds are updated.
	 */
	@Inject(method = "updateScreen", at = @At("HEAD"))
	private void playMusic(CallbackInfo ci) {
		if (mc.isGamePaused()) {
			mc.mcMusicTicker.update();
			mc.getSoundHandler().update();
		}
	}
}
