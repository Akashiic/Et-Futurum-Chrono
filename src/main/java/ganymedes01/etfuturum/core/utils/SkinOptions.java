package ganymedes01.etfuturum.core.utils;

import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Which layers of the skin a player hides, and the main hand. They are next to the option for the cape, in bits that 1.7.10 doesn't use.
 */
public final class SkinOptions {

	public static final int LEFT_HANDED = 1;
	/** The game takes care of this one */
	private static final int CAPE = 1 << 1;
	public static final int NO_JACKET = 1 << 2;
	public static final int NO_LEFT_SLEEVE = 1 << 3;
	public static final int NO_RIGHT_SLEEVE = 1 << 4;
	public static final int NO_LEFT_PANTS = 1 << 5;
	public static final int NO_RIGHT_PANTS = 1 << 6;
	public static final int NO_HAT = 1 << 7;

	private static final int WATCHER = 16;

	private SkinOptions() {
	}

	public static int get(EntityPlayer player) {
		return player.getDataWatcher().getWatchableObjectByte(WATCHER) & 0xFF & ~CAPE;
	}

	public static void set(EntityPlayer player, int options) {
		DataWatcher watcher = player.getDataWatcher();
		watcher.updateObject(WATCHER, (byte) (watcher.getWatchableObjectByte(WATCHER) & CAPE | options & ~CAPE));
	}

	/**
	 * After a death the client doesn't send them again.
	 */
	public static void copy(EntityPlayer from, EntityPlayer to) {
		to.getDataWatcher().updateObject(WATCHER, from.getDataWatcher().getWatchableObjectByte(WATCHER));
	}
}
