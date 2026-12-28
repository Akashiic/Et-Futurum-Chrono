package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;

/**
 * Tells the mobs of the game and of this mod from those of other mods, whose behavior stays as it was.
 */
public final class ModernMobs {

	private static final String GAME = "net.minecraft.entity.";
	private static final String THIS_MOD = "ganymedes01.etfuturum.";

	private ModernMobs() {
	}

	/**
	 * @return If it is one of the game or of this mod, and not a subclass of another mod
	 */
	public static boolean isKnown(Entity mob) {
		String name = mob.getClass().getName();
		return name.startsWith(GAME) || name.startsWith(THIS_MOD);
	}
}
