package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class ConfigSounds extends ConfigBase {

	private static final String[] DEFAULT_CUSTOM_ARMOR_EQUIP_RULES = new String[]{
			"leather:thermal_padding",
			"leather:wool",
			"chain:cultist",
			"copper:copper",
			"gold:alloy",
			"gold:angmallen",
			"gold:astral_silver",
			"gold:carmot",
			"gold:efrine",
			"gold:electrum",
			"gold:hepatizon",
			"gold:midasium",
			"gold:orichalcum",
			"gold:oureclase",
			"gold:platinum",
			"gold:silver",
			"iron:amordrine",
			"iron:brass",
			"iron:bronze",
			"iron:celenegil",
			"iron:ceruclase",
			"iron:desh",
			"iron:endium",
			"iron:inolashite",
			"iron:invar",
			"iron:kalendrite",
			"iron:lead",
			"iron:nickel",
			"iron:nickle",
			"iron:prometheum",
			"iron:solar",
			"iron:steel",
			"iron:thaumium",
			"iron:tin",
			"iron:titanium",
			"iron:vyroxeres",
			"diamond:adamantine",
			"diamond:amethyst",
			"diamond:atlarus",
			"diamond:desichalkos",
			"diamond:eximite",
			"diamond:mithril",
			"diamond:mythril",
			"diamond:void",
			"netherite:haderoth",
			"netherite:heavyblaze",
			"netherite:ignatius",
			"netherite:sanguinite",
			"netherite:tartarite",
			"netherite:fortress",
			"netherite:vulcanite",
			"turtle_helmet:wood",
			"elytra:hazmat"
	};

	public static Set<String> newArmorEquipCustomRulesLeather = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesChain = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesCopper = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesGold = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesIron = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesDiamond = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesNetherite = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesTurtle = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesElytra = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesGeneric = new HashSet<>();
	public static Set<String> newArmorEquipCustomRulesNone = new HashSet<>();

	public static boolean combatSounds;
	public static boolean thornsSounds;
	public static boolean armorEquip;
	public static boolean paintingItemFramePlacing;
	public static boolean leashSounds;
	public static boolean fixSilentPlacing;
	public static boolean netherAmbience;
	public static boolean endAmbience;
	public static boolean noteBlockNotes;
	public static boolean endPortalFillSounds;
	public static boolean rainSounds;
	public static boolean caveAmbience;
	public static boolean horseEatCowMilk;
	public static boolean doorOpenClose;
	public static boolean chestOpenClose;
	public static boolean pressurePlateButton;
	public static boolean bookPageTurn;
	public static boolean seedPlanting;
	public static boolean fluidInteract;
	public static boolean newBlockSounds;
	public static boolean furnaceCrackling;
	public static boolean bonemealing;
	public static boolean heavyWaterSplashing;
	public static boolean modernVanillaSounds;
	public static boolean modernMusic;
	public static boolean biomeMusic;
	public static boolean underwaterAmbience;
	public static boolean blockAmbience;
	public static boolean mobSoundVariants;
	public static boolean babyMobSounds;
	public static boolean mobInteractionSounds;
	public static boolean interfaceSounds;
	public static boolean registerAllModernSounds;

	public static float combatSoundStrongThreshold;

	static final String catPlayer = "players";
	static final String catBlocksItems = "blocks and items";
	static final String catEntity = "entities";
	static final String catMisc = "misc";
	static final String catAmbient = "ambient";
	static final String catMusic = "music";

	public ConfigSounds(File file) {
		super(file);
		setCategoryComment(catPlayer, "");
		setCategoryComment(catBlocksItems, "Sounds for blocks and items.");
		setCategoryComment(catEntity, "Sounds for entities.");
		setCategoryComment(catAmbient, "Ambient sounds.");
		setCategoryComment(catMusic, "New music. The tracks are downloaded the first time the game starts with these options on, about 150 MB in total.");
		setCategoryComment(catMisc, "Sounds that don't fit in any other category.\nNote some sound settings may be in mixins.cfg");

		configCats.add(getCategory(catPlayer));
		configCats.add(getCategory(catBlocksItems));
		configCats.add(getCategory(catEntity));
		configCats.add(getCategory(catAmbient));
		configCats.add(getCategory(catMusic));
		configCats.add(getCategory(catMisc));
	}

	@Override
	protected void syncConfigOptions() {
		combatSounds = getBoolean("combatSounds", catPlayer, true, "New sounds for player attacking.");
		armorEquip = getBoolean("armorEquip", catPlayer, true, "New sounds for equipping armor.");
		paintingItemFramePlacing = getBoolean("paintingItemFramePlacing", catPlayer, true, "New sounds for placing, interacting with, and destroying item frames or paintings.");
		leashSounds = getBoolean("leashSounds", catPlayer, true, "New sounds for placing, interacting with, and destroying item frames or paintings.");
		bonemealing = getBoolean("bonemealing", catPlayer, true, "New sounds for using bone meal.");
		combatSoundStrongThreshold = getFloat("combatSoundStrongThreshold", catPlayer, 4.0F, 0, Float.MAX_VALUE, "Damage threshold for attacks to play the \"strong\" hit sound. 1 = half heart, 2 = full heart. 4 (default) = 2 hearts");

		noteBlockNotes = getBoolean("noteBlockNotes", catBlocksItems, true, "The new instruments from 1.12 and 1.14 for note blocks.");
		endPortalFillSounds = getBoolean("endPortalFillSounds", catBlocksItems, true, "Sounds for filling an end portal with eyes of ender, plays a sound to the whole server when fully lit.");
		doorOpenClose = getBoolean("doorOpenClose", catBlocksItems, true, "New sounds for opening and closing doors, only affects doors with the wood or metal material type.");
		chestOpenClose = getBoolean("chestOpenClose", catBlocksItems, true, "New sounds for closing wooden chests, and new sounds for opening and closing ender chests. Works with Ender Storage.");
		pressurePlateButton = getBoolean("pressurePlateButton", catBlocksItems, true, "Lower-pitched clicking sounds for buttons and pressure plates. Stone buttons are unaffected.");
		seedPlanting = getBoolean("seedPlanting", catBlocksItems, true, "Planting seeds or nether wart onto farmland/soulsand.");
		fluidInteract = getBoolean("fluidInteract", catBlocksItems, true, "Play a sound when filling or emptying a bucket/bottle. Plays sounds for filling/emptying cauldrons too but works on vanilla cauldrons only.");
		newBlockSounds = getBoolean("newBlockSounds", catBlocksItems, true, "Many blocks after 1.14 introduce a new step sound, if this is turned off most backported blocks will use the most suitable step sound present in vanilla 1.7.10.");
		fixSilentPlacing = getBoolean("fixSilentPlacing", catBlocksItems, true, "Add placing sounds for blocks that don't play one for some reason such as doors or restone dust.");
		furnaceCrackling = getBoolean("furnaceCrackling", catBlocksItems, true, "Adds furnace crackling to lit furnace blocks.");

		netherAmbience = getBoolean("netherAmbience", catAmbient, true, "Play new ambience in the Nether.");
		endAmbience = getBoolean("endAmbience", catAmbient, true, "Cave sounds in the End only play after a while in dark places, and not under its open sky.");
		rainSounds = getBoolean("rainSounds", catAmbient, true, "Replace rain sounds with new, calm ones introduced in 1.11+");
		caveAmbience = getBoolean("caveAmbience", catAmbient, true, "Add new cave ambience, adding more eerie cave sounds that occasionally play underground or in dark areas.");

		underwaterAmbience = getBoolean("underwaterAmbience", catAmbient, true, "Play the ambience of being underwater, with its bubbles, whales and other rare sounds, and the sounds of going in and out of the water.");
		blockAmbience = getBoolean("blockAmbience", catAmbient, true, "Ambient sounds of sand and dead bushes in the desert, of ice over water and of poplar leaves.");

		modernMusic = getBoolean("modernMusic", catMusic, true, "Add the new tracks to the music of the main menu, of survival and of creative.");
		biomeMusic = getBoolean("biomeMusic", catMusic, true, "Some biomes of the overworld, the Nether and being underwater have their own music, the End, the fight against the dragon and the credits have the tracks of new versions, and the wait between tracks is the one of new versions. Biomes of other mods are recognized by their name.");

		thornsSounds = getBoolean("thornsSounds", catEntity, true, "New sounds for being hurt by the Thorns enchantment.");
		horseEatCowMilk = getBoolean("horseEatCowMilk", catEntity, true, "Sounds for horses eating food and cows being milked.");
		heavyWaterSplashing = getBoolean("heavyWaterSplashing", catEntity, true, "Play a more intense splash when the player lands in water at high speeds.");

		mobSoundVariants = getBoolean("mobSoundVariants", catEntity, true, "Each cat, chicken, cow, pig and wolf has one of the new sets of sounds, which it always keeps. Only needed on the server.");
		babyMobSounds = getBoolean("babyMobSounds", catEntity, true, "New sounds for kittens, chicks, foals, piglets and wolf pups. Only needed on the server.");
		mobInteractionSounds = getBoolean("mobInteractionSounds", catEntity, true, "New sounds for things that happen to mobs, such as pigs and cats eating, cats begging for fish, iron golems cracking, witches throwing potions and skeleton horses in water. Only needed on the server.");

		bookPageTurn = getBoolean("bookPageTurn", catMisc, true, "Changes the click in the book GUI to have a page turn sound instead of the menu click.");

		modernVanillaSounds = getBoolean("modernVanillaSounds", catMisc, true, "Use the current sounds of what Mojang changed since 1.7.10: digging grass, gravel, pistons, cats, chickens, the footsteps of chickens, horse armor, anvils, the harp of note blocks, swimming and the buttons of menus.");
		interfaceSounds = getBoolean("interfaceSounds", catMisc, true, "New sounds for achievements, the air bubbles that pop underwater and creating maps.");
		registerAllModernSounds = getBoolean("registerAllModernSounds", catMisc, false, "Download and register every sound of the version of Minecraft the new sounds come from, even the ones this mod does not use, for commands, maps and other mods. They are named \"minecraft_26.4.1:<sound>\".");

		Property newArmorEquipCustomRulesProp = get(catPlayer, "armorEquipCustomRules", DEFAULT_CUSTOM_ARMOR_EQUIP_RULES);
		newArmorEquipCustomRulesProp.comment = "Used for custom armor to play custom equip sounds. First the sound you want to play, a colon, then a part of the unlocalized name. The string can be anywhere in the unlocalized name and is not case-sensitive.\nFor example, one of the default custom rules below is \"iron:steel\", which means any armor with \"steel\" anywhere in its unlocalized name will get the iron equip sound.\nAvailable sounds are: 'leather, chain, copper, gold, iron, diamond, netherite, elytra, turtle_helmet, generic, none'. If a modded armor is not on the list it will use generic equip sounds automatically unless it's given the \"none\" type. Non-armor gear will not play a sound unless specified to do so.";

		for (String rule : newArmorEquipCustomRulesProp.getStringList()) {
			if (rule.split(":").length != 1 && !rule.startsWith("leather") && !rule.startsWith("chain") && !rule.startsWith("copper") && !rule.startsWith("gold") && !rule.startsWith("iron") && !rule.startsWith("diamond") &&
					!rule.startsWith("netherite") && !rule.startsWith("elytra") && !rule.startsWith("turtle_helmet") && !rule.startsWith("generic") && !rule.startsWith("none")) {
				Logger.error("Custom armor rule entry " + rule + " is invalid. Each entry should have ONE colon (:) and should start with a material type. Skipping.");
				continue;
			}

			String material = rule.split(":")[1].toLowerCase();

			if (rule.startsWith("leather")) {
				newArmorEquipCustomRulesLeather.add(material);
			} else if (rule.startsWith("chain")) {
				newArmorEquipCustomRulesChain.add(material);
			} else if (rule.startsWith("copper")) {
				newArmorEquipCustomRulesCopper.add(material);
			} else if (rule.startsWith("gold")) {
				newArmorEquipCustomRulesGold.add(material);
			} else if (rule.startsWith("iron")) {
				newArmorEquipCustomRulesIron.add(material);
			} else if (rule.startsWith("diamond")) {
				newArmorEquipCustomRulesDiamond.add(material);
			} else if (rule.startsWith("netherite")) {
				newArmorEquipCustomRulesNetherite.add(material);
			} else if (rule.startsWith("elytra")) {
				newArmorEquipCustomRulesElytra.add(material);
			} else if (rule.startsWith("turtle_helmet")) {
				newArmorEquipCustomRulesTurtle.add(material);
			} else if (rule.startsWith("generic")) {
				newArmorEquipCustomRulesGeneric.add(material);
			} else if (rule.startsWith("none")) {
				newArmorEquipCustomRulesNone.add(material);
			}
		}
	}
}
