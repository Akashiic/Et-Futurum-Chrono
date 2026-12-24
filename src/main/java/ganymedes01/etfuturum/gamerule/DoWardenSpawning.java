package ganymedes01.etfuturum.gamerule;

import net.minecraft.world.World;

/**
 * If sculk shriekers warn players and summon wardens.
 */
public class DoWardenSpawning {

	public static final String GAMERULE_NAME = "doWardenSpawning";
	private static final String DEFAULT_VALUE = "true";

	private DoWardenSpawning() {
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
