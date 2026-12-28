package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.combat.AttackIndicatorPosition;
import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ConfigMechanics extends ConfigBase {

	public static boolean enableModernStrength;
	public static boolean enableSweepAttack;
	public static boolean enableAttackCooldown;
	public static boolean enableModernThorns;
	public static boolean enableModernDifficultyDamage;
	public static boolean enableModernWeaponDamage;
	public static AttackIndicatorPosition attackIndicator = AttackIndicatorPosition.CROSSHAIR;
	public static boolean enableVillagerJobs;
	public static boolean enableVillagerRoutine;
	public static boolean enableDragonPhases;
	public static boolean enableDragonFight;
	public static boolean showCreditsOnce;
	public static boolean enableRaids;
	public static boolean enableModernPortals;
	public static boolean keepOldPortalPairs;
	public static boolean portalsTakeRiders;

	public static boolean enableOffhand;
	public static boolean backhandCompat;
	/** Names of items. */
	public static Set<String> offhandDisabledWith = Collections.emptySet();

	private static final String catCombat = "combat";
	private static final String catClient = "client";
	private static final String catVillagers = "villagers";
	private static final String catDragon = "dragon";
	private static final String catRaids = "raids";
	private static final String catPortals = "portals";
	private static final String catOffhand = "offhand";

	public ConfigMechanics(File file) {
		super(file);
		setCategoryComment(catCombat, "How fights work in newer versions.");
		setCategoryComment(catClient, "Client-side settings.");
		setCategoryComment(catVillagers, "How villagers work and trade in newer versions.");
		setCategoryComment(catDragon, "How the Ender dragon fights in newer versions.");
		setCategoryComment(catRaids, "Attacks of illagers on villages.");
		setCategoryComment(catPortals, "How Nether portals work in newer versions.");

		setCategoryComment(catOffhand, "The second hand of newer versions.");

		configCats.add(getCategory(catCombat));
		configCats.add(getCategory(catClient));
		configCats.add(getCategory(catVillagers));
		configCats.add(getCategory(catDragon));
		configCats.add(getCategory(catRaids));
		configCats.add(getCategory(catPortals));
		configCats.add(getCategory(catOffhand));
	}

	private Property getAttackIndicator() {
		Property property = get(catClient, "attackIndicator", AttackIndicatorPosition.CROSSHAIR.name());
		property.comment = "Where to show how far the attack has recharged: OFF, CROSSHAIR or HOTBAR. It is in the video settings too. [default: CROSSHAIR]";
		property.setValidValues(AttackIndicatorPosition.getNames());
		return property;
	}

	public static void setAttackIndicator(AttackIndicatorPosition position) {
		attackIndicator = position;
		((ConfigMechanics) MECHANICS).getAttackIndicator().set(position.name());
		MECHANICS.save();
	}

	@Override
	protected void syncConfigOptions() {
		enableModernStrength = getBoolean("enableModernStrength", catCombat, true, "Strength adds 3 damage for each level and weakness takes 4 away, like in newer versions, instead of +130% and -0.5.");
		enableSweepAttack = getBoolean("enableSweepAttack", catCombat, true, "Swords also hit what stands next to the target, if the one who attacks stands on the ground, doesn't sprint and the attack has recharged. Without enableAttackCooldown, that takes half a second.");
		enableAttackCooldown = getBoolean("enableAttackCooldown", catCombat, true, "An attack that comes before the last one has recharged does less damage, down to 20%, and can't be critical, sweep, or knock back because of sprinting. How long that takes depends on the weapon, an item can have its own attack speed as a \"generic.attackSpeed\" attribute modifier. The server decides about it, clients only show it if the server has it.");
		enableModernThorns = getBoolean("enableModernThorns", catCombat, true, "Thorns does up to 5 damage instead of 4, and the armor only wears off when it does.");
		enableModernDifficultyDamage = getBoolean("enableModernDifficultyDamage", catCombat, true, "What mobs shoot and throw at players, like the arrows of skeletons, does less damage on easy and 50% more on hard, like their other attacks. The easy difficulty doesn't make weak hits stronger anymore.");
		enableModernWeaponDamage = getBoolean("enableModernWeaponDamage", catCombat, true, "The swords, axes, pickaxes and shovels of the game and of this mod do the damage of newer versions, for example 6 instead of 7 for an iron sword and 9 instead of 6 for an iron axe. Sharpness adds 1 and then 0.5 for each further level, instead of 1.25 for each. Those of other mods are not changed. The server decides about it.");
		attackIndicator = AttackIndicatorPosition.byName(getAttackIndicator().getString());
		enableVillagerJobs = getBoolean("enableVillagerJobs", catVillagers, true, "Villagers have the 13 jobs, 5 levels, trades and prices of newer versions, take a job from a block like a lectern, work there to restock, and remember what players did. Trades that villagers already have are kept, and so are the villagers with professions from other mods.");
		enableVillagerRoutine = getBoolean("enableVillagerRoutine", catVillagers, true, "Villagers live like in newer versions: they work, meet at a bell and sleep in beds, farmers harvest, plant and share food, they have children if they have enough food and a free bed, and they hide when a bell rings or during a raid. A village is where they use beds, bells and blocks to work at, instead of where doors are, also for iron golems, cats, wandering traders and sieges. Needs enableVillagerJobs.") && enableVillagerJobs;
		enableDragonPhases = getBoolean("enableDragonPhases", catDragon, true, "The Ender dragon circles around the middle of the End, shoots fireballs at players (if enableDragonFireball in entities.cfg is on), lands there to breathe, takes off and flies back there to die, like in newer versions. The exit portal is there from the start, but inactive. Only in the End, and only for dragons that aren't from other mods.");
		enableDragonFight = getBoolean("enableDragonFight", catDragon, true, "The End remembers the fight against the Ender dragon, like in newer versions. Its podium is in the middle, where it also becomes the way home, only the first dragon leaves an egg and 12000 experience (others 500), and each one opens the next of 20 gateways if there are any. Four End crystals on the podium summon it again in 30 seconds, while the 10 pillars are built again with new crystals. Destroying one of the four stops that. Worlds where the fight has already started or ended go on from there. Needs enableDragonPhases, and for the summoning enableDragonRespawn in entities.cfg.") && enableDragonPhases;
		showCreditsOnce = getBoolean("showCreditsOnce", catDragon, true, "Players only see the credits the first time they leave the End. Afterwards they go home at once.");
		enableRaids = getBoolean("enableRaids", catRaids, true, "A player with Bad Omen who comes to a village starts a raid after 30 seconds. Illagers, ravagers and witches attack in waves until all of them or all villagers are dead. Who has fought gets Hero of the Village, which makes trades cheaper and lets villagers give presents. Which of them come depends on what is enabled in entities.cfg, it needs pillagers or vindicators. Every world has a game rule \"raids\" too.");
		enableModernPortals = getBoolean("enableModernPortals", catPortals, true, "Portals to the Nether lead to the closest one within 16 blocks and those back within 128 blocks, instead of 128 for both. The world remembers where they are, so the server doesn't load or generate hundreds of chunks to look for them. New ones face the same way as the one on the other side, and who goes through comes out at the same place in the portal. Only between the Overworld and the Nether.");
		keepOldPortalPairs = getBoolean("keepOldPortalPairs", catPortals, true, "A portal from before enableModernPortals that finds none within 16 blocks in the Nether still leads to one from that time within 128 blocks, so the pairs of old worlds stay together. New portals are never paired like this.");
		portalsTakeRiders = getBoolean("portalsTakeRiders", catPortals, true, "Mobs, boats and minecarts go through Nether portals together with their riders. Needs enableModernPortals.") && enableModernPortals;
		enableOffhand = getBoolean("enableOffhand", catOffhand, true, "Players have an off hand with its own slot in the inventory. The key F swaps what is in the hands. A right click uses the main hand, and the off hand if that has done nothing. It needs to be on for the server and the client, if only one of them has it, there is no off hand. If it is turned off, what was in it goes into the inventory. It is always off if the mod Backhand is installed.");
		if (enableOffhand && hasBackhand()) {
			enableOffhand = false;
			Logger.warn("Backhand is installed, so the off hand of this mod is turned off. Remove Backhand to use it, what players have in their off hands is kept.");
		}
		backhandCompat = getBoolean("backhandCompat", catOffhand, true, "Mods that support the mod Backhand use the off hand of this mod instead. For that they are told that Backhand 1.9.2 is installed.") && enableOffhand;
		offhandDisabledWith = new HashSet<>(Arrays.asList(getStringList("offhandDisabledWith", catOffhand, new String[0], "While one of these items is in the main hand, a right click never uses the off hand (namespaced:id). For items that need both hands, or that do something with a right click that the game doesn't notice.")));
	}

	private static boolean hasBackhand() {
		return ConfigMechanics.class.getClassLoader().getResource("xonin/backhand/coremod/BackhandLoadingPlugin.class") != null;
	}
}
