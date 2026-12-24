package ganymedes01.etfuturum.gamerule;

import net.minecraft.world.World;

/**
 * If wandering traders appear near players.
 */
public class DoTraderSpawning {

	public static final String GAMERULE_NAME = "doTraderSpawning";
	private static final String DEFAULT_VALUE = "true";

	private DoTraderSpawning() {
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
