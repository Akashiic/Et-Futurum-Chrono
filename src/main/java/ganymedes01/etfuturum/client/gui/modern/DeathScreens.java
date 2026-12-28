package ganymedes01.etfuturum.client.gui.modern;

import com.google.gson.JsonParseException;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.IChatComponent;

/**
 * What the screen of the deaths and the one that confirms leaving it have in common.
 */
@SideOnly(Side.CLIENT)
public final class DeathScreens {

	public static final int TOP_COLOR = 0x60500000;
	public static final int BOTTOM_COLOR = 0xA0803030;

	/** Of the last death. It arrives before the client knows that the player died */
	private static volatile String cause = "";

	private DeathScreens() {
	}

	/**
	 * @param json Empty when it can't be known
	 */
	public static void setCause(String json) {
		String text = "";
		if (!json.isEmpty()) {
			try {
				IChatComponent component = IChatComponent.Serializer.func_150699_a(json);
				text = component == null ? "" : component.getFormattedText();
			} catch (JsonParseException e) {
				//Then there is no text, like when the server doesn't say it
			}
		}
		cause = text;
	}

	public static String getCause() {
		return cause;
	}
}
