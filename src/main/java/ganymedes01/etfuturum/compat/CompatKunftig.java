package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.core.utils.Logger;

/**
 * Kunftig had the first person hand and camera of newer versions before this mod. With both, everything would be moved twice.
 */
public final class CompatKunftig {

	private CompatKunftig() {
	}

	/**
	 * To be called when Kunftig has read its config. That file stays as it is.
	 */
	public static void disableHand() {
		disable("firstPersonHand");
	}

	public static void disableCamera() {
		disable("firstPersonCamera");
	}

	private static void disable(String option) {
		try {
			Class.forName("com.akashic.kunftig.KunftigConfig").getField(option).setBoolean(null, false);
		} catch (ClassNotFoundException | NoSuchFieldException e) {
			//Not installed, or a version without it
		} catch (IllegalAccessException e) {
			Logger.error("Could not turn off " + option + " of Kunftig, the first person view will be wrong: " + e);
		}
	}
}
