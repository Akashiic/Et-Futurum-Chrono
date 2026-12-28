package ganymedes01.etfuturum.advancement;

import java.util.Locale;

/**
 * What kind of advancement it is. It decides the frame of the icon and the words of the messages.
 */
public enum AdvancementFrame {

	TASK, GOAL, CHALLENGE;

	/**
	 * @return As in the names of textures and translations
	 */
	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
