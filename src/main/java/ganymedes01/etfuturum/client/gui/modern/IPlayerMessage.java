package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

/**
 * Added to the lines of the chat to know if a player wrote them. The other ones have a line next to them.
 */
public interface IPlayerMessage {

	boolean etfuturum$isFromPlayer();

	void etfuturum$setFromPlayer(boolean isFromPlayer);

	static boolean isFromPlayer(IChatComponent message) {
		if (!(message instanceof ChatComponentTranslation translation)) {
			return false;
		}
		String key = translation.getKey();
		return key.equals("chat.type.text") || key.equals("chat.type.emote") || key.equals("chat.type.announcement") || key.startsWith("commands.message.display.");
	}
}
