package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.configuration.ConfigBase;

import java.io.File;

public class ConfigEnchantsPotions extends ConfigBase {

	public static boolean enableFrostWalker;
	public static boolean enableMending;
	public static boolean enableSwiftSneak;
	public static boolean enableQuickCharge;
	public static boolean enableMultishot;
	public static boolean enablePiercing;
	public static boolean enableLoyalty;
	public static boolean enableRiptide;
	public static boolean enableChanneling;
	public static boolean enableImpaling;
	public static boolean enableDensity;
	public static boolean enableBreach;
	public static boolean enableWindBurst;
	public static boolean enableLunge;
	public static boolean enableDepthStrider;
	public static boolean enableSoulSpeed;
	public static boolean enableBindingCurse;
	public static boolean enableVanishingCurse;
	public static boolean enableSweepingEdge;
	public static int mendingID;
	public static int frostWalkerID;
	public static int swiftSneakID;
	public static int quickChargeID;
	public static int multishotID;
	public static int piercingID;
	public static int loyaltyID;
	public static int riptideID;
	public static int channelingID;
	public static int impalingID;
	public static int densityID;
	public static int breachID;
	public static int windBurstID;
	public static int lungeID;
	public static int depthStriderID;
	public static int soulSpeedID;
	public static int bindingCurseID;
	public static int vanishingCurseID;
	public static int sweepingEdgeID;
	public static boolean modernEnchantmentRules;
	public static boolean modernBrewing;
	public static boolean modernMiningFatigue;
	public static boolean modernEffectColors;
	public static boolean modernEffectStacking;
	public static int levitationID;
	public static int conduitPowerID;
	public static int badOmenID;
	public static int raidOmenID;
	public static int heroOfTheVillageID;
	public static int trialOmenID;
	public static int slowFallingID;
	public static int dolphinsGraceID;
	public static int darknessID;
	public static int breathOfTheNautilusID;
	public static int glowingID;
	public static int freezingID;
	public static boolean enableTrialEffects;
	public static int infestedID;
	public static int oozingID;
	public static int weavingID;
	public static int windChargedID;
	public static boolean enableLuck;
	public static int luckID;
	public static int unluckID;
	public static boolean enableTurtleMaster;

	static final String catEnchants = "enchantments";
	static final String catPotions = "potions";


	public ConfigEnchantsPotions(File file) {
		super(file);
		setCategoryComment(catEnchants, "Settings for enchantments.\nBy default, only IDs up to 255 are allowed, only assign a larger value if an ID extension is present.");
		setCategoryComment(catPotions, "Settings for potions.\nIDs up to 127 work without an ID extension, only assign a larger value if one is present. With Hodgepodge the limit is 255 even then. Two effects can not have the same one: the log has an error if another mod uses it.");

		configCats.add(getCategory(catEnchants));
		configCats.add(getCategory(catPotions));
	}

	@Override
	protected void syncConfigOptions() {
		//enchants
		modernEnchantmentRules = getBoolean("modernEnchantmentRules", catEnchants, true, "Enchanting tables and anvils follow the rules of newer versions: hoes can be enchanted and repaired like other tools and wear off when they hit someone, axes get sharpness and leggings get thorns only from books, the levels at which each enchantment appears, silk touch goes together with looting, and wooden and stone tools can be repaired with all kinds of planks and stones they are made of.");
		enableFrostWalker = getBoolean("frostWalker", catEnchants, true, "");
		frostWalkerID = getInt("frostWalkerID", catEnchants, 200, 0, Short.MAX_VALUE, "");
		enableMending = getBoolean("mending", catEnchants, true, "");
		mendingID = getInt("mendingID", catEnchants, 201, 0, Short.MAX_VALUE, "");
		enableSwiftSneak = getBoolean("swiftSneak", catEnchants, true, "");
		swiftSneakID = getInt("swiftSneakID", catEnchants, 202, 0, Short.MAX_VALUE, "");
		enableQuickCharge = getBoolean("quickCharge", catEnchants, true, "Only used if crossbows are enabled.");
		quickChargeID = getInt("quickChargeID", catEnchants, getDefaultEnchantmentID(232), 0, Short.MAX_VALUE, "");
		enableMultishot = getBoolean("multishot", catEnchants, true, "Only used if crossbows are enabled.");
		multishotID = getInt("multishotID", catEnchants, getDefaultEnchantmentID(233), 0, Short.MAX_VALUE, "");
		enablePiercing = getBoolean("piercing", catEnchants, true, "Only used if crossbows are enabled.");
		piercingID = getInt("piercingID", catEnchants, getDefaultEnchantmentID(234), 0, Short.MAX_VALUE, "");
		enableLoyalty = getBoolean("loyalty", catEnchants, true, "Only used if tridents are enabled.");
		loyaltyID = getInt("loyaltyID", catEnchants, getDefaultEnchantmentID(235), 0, Short.MAX_VALUE, "");
		enableRiptide = getBoolean("riptide", catEnchants, true, "Only used if tridents are enabled.");
		riptideID = getInt("riptideID", catEnchants, getDefaultEnchantmentID(236), 0, Short.MAX_VALUE, "");
		enableChanneling = getBoolean("channeling", catEnchants, true, "Only used if tridents are enabled.");
		channelingID = getInt("channelingID", catEnchants, getDefaultEnchantmentID(237), 0, Short.MAX_VALUE, "");
		enableImpaling = getBoolean("impaling", catEnchants, true, "Only used if tridents are enabled.");
		impalingID = getInt("impalingID", catEnchants, getDefaultEnchantmentID(238), 0, Short.MAX_VALUE, "");
		enableDensity = getBoolean("density", catEnchants, true, "Only used if maces are enabled.");
		densityID = getInt("densityID", catEnchants, getDefaultEnchantmentID(239), 0, Short.MAX_VALUE, "");
		enableBreach = getBoolean("breach", catEnchants, true, "Only used if maces are enabled.");
		breachID = getInt("breachID", catEnchants, getDefaultEnchantmentID(240), 0, Short.MAX_VALUE, "");
		enableWindBurst = getBoolean("windBurst", catEnchants, true, "Only used if maces are enabled.");
		windBurstID = getInt("windBurstID", catEnchants, getDefaultEnchantmentID(241), 0, Short.MAX_VALUE, "");
		enableLunge = getBoolean("lunge", catEnchants, true, "Only used if spears are enabled.");
		lungeID = getInt("lungeID", catEnchants, getDefaultEnchantmentID(242), 0, Short.MAX_VALUE, "");
		enableDepthStrider = getBoolean("depthStrider", catEnchants, true, "Turn it off if another mod adds it too.");
		depthStriderID = getInt("depthStriderID", catEnchants, getDefaultEnchantmentID(243), 0, Short.MAX_VALUE, "");
		enableSoulSpeed = getBoolean("soulSpeed", catEnchants, true, "Only piglins give it, for gold.");
		soulSpeedID = getInt("soulSpeedID", catEnchants, getDefaultEnchantmentID(244), 0, Short.MAX_VALUE, "");
		enableBindingCurse = getBoolean("bindingCurse", catEnchants, true, "Armor with it can not be taken off, except in creative mode.");
		bindingCurseID = getInt("bindingCurseID", catEnchants, getDefaultEnchantmentID(245), 0, Short.MAX_VALUE, "");
		enableVanishingCurse = getBoolean("vanishingCurse", catEnchants, true, "Items with it disappear when the owner dies.");
		vanishingCurseID = getInt("vanishingCurseID", catEnchants, getDefaultEnchantmentID(246), 0, Short.MAX_VALUE, "");
		enableSweepingEdge = getBoolean("sweepingEdge", catEnchants, true, "Only used if sweep attacks are enabled.");
		sweepingEdgeID = getInt("sweepingEdgeID", catEnchants, getDefaultEnchantmentID(247), 0, Short.MAX_VALUE, "");

		//potions
		modernMiningFatigue = getBoolean("modernMiningFatigue", catPotions, true, "Mining fatigue makes mining much slower, like in newer versions.");
		modernBrewing = getBoolean("modernBrewing", catPotions, true, "Potions are brewed out of the same ingredients as in newer versions, with the same results: splash potions last as long as the ones to drink, slowness can be made stronger, water can be made a splash potion that puts out fires and hurts what fears water, and mistakes like weakness out of strength are no longer possible. Ingredients of other mods work like before.");
		modernEffectColors = getBoolean("modernEffectColors", catPotions, true, "Potion effects have the colors of newer versions, and the particles around someone with many effects show one of them at a time instead of a mix. Trial omen and freezing have particles of their own.");
		modernEffectStacking = getBoolean("modernEffectStacking", catPotions, true, "A weaker potion effect that lasts longer comes back when the stronger one ends, like in newer versions, instead of being lost. Absorption ends with its last heart, and a new health boost no longer takes the extra health away.");
		levitationID = getInt("levitationID", catPotions, getDefaultPotionID(111), 0, Short.MAX_VALUE, "Since this is essential for Shulkers, this is tied to Shulkers being enabled instead of having its own option.");
		conduitPowerID = getInt("conduitPowerID", catPotions, getDefaultPotionID(112), 0, Short.MAX_VALUE, "Only used if conduits are enabled.");
		badOmenID = getInt("badOmenID", catPotions, getDefaultPotionID(113), 0, Short.MAX_VALUE, "Only used if trial chamber blocks or raids are enabled.");
		trialOmenID = getInt("trialOmenID", catPotions, getDefaultPotionID(114), 0, Short.MAX_VALUE, "Only used if trial chamber blocks are enabled.");
		slowFallingID = getInt("slowFallingID", catPotions, getDefaultPotionID(115), 0, Short.MAX_VALUE, "Only used if phantoms are enabled.");
		dolphinsGraceID = getInt("dolphinsGraceID", catPotions, getDefaultPotionID(116), 0, Short.MAX_VALUE, "Only used if dolphins are enabled.");
		darknessID = getInt("darknessID", catPotions, getDefaultPotionID(117), 0, Short.MAX_VALUE, "Only used if wardens are enabled.");
		breathOfTheNautilusID = getInt("breathOfTheNautilusID", catPotions, getDefaultPotionID(118), 0, Short.MAX_VALUE, "Only used if nautiluses are enabled.");
		glowingID = getInt("glowingID", catPotions, getDefaultPotionID(119), 0, Short.MAX_VALUE, "Only used if spectral arrows are enabled.");
		freezingID = getInt("freezingID", catPotions, getDefaultPotionID(120), 0, Short.MAX_VALUE, "Only used if frostbites are enabled.");
		enableTrialEffects = getBoolean("trialEffects", catPotions, true, "The effects infested, oozing, weaving and wind charged with their potions, brewed from stone, slime blocks, cobwebs and breeze rods.");
		infestedID = getInt("infestedID", catPotions, getDefaultPotionID(121), 0, Short.MAX_VALUE, "");
		oozingID = getInt("oozingID", catPotions, getDefaultPotionID(122), 0, Short.MAX_VALUE, "");
		weavingID = getInt("weavingID", catPotions, getDefaultPotionID(123), 0, Short.MAX_VALUE, "");
		windChargedID = getInt("windChargedID", catPotions, getDefaultPotionID(124), 0, Short.MAX_VALUE, "");
		enableLuck = getBoolean("luck", catPotions, true, "The effects luck and bad luck, which change what is fished, and the potion of luck, which can only be found in creative mode.");
		luckID = getInt("luckID", catPotions, getDefaultPotionID(125), 0, Short.MAX_VALUE, "");
		unluckID = getInt("unluckID", catPotions, getDefaultPotionID(126), 0, Short.MAX_VALUE, "");
		enableTurtleMaster = getBoolean("turtleMaster", catPotions, true, "The potion of the turtle master, brewed from a turtle shell.");
		raidOmenID = getInt("raidOmenID", catPotions, getDefaultPotionID(110), 0, Short.MAX_VALUE, "Only used if raids are enabled.");
		heroOfTheVillageID = getInt("heroOfTheVillageID", catPotions, getDefaultPotionID(127), 0, Short.MAX_VALUE, "Only used if raids are enabled.");
	}

	/**
	 * Big modpacks can use all the IDs of the game, so the defaults are above them if EndlessIDs is there.
	 */
	private static int getDefaultEnchantmentID(int id) {
		return hasMoreIDs() ? id + 4000 : id;
	}

	/**
	 * Hodgepodge cuts the IDs of effects down to 8 bits even if EndlessIDs is there, so they have to stay below 256.
	 */
	private static int getDefaultPotionID(int id) {
		return hasMoreIDs() ? id + 100 : id;
	}

	/**
	 * The configs are read before Forge knows which mods are loaded.
	 */
	private static boolean hasMoreIDs() {
		return ConfigEnchantsPotions.class.getClassLoader().getResource("com/falsepattern/endlessids/EndlessIDs.class") != null;
	}

}
