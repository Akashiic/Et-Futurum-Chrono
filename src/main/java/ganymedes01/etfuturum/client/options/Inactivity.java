package ganymedes01.etfuturum.client.options;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;

/**
 * Draws less often while nobody plays.
 */
public final class Inactivity {

	private static final long AFK_TIME = 60000L;
	private static final long LONG_AFK_TIME = 600000L;
	private static final int AFK_LIMIT = 30;
	private static final int LONG_AFK_LIMIT = 10;
	private static final int MENU_LIMIT = 60;

	private static long lastInput = Minecraft.getSystemTime();

	private Inactivity() {
	}

	public static void onInput() {
		lastInput = Minecraft.getSystemTime();
	}

	/**
	 * @param limit What the player has chosen
	 */
	public static int getFrameLimit(int limit) {
		if (!Display.isVisible()) {
			return LONG_AFK_LIMIT;
		}
		if (ModernOption.REDUCE_FPS.isOn()) {
			long time = Minecraft.getSystemTime() - lastInput;
			if (time > LONG_AFK_TIME) {
				return LONG_AFK_LIMIT;
			}
			if (time > AFK_TIME) {
				return Math.min(limit, AFK_LIMIT);
			}
		}
		Minecraft mc = Minecraft.getMinecraft();
		return mc.theWorld == null && mc.currentScreen != null ? MENU_LIMIT : limit;
	}
}
