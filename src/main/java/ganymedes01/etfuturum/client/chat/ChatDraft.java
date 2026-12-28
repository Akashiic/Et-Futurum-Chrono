package ganymedes01.etfuturum.client.chat;

import org.apache.commons.lang3.StringUtils;

/**
 * What the player was writing in the chat when it was closed without sending it.
 */
public final class ChatDraft {

	private static final String COMMAND = "/";

	private static String draft;

	private ChatDraft() {
	}

	/**
	 * @param text What the chat was opened with. The draft of a message is not shown when the player wants to write a command.
	 * @return Null if there is no draft for that
	 */
	public static String find(String text) {
		if (draft == null || !text.isEmpty() && !text.equals(COMMAND)) {
			return null;
		}
		return text.isEmpty() || draft.startsWith(COMMAND) ? draft : null;
	}

	/**
	 * @param text Blank or null to have no draft
	 */
	public static void set(String text) {
		draft = StringUtils.isBlank(text) ? null : text;
	}
}
