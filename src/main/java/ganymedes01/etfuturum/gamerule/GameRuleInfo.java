package ganymedes01.etfuturum.gamerule;

import com.google.common.collect.ImmutableMap;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import net.minecraft.world.GameRules;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

/**
 * What the screens show about game rules. 1.7.10 only knows their names and values.
 */
public final class GameRuleInfo {

	private static final String CHAT = "chat";
	private static final String DROPS = "drops";
	private static final String MISC = "misc";
	private static final String MOBS = "mobs";
	private static final String PLAYER = "player";
	private static final String SPAWNING = "spawning";
	private static final String UPDATES = "updates";

	/** In the order of newer versions, which is the one of their new names */
	private static final Map<String, String> CATEGORIES = ImmutableMap.<String, String>builder()
			.put("commandBlockOutput", CHAT)
			.put("logAdminCommands", CHAT)
			.put(ModernGameRule.SEND_COMMAND_FEEDBACK.ruleName, CHAT)
			.put(ModernGameRule.SHOW_DEATH_MESSAGES.ruleName, CHAT)
			.put("doTileDrops", DROPS)
			.put(ModernGameRule.BLOCK_DROP_DECAY.ruleName, DROPS)
			.put("doMobLoot", DROPS)
			.put(ModernGameRule.MOB_DROP_DECAY.ruleName, DROPS)
			.put(ModernGameRule.TNT_DROP_DECAY.ruleName, DROPS)
			.put(ModernGameRule.NETHER_PORTALS.ruleName, MISC)
			.put(ModernGameRule.SPAWNER_BLOCKS.ruleName, MISC)
			.put(ModernGameRule.TNT_EXPLODES.ruleName, MISC)
			.put(ModernGameRule.FORGIVE_DEAD_PLAYERS.ruleName, MOBS)
			.put(ModernGameRule.ENTITY_CRAMMING.ruleName, MOBS)
			.put("mobGriefing", MOBS)
			.put(DoRaids.GAMERULE_NAME, MOBS)
			.put(ModernGameRule.UNIVERSAL_ANGER.ruleName, MOBS)
			.put(ModernGameRule.DROWNING_DAMAGE.ruleName, PLAYER)
			.put(ModernGameRule.FALL_DAMAGE.ruleName, PLAYER)
			.put(ModernGameRule.FIRE_DAMAGE.ruleName, PLAYER)
			.put(ModernGameRule.FREEZE_DAMAGE.ruleName, PLAYER)
			.put(ModernGameRule.IMMEDIATE_RESPAWN.ruleName, PLAYER)
			.put("keepInventory", PLAYER)
			.put("naturalRegeneration", PLAYER)
			.put(PlayersSleepingPercentage.GAMERULE_NAME, PLAYER)
			.put(ModernGameRule.PVP.ruleName, PLAYER)
			.put("doMobSpawning", SPAWNING)
			.put(ModernGameRule.SPAWN_MONSTERS.ruleName, SPAWNING)
			.put(DoPatrolSpawning.GAMERULE_NAME, SPAWNING)
			.put(DoInsomnia.GAMERULE_NAME, SPAWNING)
			.put(DoTraderSpawning.GAMERULE_NAME, SPAWNING)
			.put(DoWardenSpawning.GAMERULE_NAME, SPAWNING)
			.put("doDaylightCycle", UPDATES)
			.put(DoWeatherCycle.GAMERULE_NAME, UPDATES)
			.put("doFireTick", UPDATES)
			.put(ModernGameRule.LAVA_SOURCES.ruleName, UPDATES)
			.put(ModernGameRule.SNOW_HEIGHT.ruleName, UPDATES)
			.put(RandomTickSpeed.GAMERULE_NAME, UPDATES)
			.put(ModernGameRule.VINES_SPREAD.ruleName, UPDATES)
			.put(ModernGameRule.WATER_SOURCES.ruleName, UPDATES)
			.build();

	private GameRuleInfo() {
	}

	/**
	 * @return The end of its key in the language files
	 */
	public static String getCategory(String rule) {
		return CATEGORIES.getOrDefault(rule, MISC);
	}

	/**
	 * The rules of a new world and their values, in order. The ones of other mods are only known when they add them to the world.
	 */
	public static Map<String, String> getDefaults() {
		Map<String, String> defaults = new HashMap<>();
		GameRules rules = new GameRules();
		for (String rule : rules.getRules()) {
			defaults.put(rule, rules.getGameRuleStringValue(rule));
		}
		if (ConfigFunctions.enableModernGameRules) {
			for (ModernGameRule rule : ModernGameRule.values()) {
				defaults.put(rule.ruleName, rule.defaultValue);
			}
		}
		add(defaults, ConfigEntities.enablePhantoms, DoInsomnia.GAMERULE_NAME, DoInsomnia.DEFAULT_VALUE);
		add(defaults, ConfigMechanics.enableRaids, DoRaids.GAMERULE_NAME, DoRaids.DEFAULT_VALUE);
		add(defaults, ConfigMixins.enableDoWeatherCycle, DoWeatherCycle.GAMERULE_NAME, DoWeatherCycle.DEFAULT_VALUE);
		add(defaults, ConfigMixins.enablePlayersSleepingPecentageGamerule, PlayersSleepingPercentage.GAMERULE_NAME, PlayersSleepingPercentage.DEFAULT_VALUE);
		add(defaults, ConfigMixins.enableRandomTickSpeed, RandomTickSpeed.GAMERULE_NAME, RandomTickSpeed.DEFAULT_VALUE);
		Map<String, String> sorted = new LinkedHashMap<>();
		for (String rule : CATEGORIES.keySet()) {
			if (defaults.containsKey(rule)) {
				sorted.put(rule, defaults.get(rule));
			}
		}
		for (String rule : new TreeSet<>(defaults.keySet())) {
			sorted.putIfAbsent(rule, defaults.get(rule));
		}
		return sorted;
	}

	private static void add(Map<String, String> defaults, boolean isEnabled, String rule, String value) {
		if (isEnabled) {
			defaults.put(rule, value);
		}
	}

	/**
	 * Whether it is true or false. The other ones are numbers.
	 */
	public static boolean isBoolean(String defaultValue) {
		return "true".equals(defaultValue) || "false".equals(defaultValue);
	}
}
