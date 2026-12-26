package ganymedes01.etfuturum.compat.netherlicious;

/**
 * What happens to the content of Netherlicious when that mod is not installed any more.
 * This is read from the config before the game starts, so it must not use anything of the game.
 */
public enum MigrationMode {

	REFUSE, CONVERT, REMOVE;

	/**
	 * @return The mode with this name, or the one that can't lose anything if there is no such mode
	 */
	public static MigrationMode byName(String name) {
		for (MigrationMode mode : values()) {
			if (mode.name().equalsIgnoreCase(name.trim())) {
				return mode;
			}
		}
		return REFUSE;
	}
}
