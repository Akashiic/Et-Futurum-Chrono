package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.IPlayerMessage;
import net.minecraft.client.gui.ChatLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChatLine.class)
public class MixinChatLine implements IPlayerMessage {

	@Unique
	private boolean etfuturum$isFromPlayer;

	@Override
	public boolean etfuturum$isFromPlayer() {
		return etfuturum$isFromPlayer;
	}

	@Override
	public void etfuturum$setFromPlayer(boolean isFromPlayer) {
		etfuturum$isFromPlayer = isFromPlayer;
	}
}
