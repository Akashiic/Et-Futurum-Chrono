package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.combat.AttackIndicatorPosition;
import ganymedes01.etfuturum.configuration.ConfigBase;
import net.minecraftforge.common.config.Property;

import java.io.File;

public class ConfigMechanics extends ConfigBase {

	public static boolean enableModernStrength;
	public static boolean enableSweepAttack;
	public static boolean enableAttackCooldown;
	public static boolean enableModernWeaponDamage;
	public static AttackIndicatorPosition attackIndicator = AttackIndicatorPosition.CROSSHAIR;
	public static boolean enableVillagerJobs;
	public static boolean enableDragonPhases;
	public static boolean enableRaids;
	public static boolean enableModernPortals;
	public static boolean keepOldPortalPairs;
	public static boolean portalsTakeRiders;

	private static final String catCombat = "combat";
	private static final String catClient = "client";
	private static final String catVillagers = "villagers";
	private static final String catDragon = "dragon";
	private static final String catRaids = "raids";
	private static final String catPortals = "portals";

	public ConfigMechanics(File file) {
		super(file);
		setCategoryComment(catCombat, "How fights work in newer versions.");
		setCategoryComment(catClient, "Client-side settings.");
		setCategoryComment(catVillagers, "How villagers work and trade in newer versions.");
		setCategoryComment(catDragon, "How the Ender dragon fights in newer versions.");
		setCategoryComment(catRaids, "Attacks of illagers on villages.");
		setCategoryComment(catPortals, "How Nether portals work in newer versions.");

		configCats.add(getCategory(catCombat));
		configCats.add(getCategory(catClient));
		configCats.add(getCategory(catVillagers));
		configCats.add(getCategory(catDragon));
		configCats.add(getCategory(catRaids));
		configCats.add(getCategory(catPortals));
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
		enableModernWeaponDamage = getBoolean("enableModernWeaponDamage", catCombat, true, "The swords, axes, pickaxes and shovels of the game and of this mod do the damage of newer versions, for example 6 instead of 7 for an iron sword and 9 instead of 6 for an iron axe. Those of other mods are not changed. The server decides about it.");
		attackIndicator = AttackIndicatorPosition.byName(getAttackIndicator().getString());
		enableVillagerJobs = getBoolean("enableVillagerJobs", catVillagers, true, "Villagers have the 13 jobs, 5 levels, trades and prices of newer versions, take a job from a block like a lectern, work there to restock, and remember what players did. Trades that villagers already have are kept, and so are the villagers with professions from other mods.");
		enableDragonPhases = getBoolean("enableDragonPhases", catDragon, true, "The Ender dragon circles around the middle of the End, shoots fireballs at players (if enableDragonFireball in entities.cfg is on), lands there to breathe, takes off and flies back there to die, like in newer versions. The exit portal is there from the start, but inactive. Only in the End, and only for dragons that aren't from other mods.");
		enableRaids = getBoolean("enableRaids", catRaids, true, "A player with Bad Omen who comes to a village starts a raid after 30 seconds. Illagers, ravagers and witches attack in waves until all of them or all villagers are dead. Who has fought gets Hero of the Village, which makes trades cheaper and lets villagers give presents. Which of them come depends on what is enabled in entities.cfg, it needs pillagers or vindicators. Every world has a game rule \"raids\" too.");
		enableModernPortals = getBoolean("enableModernPortals", catPortals, true, "Portals to the Nether lead to the closest one within 16 blocks and those back within 128 blocks, instead of 128 for both. The world remembers where they are, so the server doesn't load or generate hundreds of chunks to look for them. New ones face the same way as the one on the other side, and who goes through comes out at the same place in the portal. Only between the Overworld and the Nether.");
		keepOldPortalPairs = getBoolean("keepOldPortalPairs", catPortals, true, "A portal from before enableModernPortals that finds none within 16 blocks in the Nether still leads to one from that time within 128 blocks, so the pairs of old worlds stay together. New portals are never paired like this.");
		portalsTakeRiders = getBoolean("portalsTakeRiders", catPortals, true, "Mobs, boats and minecarts go through Nether portals together with their riders. Needs enableModernPortals.") && enableModernPortals;
	}
}
