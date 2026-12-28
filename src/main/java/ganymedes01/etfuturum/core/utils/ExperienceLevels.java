package ganymedes01.etfuturum.core.utils;

import cpw.mods.fml.common.Loader;

/**
 * How much experience each level needs. In 1.7.10 all levels up to 15 need the same.
 */
public final class ExperienceLevels {

	/**
	 * They store the experience of players and have the numbers of 1.7.10 in their code. With others, storing experience and taking it out again would
	 * make more of it.
	 */
	private static final String[] MODS_WITH_OLD_LEVELS = {"OpenBlocks", "EnderIO"};

	private static Boolean isModern;

	private ExperienceLevels() {
	}

	public static boolean isModern() {
		if (isModern == null) {
			isModern = true;
			for (String mod : MODS_WITH_OLD_LEVELS) {
				if (Loader.isModLoaded(mod)) {
					isModern = false;
				}
			}
		}
		return isModern;
	}

	/**
	 * @return The experience between this level and the next one
	 */
	public static int getCost(int level) {
		if (level >= 30) {
			return 112 + (level - 30) * 9;
		}
		return level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
	}
}
