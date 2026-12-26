package ganymedes01.etfuturum.gamerule;

import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/**
 * Game rules of newer versions that only change what 1.7.10 already does.
 */
public enum ModernGameRule {

	DROWNING_DAMAGE("drowningDamage", "true"),
	FALL_DAMAGE("fallDamage", "true"),
	FIRE_DAMAGE("fireDamage", "true"),
	FREEZE_DAMAGE("freezeDamage", "true"),
	PVP("pvp", "true"),
	IMMEDIATE_RESPAWN("doImmediateRespawn", "false"),
	SHOW_DEATH_MESSAGES("showDeathMessages", "true"),
	SEND_COMMAND_FEEDBACK("sendCommandFeedback", "true"),
	SPAWN_MONSTERS("spawnMonsters", "true"),
	SPAWNER_BLOCKS("spawnerBlocksEnabled", "true"),
	ENTITY_CRAMMING("maxEntityCramming", "24"),
	NETHER_PORTALS("allowEnteringNetherUsingPortals", "true"),
	TNT_EXPLODES("tntExplodes", "true"),
	TNT_DROP_DECAY("tntExplosionDropDecay", "false"),
	MOB_DROP_DECAY("mobExplosionDropDecay", "true"),
	BLOCK_DROP_DECAY("blockExplosionDropDecay", "true"),
	VINES_SPREAD("doVinesSpread", "true"),
	WATER_SOURCES("waterSourceConversion", "true"),
	LAVA_SOURCES("lavaSourceConversion", "false"),
	SNOW_HEIGHT("snowAccumulationHeight", "1"),
	UNIVERSAL_ANGER("universalAnger", "false"),
	FORGIVE_DEAD_PLAYERS("forgiveDeadPlayers", "true");

	public final String ruleName;
	private final String defaultValue;

	ModernGameRule(String ruleName, String defaultValue) {
		this.ruleName = ruleName;
		this.defaultValue = defaultValue;
	}

	public static void registerAll(World world) {
		GameRules rules = world.getGameRules();
		for (ModernGameRule rule : values()) {
			if (!rules.hasRule(rule.ruleName)) {
				rules.addGameRule(rule.ruleName, rule.defaultValue);
			}
		}
	}

	public boolean isEnabled(World world) {
		GameRules rules = world.getGameRules();
		return rules.hasRule(ruleName) ? rules.getGameRuleBooleanValue(ruleName) : Boolean.parseBoolean(defaultValue);
	}

	/**
	 * @return The default if the value isn't a number
	 */
	public int getNumber(World world) {
		try {
			return Integer.parseInt(world.getGameRules().getGameRuleStringValue(ruleName));
		} catch (NumberFormatException e) {
			return Integer.parseInt(defaultValue);
		}
	}
}
