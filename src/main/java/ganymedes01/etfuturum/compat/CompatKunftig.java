package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.core.utils.Logger;

/**
 * Kunftig had the first person hand of newer versions before this mod. With both, everything would be moved twice.
 */
public final class CompatKunftig {

	private CompatKunftig() {
	}

	/**
	 * To be called when Kunftig has read its config. That file stays as it is.
	 */
	public static void disableHand() {
		try {
			Class.forName("com.akashic.kunftig.KunftigConfig").getField("firstPersonHand").setBoolean(null, false);
		} catch (ClassNotFoundException | NoSuchFieldException e) {
			//Not installed, or a version without the hand
		} catch (IllegalAccessException e) {
			Logger.error("Could not turn off the first person hand of Kunftig, items will be at the wrong place: " + e);
		}
	}
}
