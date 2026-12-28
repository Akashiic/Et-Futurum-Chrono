package ganymedes01.etfuturum.client.gui.toast;

import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.Minecraft;

/**
 * A message in the corner of the screen.
 */
public interface Toast {

	int WIDTH = 160;
	int HEIGHT = 32;

	/**
	 * How long most of them stay, in milliseconds.
	 */
	static long getDisplayTime() {
		return (long) (5000 * ModernOption.NOTIFICATION_TIME.getFactor());
	}

	/**
	 * @param visibleTime How long it is completely on the screen, in milliseconds
	 */
	boolean isDone(long visibleTime);

	/**
	 * Its upper left corner is at 0, 0.
	 */
	void draw(Minecraft mc, long visibleTime);

	/**
	 * Called when it appears, after the sound that all have.
	 */
	default void onShown() {
	}
}
