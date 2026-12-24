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
	public static boolean modernEffectColors;
	public static int levitationID;
	public static int conduitPowerID;
	public static int badOmenID;
	public static int trialOmenID;
	public static int slowFallingID;
	public static int dolphinsGraceID;
	public static int darknessID;
	public static int breathOfTheNautilusID;
	public static int glowingID;
	public static int freezingID;

	static final String catEnchants = "enchantments";
	static final String catPotions = "potions";


	public ConfigEnchantsPotions(File file) {
		super(file);
		setCategoryComment(catEnchants, "Settings for enchantments.\nBy default, only IDs up to 255 are allowed, only assign a larger value if an ID extension is present.");
		setCategoryComment(catPotions, "Settings for potions.\nIDs up to 127 work without an ID extension, only assign a larger value if one is present. Two effects can not have the same one: the log has an error if another mod uses it.");

		configCats.add(getCategory(catEnchants));
		configCats.add(getCategory(catPotions));
	}

	@Override
	protected void syncConfigOptions() {
		//enchants
		enableFrostWalker = getBoolean("frostWalker", catEnchants, true, "");
		frostWalkerID = getInt("frostWalkerID", catEnchants, 200, 0, Short.MAX_VALUE, "");
		enableMending = getBoolean("mending", catEnchants, true, "");
		mendingID = getInt("mendingID", catEnchants, 201, 0, Short.MAX_VALUE, "");
		enableSwiftSneak = getBoolean("swiftSneak", catEnchants, true, "");
		swiftSneakID = getInt("swiftSneakID", catEnchants, 202, 0, Short.MAX_VALUE, "");
		enableQuickCharge = getBoolean("quickCharge", catEnchants, true, "Only used if crossbows are enabled.");
		quickChargeID = getInt("quickChargeID", catEnchants, getDefaultID(232), 0, Short.MAX_VALUE, "");
		enableMultishot = getBoolean("multishot", catEnchants, true, "Only used if crossbows are enabled.");
		multishotID = getInt("multishotID", catEnchants, getDefaultID(233), 0, Short.MAX_VALUE, "");
		enablePiercing = getBoolean("piercing", catEnchants, true, "Only used if crossbows are enabled.");
		piercingID = getInt("piercingID", catEnchants, getDefaultID(234), 0, Short.MAX_VALUE, "");
		enableLoyalty = getBoolean("loyalty", catEnchants, true, "Only used if tridents are enabled.");
		loyaltyID = getInt("loyaltyID", catEnchants, getDefaultID(235), 0, Short.MAX_VALUE, "");
		enableRiptide = getBoolean("riptide", catEnchants, true, "Only used if tridents are enabled.");
		riptideID = getInt("riptideID", catEnchants, getDefaultID(236), 0, Short.MAX_VALUE, "");
		enableChanneling = getBoolean("channeling", catEnchants, true, "Only used if tridents are enabled.");
		channelingID = getInt("channelingID", catEnchants, getDefaultID(237), 0, Short.MAX_VALUE, "");
		enableImpaling = getBoolean("impaling", catEnchants, true, "Only used if tridents are enabled.");
		impalingID = getInt("impalingID", catEnchants, getDefaultID(238), 0, Short.MAX_VALUE, "");
		enableDensity = getBoolean("density", catEnchants, true, "Only used if maces are enabled.");
		densityID = getInt("densityID", catEnchants, getDefaultID(239), 0, Short.MAX_VALUE, "");
		enableBreach = getBoolean("breach", catEnchants, true, "Only used if maces are enabled.");
		breachID = getInt("breachID", catEnchants, getDefaultID(240), 0, Short.MAX_VALUE, "");
		enableWindBurst = getBoolean("windBurst", catEnchants, true, "Only used if maces are enabled.");
		windBurstID = getInt("windBurstID", catEnchants, getDefaultID(241), 0, Short.MAX_VALUE, "");

		//potions
		modernEffectColors = getBoolean("modernEffectColors", catPotions, true, "Potion effects have the colors of newer versions, and the particles around someone with many effects show one of them at a time instead of a mix. Trial omen and freezing have particles of their own.");
		levitationID = getInt("levitationID", catPotions, getDefaultID(111), 0, Short.MAX_VALUE, "Since this is essential for Shulkers, this is tied to Shulkers being enabled instead of having its own option.");
		conduitPowerID = getInt("conduitPowerID", catPotions, getDefaultID(112), 0, Short.MAX_VALUE, "Only used if conduits are enabled.");
		badOmenID = getInt("badOmenID", catPotions, getDefaultID(113), 0, Short.MAX_VALUE, "Only used if trial chamber blocks are enabled.");
		trialOmenID = getInt("trialOmenID", catPotions, getDefaultID(114), 0, Short.MAX_VALUE, "Only used if trial chamber blocks are enabled.");
		slowFallingID = getInt("slowFallingID", catPotions, getDefaultID(115), 0, Short.MAX_VALUE, "Only used if phantoms are enabled.");
		dolphinsGraceID = getInt("dolphinsGraceID", catPotions, getDefaultID(116), 0, Short.MAX_VALUE, "Only used if dolphins are enabled.");
		darknessID = getInt("darknessID", catPotions, getDefaultID(117), 0, Short.MAX_VALUE, "Only used if wardens are enabled.");
		breathOfTheNautilusID = getInt("breathOfTheNautilusID", catPotions, getDefaultID(118), 0, Short.MAX_VALUE, "Only used if nautiluses are enabled.");
		glowingID = getInt("glowingID", catPotions, getDefaultID(119), 0, Short.MAX_VALUE, "Only used if spectral arrows are enabled.");
		freezingID = getInt("freezingID", catPotions, getDefaultID(120), 0, Short.MAX_VALUE, "Only used if frostbites are enabled.");
	}

	/**
	 * Big modpacks can use all the IDs of the game, so the defaults are far above them if EndlessIDs is there. The configs are read before Forge knows which mods are loaded.
	 */
	private static int getDefaultID(int id) {
		boolean hasMoreIDs = ConfigEnchantsPotions.class.getClassLoader().getResource("com/falsepattern/endlessids/EndlessIDs.class") != null;
		return hasMoreIDs ? id + 4000 : id;
	}

}
