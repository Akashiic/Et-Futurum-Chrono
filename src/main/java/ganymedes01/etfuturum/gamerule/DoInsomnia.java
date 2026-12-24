package ganymedes01.etfuturum.gamerule;

import net.minecraft.world.World;

/**
 * If phantoms spawn above players who don't sleep.
 */
public class DoInsomnia {

	public static final String GAMERULE_NAME = "doInsomnia";
	private static final String DEFAULT_VALUE = "true";

	private DoInsomnia() {
	}

	public static void registerGamerule(World world) {
		if (!world.isRemote && !world.getGameRules().hasRule(GAMERULE_NAME)) {
			world.getGameRules().addGameRule(GAMERULE_NAME, DEFAULT_VALUE);
		}
	}

	public static boolean isEnabled(World world) {
		return world.getGameRules().getGameRuleBooleanValue(GAMERULE_NAME);
	}
}
