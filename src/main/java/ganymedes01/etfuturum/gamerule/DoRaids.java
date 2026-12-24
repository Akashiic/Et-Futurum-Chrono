package ganymedes01.etfuturum.gamerule;

import net.minecraft.world.World;

/**
 * If raids can start. Those that are there end if it is turned off.
 */
public class DoRaids {

	public static final String GAMERULE_NAME = "raids";
	private static final String DEFAULT_VALUE = "true";

	private DoRaids() {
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
