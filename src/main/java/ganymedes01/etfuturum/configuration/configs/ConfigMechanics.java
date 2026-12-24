package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.configuration.ConfigBase;

import java.io.File;

public class ConfigMechanics extends ConfigBase {

	public static boolean enableModernStrength;
	public static boolean enableSweepAttack;
	public static boolean enableVillagerJobs;
	public static boolean enableDragonPhases;
	public static boolean enableRaids;

	private static final String catCombat = "combat";
	private static final String catVillagers = "villagers";
	private static final String catDragon = "dragon";
	private static final String catRaids = "raids";

	public ConfigMechanics(File file) {
		super(file);
		setCategoryComment(catCombat, "How fights work in newer versions.");

		setCategoryComment(catVillagers, "How villagers work and trade in newer versions.");
		setCategoryComment(catDragon, "How the Ender dragon fights in newer versions.");
		setCategoryComment(catRaids, "Attacks of illagers on villages.");

		configCats.add(getCategory(catCombat));
		configCats.add(getCategory(catVillagers));
		configCats.add(getCategory(catDragon));
		configCats.add(getCategory(catRaids));
	}

	@Override
	protected void syncConfigOptions() {
		enableModernStrength = getBoolean("enableModernStrength", catCombat, true, "Strength adds 3 damage for each level and weakness takes 4 away, like in newer versions, instead of +130% and -0.5.");
		enableSweepAttack = getBoolean("enableSweepAttack", catCombat, true, "Swords also hit what stands next to the target, if the one who attacks stands on the ground, doesn't sprint and hasn't attacked for half a second. There is no attack cooldown otherwise.");
		enableVillagerJobs = getBoolean("enableVillagerJobs", catVillagers, true, "Villagers have the 13 jobs, 5 levels, trades and prices of newer versions, take a job from a block like a lectern, work there to restock, and remember what players did. Trades that villagers already have are kept, and so are the villagers with professions from other mods.");
		enableDragonPhases = getBoolean("enableDragonPhases", catDragon, true, "The Ender dragon circles around the middle of the End, shoots fireballs at players (if enableDragonFireball in entities.cfg is on), lands there to breathe, takes off and flies back there to die, like in newer versions. The exit portal is there from the start, but inactive. Only in the End, and only for dragons that aren't from other mods.");
		enableRaids = getBoolean("enableRaids", catRaids, true, "A player with Bad Omen who comes to a village starts a raid after 30 seconds. Illagers, ravagers and witches attack in waves until all of them or all villagers are dead. Who has fought gets Hero of the Village, which makes trades cheaper and lets villagers give presents. Which of them come depends on what is enabled in entities.cfg, it needs pillagers or vindicators. Every world has a game rule \"raids\" too.");
	}
}
