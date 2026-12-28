package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.ConfigBase;
import net.minecraftforge.common.config.Property;

import java.io.File;

public class ConfigBlocksItems extends ConfigBase {

	public static boolean enableArmourStand;
	public static int netheriteToolDurability;
	public static int netheriteEnchantability;
	public static int netheriteHarvestLevel;
	public static float netheriteSpeed;
	public static float netheriteDamageBase;
	public static int netheriteArmourDurabilityFactor;
	public static int netheritePickaxeDurability;
	public static int netheriteSwordDurability;
	public static int netheriteHoeDurability;
	public static int netheriteAxeDurability;
	public static int netheriteSpadeDurability;
	public static int netheriteHelmetDurability;
	public static int netheriteChestplateDurability;
	public static int netheriteLeggingsDurability;
	public static int netheriteBootsDurability;
	public static int netheriteHelmetProtection;
	public static int netheriteChestplateProtection;
	public static int netheriteLeggingsProtection;
	public static int netheriteBootsProtection;

	public static boolean enableBanners;
	public static boolean enableBarkLogs;
	public static boolean enableStones;
	public static boolean enableIronTrapdoor;
	public static boolean enableMutton;
	public static boolean enableSponge;
	public static boolean enablePrismarine;
	public static boolean enableVanillaDoors;
	public static boolean enableNewDoors;
	public static boolean enableVanillaTrapdoors;
	public static boolean enableNewTrapdoors;
	public static boolean enableInvertedDaylightSensor;
	public static boolean enableOldBaseDaylightSensor;
	public static boolean enableCoarseDirt;
	public static boolean enableRedSandstone;
	public static boolean enableVanillaFences;
	public static boolean enableNewFences;
	public static boolean enableVanillaGates;
	public static boolean enableNewGates;
	public static boolean enableSlimeBlock;
	public static boolean enableBeetroot;
	public static boolean enableChorusFruit;
	public static boolean enableGrassPath;
	public static boolean enableTippedArrows;
	public static boolean enableSpectralArrows;
	public static boolean enableGlowItemFrames;
	public static boolean enableCushions;
	public static boolean enableCrossbow;
	public static boolean enableTrident;
	public static boolean enableMace;
	public static boolean enableSpears;
	public static boolean enableLodestoneCompass;
	public static boolean enableBannerPatterns;
	public static boolean enableSmithingTemplates;
	public static boolean enableShield;
	public static boolean enableBundles;
	public static boolean enableSpyglass;
	public static boolean enableRecoveryCompass;
	public static boolean enableDebugStick;
	public static boolean netheriteUpgradeNeedsTemplate;
	public static boolean trimModdedArmor;
	public static boolean enableCopperEquipment;
	public static boolean enableHorseArmors;
	public static boolean enableMissingSpawnEggs;
	public static boolean enableGearSmelting;
	public static boolean enableLingeringPotions;
	public static boolean enableCryingObsidian;
	public static boolean enableBrewingStands;
	public static boolean enableColourfulBeacons;
	public static boolean enableBarrel;
	public static boolean enableCoopersMallet;
	public static boolean enableLantern;
	public static boolean enableSmoker;
	public static boolean enableBlastFurnace;
	public static boolean enableBarrier;
	public static boolean enableLightBlock;
	public static boolean enableNetherGold;
	public static boolean enableVanillaSigns;
	public static boolean enableNewSigns;
	public static boolean enableSmoothStone;
	public static boolean enableSmoothSandstone;
	public static boolean enableSmoothQuartz;
	public static boolean enableQuartzBricks;
	public static boolean enableExtraVanillaSlabs;
	public static boolean enableExtraVanillaStairs;
	public static boolean enableExtraVanillaWalls;
	public static boolean enableLilyOfTheValley;
	public static boolean enableCornflower;
	public static boolean enableWitherRose;
	public static boolean enableSweetBerryBushes;
	public static boolean enableLavaCauldrons;
	public static boolean enableNewNetherBricks;
	public static boolean enableNetherwartBlock;
	public static boolean enableMagmaBlock;
	public static boolean enableNetherite;
	public static boolean enableBoneBlock;
	public static boolean enableConcrete;
	public static boolean enableTotemUndying;
	public static boolean enableRawOres;
	public static boolean enableNewDyes;
	public static boolean enableNewPaintings;
	public static boolean enableVanillaWoodRedstone;
	public static boolean enableNewWoodRedstone;
	public static boolean enableStrippedLogs;
	public static boolean enableBlueIce;
	public static boolean enableCopper;
	public static boolean enableDeepslate;
	public static boolean enableDeepslateOres;
	public static boolean enableCalcite;
	public static boolean enableTuff;
	public static boolean enableNewTileEntities;
	public static boolean enableSuspiciousStew;
	public static boolean enableGlazedTerracotta;
	public static boolean enableIronNugget;
	public static boolean enablePigstep;
	public static boolean enableOtherside;
	public static boolean enablePrecipice;
	public static boolean enableCreatorMusicBox;
	public static boolean enableCreator;
	public static boolean enableLavaChicken;
	public static boolean enableRelic;
	public static boolean enableBounce;
	public static boolean enableFlurry;
	public static boolean enableTears;
	public static boolean enable5;
	public static boolean enableEnchantingTable;
	public static boolean enableAnvil;
	public static boolean enableComposter;
	public static boolean enableSmithingTable;
	public static boolean enableStonecutter;
	public static boolean enableFletchingTable;
	public static boolean enableCartographyTable;
	public static boolean enableExplorationMaps;
	public static boolean enableLoom;
	public static boolean enableAmethyst;
	public static boolean enableDyedBeds;
	public static boolean enableTarget;
	public static boolean enableHoney;

	public static boolean enableBubbleColumns;

	public static boolean enableChain;
	public static boolean enableBlackstone;
	public static boolean enableBasalt;
	public static boolean enableGlowLichen;
	public static boolean enableGlowBerries;
	public static boolean enableSoulSoil;
	public static boolean enableSoulLighting;

	// Wilds Update
	public static boolean enableMud;

	// 1.20
	public static boolean enableCherryBlocks;
	public static boolean enableBambooBlocks;

	public static boolean enableShulkerBoxes;
	public static boolean enableDyedShulkerBoxes = true;
	public static boolean enablePotionCauldron;
	public static boolean enableNewBoats;
	public static boolean newBoatPassengerSeat;
	public static float newBoatMaxLandSpeed;
	public static float newBoatSpeed;
	public static boolean replaceOldBoats;
	public static String[] newBoatEntityBlacklist;
	public static boolean newBoatEntityBlacklistAsWhitelist;

	public static int endGatewaySpawnColor = 2;
	public static int endGatewayEntryColor = 10;

	public static boolean woodVariants;

	public static boolean enablePaleOakBlocks;
	public static boolean enablePoplarBlocks;
	public static boolean enableSulfur;
	public static boolean enableCinnabar;
	public static boolean enableResin;
	public static boolean enableFroglights;
	public static boolean enableRootedDirt;
	public static boolean enablePaleMoss;
	public static boolean enableUncarvedPumpkin;
	public static boolean enableBush;
	public static boolean enableFireflyBush;
	public static boolean enableCactusFlower;
	public static boolean enableDryGrass;
	public static boolean enableLeafLitter;
	public static boolean enableWildflowers;
	public static boolean enableGoldenDandelion;
	public static boolean enableEyeblossoms;
	public static boolean enableTorchflower;
	public static boolean enablePitcherPlant;
	public static boolean enableRedShrub;
	public static boolean enableShelfMushroom;
	public static boolean enableDripleaf;
	public static boolean enableSporeBlossom;
	public static boolean enableHangingRoots;
	public static boolean enableIceCaveBlocks;
	public static boolean enableReinforcedDeepslate;
	public static boolean enableInfestedDeepslate;
	public static boolean enableChiseledSoulshale;
	public static boolean enablePackedIceBricks;
	public static boolean enableSnowBricks;
	public static boolean enableWoolStairsAndSlabs;
	public static boolean enableConcreteStairsAndSlabs;
	public static boolean enableDriedKelpBlock;
	public static boolean enableLodestone;
	public static boolean enableCandles;
	public static boolean enableHangingSigns;
	public static boolean enableShelves;
	public static boolean enableBell;
	public static boolean enableCampfires;
	public static boolean enableChiseledBookshelf;
	public static boolean enableCrafter;
	public static boolean enableDecoratedPot;
	public static boolean enableMobHeads;
	public static boolean enableGrindstone;
	public static boolean enableHeavyCore;
	public static boolean enableLectern;
	public static boolean enablePowderSnow;
	public static boolean enableRespawnAnchor;
	public static boolean enableScaffolding;
	public static boolean enableStrawBed;
	public static boolean enableCorals;
	public static boolean enableKelp;
	public static boolean enableSeagrass;
	public static boolean enableSeaPickle;
	public static boolean enableConduit;
	public static boolean enableFrogspawn;
	public static boolean enableDriedGhast;
	public static boolean enableSnifferEgg;
	public static boolean enableTurtleEgg;
	public static boolean enableSuspiciousBlocks;
	public static boolean enableCreakingHeart;
	public static boolean enableTrialChamberBlocks;
	public static boolean enableNewCommandBlocks;
	public static boolean enableStructureBlocks;
	public static boolean enableTestBlocks;
	/**
	 * True if any enabled block or item takes its textures from Reference.MODERN_TEXTURES_VERSION, even if the vanilla textures are not replaced.
	 */
	public static boolean needsModernTextures;

	public static final String catBlockNatural = "natural blocks";
	public static final String catBlockFunc = "function blocks";
	public static final String catBlockMisc = "misc blocks";
	public static final String catItemEquipment = "equipment";
	public static final String catItemEntity = "entity items";
	public static final String catItemMisc = "misc items";

	public ConfigBlocksItems(File file) {
		super(file);
		setCategoryComment(catBlockNatural, "Blocks that can generate naturally in your world. Check world.cfg for generation values.");
		setCategoryComment(catBlockFunc, "Blocks that have a specific function, whether right clicked or otherwise.");
		setCategoryComment(catBlockMisc, "Blocks that don't fit in any other category.");
		setCategoryComment(catItemEquipment, "Tools, armor, and other equipment items.");
		setCategoryComment(catItemEntity, "Entity items. (Armor stand, boat, etc)");
		setCategoryComment(catItemMisc, "Items that don't fit in any other category.");

		configCats.add(getCategory(catBlockNatural));
		configCats.add(getCategory(catBlockFunc));
		configCats.add(getCategory(catBlockMisc));
		configCats.add(getCategory(catItemEquipment));
		configCats.add(getCategory(catItemEntity));
		configCats.add(getCategory(catItemMisc));
	}

	/**
	 * For options that were in experiments.cfg before. Players keep what they had set there, because worlds can depend on which blocks exist.
	 */
	private boolean getMovedBoolean(String name, String category, String comment) {
		Boolean old = ConfigExperiments.removeMoved(name);
		if (old != null && !hasKey(category, name)) {
			get(category, name, true).set(old);
		}
		return getBoolean(name, category, true, comment);
	}

	@Override
	protected void syncConfigOptions() {
		//Natural Blocks
		enableStones = getBoolean("enableStones", catBlockNatural, true, "Enable Granite/Andesite/Diorite");
		enableNetherGold = getBoolean("enableNetherGold", catBlockNatural, true, "");
		enablePrismarine = getBoolean("enablePrismarine", catBlockNatural, true, "");
		enableCoarseDirt = getBoolean("enableCoarseDirt", catBlockNatural, true, "");
		enableRedSandstone = getBoolean("enableRedSandstone", catBlockNatural, true, "");
		enableChorusFruit = getBoolean("enableChorusBlocks", catBlockNatural, true, "Enables chorus plants and purpur blocks");
		enableGrassPath = getBoolean("enableGrassPath", catBlockNatural, true, "");
		enableCryingObsidian = getBoolean("enableCryingObsidian", catBlockNatural, true, "");
		enableNewNetherBricks = getBoolean("enableRedNetherBricks", catBlockMisc, true, "Note: Also enables cracked and chiseled nether bricks as they use this ID too");
		enableNetherwartBlock = getBoolean("enableNetherwartBlock", catBlockNatural, true, "");
		enableNetherite = getBoolean("enableNetherite", catBlockNatural, true, "");
		enableMagmaBlock = getBoolean("enableMagmaBlock", catBlockNatural, true, "");
		enableBoneBlock = getBoolean("enableBoneBlock", catBlockNatural, true, "");
		enableBlueIce = getBoolean("enableBlueIce", catBlockNatural, true, "");
		enableLilyOfTheValley = getBoolean("enableLilyOfTheValley", catBlockNatural, true, "");
		enableCornflower = getBoolean("enableCornflower", catBlockNatural, true, "");
		enableWitherRose = getBoolean("enableWitherRose", catBlockNatural, true, "");
		enableCopper = getBoolean("enableCopper", catBlockNatural, true, "Copper ore and copper blocks, variants, and waxed variants. (Slime balls are used if no mod introduces wax and if honey is disabled)");
		enableSweetBerryBushes = getBoolean("enableSweetBerryBushes", catBlockNatural, true, "");
		enableDeepslate = getBoolean("enableDeepslate", catBlockNatural, true, "");
		enableCalcite = getBoolean("enableCalcite", catBlockNatural, true, "");
		enableTuff = getBoolean("enableTuff", catBlockNatural, true, "");
		enableDeepslateOres = getBoolean("enableDeepslateOres", catBlockNatural, true, "Enable deepslate ores for copper ore and vanilla ores when deepslate generates over them.");
		enableAmethyst = getBoolean("enableAmethyst", catBlockNatural, true, "Enables tinted glass, amethyst blocks, budding amethyst and amethyst crystals. Also enables the item too.");
		enableMud = getBoolean("enableMud", catBlockNatural, true, "Enables mud, packed mud and mud bricks, as well as the mud brick stairs, slabs and walls.");
//		enableMoss = getBoolean("enableMoss", catBlockNatural, true, "Enables moss blocks and carpets");
		ConfigExperiments.enableCrimsonBlocks = getMovedBoolean("enableCrimsonBlocks", catBlockNatural, "Enables the crimson nylium, wood, and plants. This must be on for the crimson forest biome.\nThe nether wart block is still a separate toggle, but it is always on together with these blocks, because crimson trees need it.");
		ConfigExperiments.enableWarpedBlocks = getMovedBoolean("enableWarpedBlocks", catBlockNatural, "Enables the warped nylium, wood, and plants. This must be on for the warped forest biome.");
		enableBlackstone = getBoolean("enableBlackstone", catBlockMisc, true, "This must be on for the basalt deltas biome to generate unless Netherlicious is installed.");
		enableSoulSoil = getBoolean("enableSoulSoil", catBlockNatural, true, "Not required for the Soul Sand Valley to generate.");
		enableSoulLighting = getBoolean("enableSoulLighting", catBlockNatural, true, "Soul torches and soul lanterns.");
		enableBasalt = getBoolean("enableBasalt", catBlockNatural, true, "This must be on for the basalt deltas biome to generate unless Netherlicious is installed.");
		enableGlowLichen = getBoolean("enableGlowLichen", catBlockNatural, true, "");
		enableGlowBerries = getBoolean("enableGlowBerries", catBlockNatural, true, "");
		if (ConfigExperiments.enableCrimsonBlocks) {
			enableNetherwartBlock = true;
		}

		boolean masterNetherToggle = getBoolean("masterNetherToggle", catBlockNatural, true,
				"Set this to false to easily turn off all Nether blocks. This also turns off the Nether biomes that need them, and keeps other mods from generating the new Nether.\n" +
						"This disables the following toggles: enableCrimsonBlocks, enableWarpedBlocks, enableBlackstone, enableSoulSoil, enableSoulLighting and enableBasalt.\n" +
						"Amethyst geodes use smooth basalt so go to world.cfg to change the outer block to something else or they won't generate.\n" +
						"This also turns off Nether wart blocks even though they are older, because Netherlicious also has those.");

		if (!masterNetherToggle) {
			ConfigExperiments.enableCrimsonBlocks = ConfigExperiments.enableWarpedBlocks = enableNetherwartBlock = enableBlackstone = enableSoulSoil = enableSoulLighting = enableBasalt = false;
		}

//		enableMangroveBlocks = getBoolean("enableMangroveBlocks", catBlockNatural, true, "Enables mangrove wood and all of its wood subtypes, and the roots (+ muddy versions).");
		enableCherryBlocks = getBoolean("enableCherryBlocks", catBlockNatural, true, "Enables cherry wood and all of its wood subtypes.");
		enableBambooBlocks = getBoolean("enableBambooBlocks", catBlockNatural, true, "Enables bamboo wood and all of its wood subtypes, including the bamboo stalks themselves.");

		//Blocks whose textures come from a newer version, see new_block_textures.txt
		enablePaleOakBlocks = getBoolean("enablePaleOakBlocks", catBlockNatural, true, "Enables pale oak wood and all of its wood subtypes.");
		enablePoplarBlocks = getBoolean("enablePoplarBlocks", catBlockNatural, true, "Enables poplar wood and all of its wood subtypes, with its red, orange and yellow leaves.");
		enableSulfur = getBoolean("enableSulfur", catBlockNatural, true, "Enables sulfur and all of its subtypes, potent sulfur and sulfur spikes.");
		enableCinnabar = getBoolean("enableCinnabar", catBlockNatural, true, "Enables cinnabar and all of its subtypes.");
		enableResin = getBoolean("enableResin", catBlockNatural, true, "Enables resin clumps, resin blocks and resin bricks.");
		enableFroglights = getBoolean("enableFroglights", catBlockNatural, true, "");
		enableRootedDirt = getBoolean("enableRootedDirt", catBlockNatural, true, "");
		enablePaleMoss = getBoolean("enablePaleMoss", catBlockNatural, true, "Enables pale moss, pale moss carpets and pale hanging moss.");
		enableBush = getBoolean("enableBush", catBlockNatural, true, "Enables the bush.");
		enableFireflyBush = getBoolean("enableFireflyBush", catBlockNatural, true, "Enables the firefly bush, which attracts fireflies in the dark.");
		enableCactusFlower = getBoolean("enableCactusFlower", catBlockNatural, true, "Enables the cactus flower.");
		enableDryGrass = getBoolean("enableDryGrass", catBlockNatural, true, "Enables short and tall dry grass.");
		enableLeafLitter = getBoolean("enableLeafLitter", catBlockNatural, true, "Enables leaf litter.");
		enableWildflowers = getBoolean("enableWildflowers", catBlockNatural, true, "Enables wildflowers.");
		enableGoldenDandelion = getBoolean("enableGoldenDandelion", catBlockNatural, true, "Enables the golden dandelion. Used on a baby animal it stops it from growing up, used again it lets it grow.");
		enableEyeblossoms = getBoolean("enableEyeblossoms", catBlockNatural, true, "Enables closed and open eyeblossoms, which open at night.");
		enableTorchflower = getBoolean("enableTorchflower", catBlockNatural, true, "Enables the torchflower and its seeds.");
		enablePitcherPlant = getBoolean("enablePitcherPlant", catBlockNatural, true, "Enables the pitcher plant and its pods.");
		enableRedShrub = getBoolean("enableRedShrub", catBlockNatural, true, "Enables the red shrub.");
		enableShelfMushroom = getBoolean("enableShelfMushroom", catBlockNatural, true, "Enables shelf mushrooms.");
		enableDripleaf = getBoolean("enableDripleaf", catBlockNatural, true, "Enables small and big dripleaf.");
		enableSporeBlossom = getBoolean("enableSporeBlossom", catBlockNatural, true, "Enables the spore blossom.");
		enableHangingRoots = getBoolean("enableHangingRoots", catBlockNatural, true, "Enables hanging roots. Tilling rooted dirt drops them.");
		enableIceCaveBlocks = getBoolean("enableIceCaveBlocks", catBlockNatural, true, "Enables brittle ice, ice crystals and icicles.");
		enableCandles = getBoolean("enableCandles", catBlockMisc, true, "Enables candles in all colors. They can be put on cakes.");
		enableHangingSigns = getBoolean("enableHangingSigns", catBlockMisc, true, "Enables hanging signs for all enabled types of wood.");
		enableShelves = getBoolean("enableShelves", catBlockFunc, true, "Enables shelves for all enabled types of wood. They show items and can swap them with the hotbar.");
		enableBell = getBoolean("enableBell", catBlockFunc, true, "");
		enableCampfires = getBoolean("enableCampfires", catBlockFunc, true, "Enables campfires and soul campfires. They cook food without fuel.");
		enableChiseledBookshelf = getBoolean("enableChiseledBookshelf", catBlockFunc, true, "");
		enableCrafter = getBoolean("enableCrafter", catBlockFunc, true, "A block that crafts with a redstone signal.");
		enableDecoratedPot = getBoolean("enableDecoratedPot", catBlockFunc, true, "Also enables pottery sherds.");
		enableMobHeads = getBoolean("enableMobHeads", catBlockMisc, true, "Enables dragon heads and piglin heads.");
		enableGrindstone = getBoolean("enableGrindstone", catBlockFunc, true, "Repairs items and removes enchantments.");
		enableHeavyCore = getBoolean("enableHeavyCore", catBlockMisc, true, "");
		enableLectern = getBoolean("enableLectern", catBlockFunc, true, "");
		enablePowderSnow = getBoolean("enablePowderSnow", catBlockNatural, true, "Also enables its bucket.");
		enableRespawnAnchor = getBoolean("enableRespawnAnchor", catBlockFunc, true, "Sets the spawn point in the Nether. Requires enableCryingObsidian to be craftable.");
		enableScaffolding = getBoolean("enableScaffolding", catBlockMisc, true, "Requires enableBambooBlocks to be craftable.");
		enableStrawBed = getBoolean("enableStrawBed", catBlockFunc, true, "A bed that can only be used once.");
		enableCorals = getBoolean("enableCorals", catBlockNatural, true, "Enables corals, coral fans and coral blocks. They die without water.");
		enableKelp = getBoolean("enableKelp", catBlockNatural, true, "Also enables dried kelp.");
		enableSeagrass = getBoolean("enableSeagrass", catBlockNatural, true, "Bone meal on the ground below water grows it.");
		enableSeaPickle = getBoolean("enableSeaPickle", catBlockNatural, true, "");
		enableConduit = getBoolean("enableConduit", catBlockFunc, true, "Also enables nautilus shells, the heart of the sea and the effect conduit power. Requires enablePrismarine for the frame.");
		enableFrogspawn = getBoolean("enableFrogspawn", catBlockNatural, true, "Can be placed on water. It hatches if frogspawnMob in the entity config is set.");
		enableDriedGhast = getBoolean("enableDriedGhast", catBlockNatural, true, "Becomes hydrated in water. It turns into a mob if driedGhastMob in the entity config is set.");
		enableSnifferEgg = getBoolean("enableSnifferEgg", catBlockNatural, true, "A sniffer hatches from it, unless snifferEggMob in the entity config is another mob.");
		enableTurtleEgg = getBoolean("enableTurtleEgg", catBlockNatural, true, "They hatch if turtleEggMob in the entity config is set.");
		enableSuspiciousBlocks = getBoolean("enableSuspiciousBlocks", catBlockNatural, true, "Enables suspicious sand, suspicious gravel and the brush.");
		enableCreakingHeart = getBoolean("enableCreakingHeart", catBlockNatural, true, "Requires enablePaleOakBlocks to wake up, and enableCreakings to spawn creakings.");
		enableTrialChamberBlocks = getBoolean("enableTrialChamberBlocks", catBlockFunc, true, "Enables the trial spawner, the vault, trial keys, the ominous bottle and the effects bad omen and trial omen.");
		enableNewCommandBlocks = getBoolean("enableNewCommandBlocks", catBlockFunc, true, "Enables chain command blocks and repeating command blocks.");
		enableStructureBlocks = getBoolean("enableStructureBlocks", catBlockFunc, true, "Enables structure blocks, structure voids and jigsaw blocks. Only operators in creative mode can use them.");
		enableTestBlocks = getBoolean("enableTestBlocks", catBlockFunc, true, "Enables test blocks and test instance blocks. Requires enableStructureBlocks. Only operators in creative mode can use them.");
		enableUncarvedPumpkin = getBoolean("enableUncarvedPumpkin", catBlockNatural, true, "The pumpkin without a face. Shears carve it.");
		enableReinforcedDeepslate = getBoolean("enableReinforcedDeepslate", catBlockNatural, true, "");
		enableInfestedDeepslate = getBoolean("enableInfestedDeepslate", catBlockNatural, true, "Requires enableDeepslate.");
		enableChiseledSoulshale = getBoolean("enableChiseledSoulshale", catBlockNatural, true, "");
		enablePackedIceBricks = getBoolean("enablePackedIceBricks", catBlockMisc, true, "Also enables their stairs, slabs, walls and the chiseled packed ice.");
		enableSnowBricks = getBoolean("enableSnowBricks", catBlockMisc, true, "Also enables their stairs, slabs and walls.");
		enableWoolStairsAndSlabs = getBoolean("enableWoolStairsAndSlabs", catBlockMisc, true, "");
		enableConcreteStairsAndSlabs = getBoolean("enableConcreteStairsAndSlabs", catBlockMisc, true, "Requires enableConcrete.");
		enableDriedKelpBlock = getBoolean("enableDriedKelpBlock", catBlockMisc, true, "");
		enableLodestone = getBoolean("enableLodestone", catBlockMisc, true, "A compass that is used on it becomes a lodestone compass, if enableLodestoneCompass is on. Without that it is only decorative.");

		// Check if we enable wood variants at all. Used by blocks where all the wood is 1 ID
		woodVariants = ConfigExperiments.enableCrimsonBlocks || ConfigExperiments.enableWarpedBlocks || ConfigExperiments.enableMangroveBlocks || enableCherryBlocks || enableBambooBlocks || enablePaleOakBlocks || enablePoplarBlocks;

//		enableSculk = getBoolean("enableSculk", catBlockNatural, true, "Enables sculk-related blocks.");

		//Function Blocks
		enableIronTrapdoor = getBoolean("enableIronTrapdoor", catBlockFunc, true, "");
		enableSponge = getBoolean("enableSponge", catBlockFunc, true, "");
		enableBubbleColumns = getBoolean("enableBubbleColumns", catBlockFunc, true, "Bubble columns generated by soul sand (upward) and magma blocks (downward) underwater.");
		enableVanillaDoors = getBoolean("enableVanillaDoors", catBlockFunc, true, "Enables variant doors for materials available natively in Minecraft 1.7");
		enableNewDoors = getBoolean("enableNewDoors", catBlockFunc, true, "Enables variant doors for materials available in Minecraft after 1.7");
		enableVanillaTrapdoors = getBoolean("enableVanillaTrapdoors", catBlockFunc, true, "Enables variant trapdoors for materials available natively in Minecraft 1.7");
		enableNewTrapdoors = getBoolean("enableNewTrapdoors", catBlockFunc, true, "Enables variant trapdoors for materials available in Minecraft after 1.7");
		enableSlimeBlock = getBoolean("enableSlimeBlock", catBlockFunc, true, "Just bouncy, does not pull blocks.");
		enableVanillaWoodRedstone = getBoolean("enableVanillaWoodRedstone", catBlockFunc, true, "Enables wood variant buttons and pressure plates for wood available natively in Minecraft 1.7");
		enableNewWoodRedstone = getBoolean("enableNewWoodRedstone", catBlockFunc, true, "Enables wood variant buttons and pressure plates for wood available in Minecraft after 1.7");
		enableBarrel = getBoolean("enableBarrel", catBlockFunc, true, "");
		enableCoopersMallet = getBoolean("enableCoopersMallet", catBlockFunc, true, "Adds a mallet that converts a chest into a barrel in place, and back, keeping the inventory. Requires enableBarrel.");
		enableSmoker = getBoolean("enableSmoker", catBlockFunc, true, "Will attempt to seek and auto-add recipes to itself. Look at ConfigFunctions.cfg \"autoAddSmoker\" for more info.\nCompatible with CraftTweaker. In the same way that you'd use furnace.addRecipe or furnace.remove, you can use \"mods.etfuturum.smoker\" instead of \"furnace\".");
		enableBlastFurnace = getBoolean("enableBlastFurnace", catBlockFunc, true, "Will attempt to seek and auto-add recipes to itself. Look at ConfigFunctions.cfg \"autoAddBlastFurance\" for more info.\nCompatible with CraftTweaker. In the same way that you'd use furnace.addRecipe or furnace.remove, you can use \"mods.etfuturum.blastFurnace\" instead of \"furnace\".");
		enableVanillaSigns = getBoolean("enableVanillaSigns", catBlockFunc, true, "Enables variant signs for materials available natively in Minecraft 1.7");
		enableNewSigns = getBoolean("enableNewSigns", catBlockFunc, true, "Enables wood variant signs for materials available in Minecraft after 1.7");
		enableLavaCauldrons = getBoolean("enableLavaCauldrons", catBlockFunc, true, "Allow lava buckets to fill cauldrons");
		enableShulkerBoxes = getBoolean("enableShulkerBoxes", catBlockFunc, true, "If Shulkers are disabled, a custom recipe will be required to obtain Shulker shells.");
		enablePotionCauldron = getBoolean("enablePotionCauldron", catBlockFunc, true, "A port of potion cauldrons from Bedrock Edition. Used to make tipped arrows and store potions.");
		//Note the above option has an extra check in preInit to ensure Iron Chests is loaded. We can't do this here because Loader doesn't even exist yet since we initialize these configs while Mixins and ASM are being applied.
		enableStonecutter = getBoolean("enableStonecutter", catBlockFunc, true, "Cuts stone and copper into stairs, slabs, walls and other shapes, often for less than on the crafting table. Compatible with CraftTweaker, the functions are \"mods.etfuturum.stonecutter.addRecipe(output, input)\" and \"mods.etfuturum.stonecutter.remove(output)\".");
		enableSmithingTable = getBoolean("enableSmithingTable", catBlockFunc, true, "If this is disabled, netherite items will not be craftable unless added by CraftTweaker. This introduces the smithing GUI from versions prior to 1.20, or the one with templates if enableSmithingTemplates is on. It is compatible with CraftTweaker." +
				"\nThe mod prefix is \"mods.etfuturum.smithingTable\", and the functions are \"addRecipe\" or \"addRecipeNoNBT\". \"addRecipe\" will copy all NBT data from the first slot to the output. (and damage if the first slot and output are damageable items) You can remove recipes using the \"remove\" function and an ItemStack." +
				"\nCurrently CraftTweaker support is limited, so some features from CraftTweaker may not work. .noReturn() and .anyDamage().onlyDamaged() are known to not work." +
				"\nHowever anyDamage() by itself does work, and is required for tool inputs to actually copy their damage over to the output." +
				"\nExamples:" +
				"\nmods.etfuturum.smithingTable.addRecipe(<IC2:itemToolBronzeSword>, <minecraft:iron_sword>.anyDamage(), <ore:ingotBronze>); //(Use \"ingotBronze\" on iron sword to convert it to a bronze sword)" +
				"\nmods.etfuturum.smithingTable.addRecipeNoNBT(<etfuturum:sponge:1>, <minecraft:sponge>, <minecraft:water_bucket>); //Take a vanilla sponge and a water bucket, you will get an Et Futurum Requiem wet sponge.");
		enableFletchingTable = getBoolean("enableFletchingTable", catBlockFunc, true, "Currently DOES NOT HAVE ANY FUNCTIONALITY. Decoration ONLY!");
		enableComposter = getBoolean("enableComposter", catBlockFunc, true, "Allows certain items to be composted, which has a chance of adding a layer to the compost bin. Once full, bone meal may be harvested. It is compatible with CraftTweaker." +
				"\nA value greater than 100 can add more than one layer to the composter. (The composter has 6 layers so max value is 600) EG 150 = 1 layer guaranteed and a 50% chance to fill another layer. And 600 = instantly fill the whole composter, or any remaining layers." +
				"\nThe mod prefix is \"mods.etfuturum.composting\", and the function is \"addCompostable\" and an ItemStack or OreDictionary tag, then an integer for how likely the item is to add a compost layer. 100 = 100%, or guaranteed. You can remove compostables using the \"remove\" function and an ItemStack or an OreDictionary tag." +
				"\nYou can use the \"removeAll\" function to remove all composting recipes, if you wanted to overhaul the composter's useage." +
				"\nExamples:" +
				"\nmods.etfuturum.composting.addCompostable(<minecraft:planks:*>, 100); //(Makes all planks have a 100% chance to fill one layer.)" +
				"\nmods.etfuturum.composting.addCompostable(<minecraft:bedrock>, 150); //(Makes bedrock fill one layer and have a 50% chance to fill another layer.)" +
				"\nmods.etfuturum.composting.remove(<minecraft:leaves:*>); //(Removes all leaves as a compostable item)" +
				"\n\nAdditionally the bone meal drop when harvesting a full composting bin can be changed. It drops one item from the \"composting\" loot table, and can be modified with CraftTweaker's \"addChestLoot\" function." +
				"\nBy default bone meal is the only item in this loot table, with a weight of 10. You can learn more about CraftTweaker loot table modification here: https://www.mcdrama.net/archiveformal/MineTweaker3/wiki/tutorials/1710/loot_and_seeds.html"
		);
		enableCartographyTable = getBoolean("enableCartographyTable", catBlockFunc, true, "Zooms maps out with one paper, copies them with an empty map and locks them with a glass pane, so that they no longer change.");
		enableExplorationMaps = getBoolean("enableExplorationMaps", catItemMisc, true, "Maps that lead to structures, in the chests of structures and sold by cartographers (that needs enableVillagerJobs). This mod only finds ocean monuments, VitaGenesis finds the other structures.");
		enableLoom = getBoolean("enableLoom", catBlockFunc, true, "Puts patterns on banners with one dye each. It is only decorative if enableBanners is off. The recipes on the crafting table still work.");
		enableDyedBeds = getBoolean("enableDyedBeds", catBlockFunc, true, "Ability to craft differently colored beds out of wool. Mixed wool colors = red bed");

		enableEnchantingTable = getBoolean("enableNewEnchantingTable", catBlockFunc, true, "Uses lapis as payment and has enchant previews and adjusted level costs. Requires tile entity replacement to be enabled in \"function.cfg\". It is compatible with CraftTweaker for adding and removing fuels." +
				"\nThe mod prefix is \"mods.etfuturum.enchantingFuel\", and the function is \"addFuel\" and an ItemStack or OreDictionary tag. You can remove fuels using the \"remove\" function and an ItemStack or an OreDictionary tag." +
				"\nExamples:" +
				"\nmods.etfuturum.enchantingFuel.addFuel(<etfuturum:amethyst_shard>); //(Adds amethyst shards as an enchanting fuel)" +
				"\nmods.etfuturum.enchantingFuel.remove(<minecraft:dye:4>); //(Removes lapis lazuli as an enchanting fuel)");
		enableAnvil = getBoolean("enableNewAnvil", catBlockFunc, true, "Enables new anvil behavior, such as less expensive item renaming");
		enableBrewingStands = getBoolean("enableNewBrewingStand", catBlockFunc, true, "Makes the brewing stand have a fuel slot like in 1.9+. The fuel slot is compatible with CraftTweaker and takes blaze powder by default. Blaze powder can brew 30 potion cycles." +
				"\nThe mod prefix is \"mods.etfuturum.brewingFuel\", and the function is \"addFuel\" and an ItemStack or OreDictionary tag, then an integer for how many brew cycles. (Any brewing, regardless of if 1 or all 3 slots are filled, is still one \"cycle\") You can remove fuels using the \"remove\" function and an ItemStack or an OreDictionary tag." +
				"\nExamples:" +
				"\nmods.etfuturum.brewingFuel.addFuel(<minecraft:gunpowder>, 10); //(Makes gunpowder have 10 brewing cycles)" +
				"\nmods.etfuturum.brewingFuel.remove(<minecraft:blaze_powder>); //(Removes blaze powder as a brewing fuel)");
		enableColourfulBeacons = getBoolean("enableNewBeacon", catBlockFunc, true, "Beacon beam can be colored using stained glass");
		enableInvertedDaylightSensor = getBoolean("enableInvertedSensor", catBlockFunc, true, "Inverted Daylight Sensor");
		enableOldBaseDaylightSensor = getBoolean("enableOldBaseDaylightSensor", catBlockFunc, false, "Enable the old Et Futurum daylight sensor block. Should be enabled if you still have the old Et Futurum copy of the non-inverted daylight detector that need to be converted.");

		enableTarget = getBoolean("enableTarget", catBlockFunc, true, "Enables target block from 1.16");

		//Misc Blocks
		enableVanillaFences = getBoolean("enableVanillaFences", catBlockMisc, true, "Enables variant fences for materials available natively in Minecraft 1.7");
		enableNewFences = getBoolean("enableNewFences", catBlockMisc, true, "Enables variant fences for materials available in Minecraft after 1.7");
		enableVanillaGates = getBoolean("enableVanillaGates", catBlockMisc, true, "Enablesvariant gates for materials available natively in Minecraft 1.7");
		enableNewGates = getBoolean("enableNewGates", catBlockMisc, true, "Enables variant gates for materials available in Minecraft after 1.7");
		enableBanners = getBoolean("enableBanners", catBlockMisc, true, "");
		enableConcrete = getBoolean("enableConcrete", catBlockMisc, true, "");
		enableStrippedLogs = getBoolean("enableStrippedLogs", catBlockMisc, true, "Enables stripped log blocks");
		enableBarkLogs = getBoolean("enableBarkLogs", catBlockMisc, true, "Enables log blocks with bark on all sides");
		enableLantern = getBoolean("enableLantern", catBlockMisc, true, "");
		enableSmoothStone = getBoolean("enableSmoothStone", catBlockMisc, true, "");
		enableSmoothSandstone = getBoolean("enableSmoothSandStone", catBlockMisc, true, "");
		enableSmoothQuartz = getBoolean("enableSmoothQuartz", catBlockMisc, true, "");
		enableQuartzBricks = getBoolean("enableQuartzBricks", catBlockMisc, true, "");
		enableExtraVanillaSlabs = getBoolean("enableExtraVanillaSlabs", catBlockMisc, true, "Slabs for vanilla blocks: stone, mossy stone brick, mossy cobble, cut sandstone");
		enableExtraVanillaStairs = getBoolean("enableExtraVanillaStairs", catBlockMisc, true, "Stairs for vanilla blocks: stone, mossy stone brick, mossy cobble");
		enableExtraVanillaWalls = getBoolean("enableExtraVanillaWalls", catBlockMisc, true, "Stairs for vanilla blocks: stone brick, mossy stone brick, sandstone, brick, nether brick");
		enableGlazedTerracotta = getBoolean("enableGlazedTerracotta", catBlockMisc, true, "");
		enableBarrier = getBoolean("enableBarrier", catBlockMisc, true, "A solid, indestructible and invisible block. Can be seen when holding it in Creative mode.");
		enableLightBlock = getBoolean("enableLightBlock", catBlockMisc, true, "Invisible light blocks. Only has a selection box when held, right click to change light level. Otherwise functionally identical to air and can be replaced by placing blocks into it. Invisible, but can be seen when holding it in Creative mode.");
		enableChain = getBoolean("enableChain", catBlockMisc, true, "");
		enableHoney = getBoolean("enableHoney", catBlockMisc, true, "Enables honey blocks, honeycomb blocks, honeycombs, and honey bottles. See entities.cfg for toggling bee nests, beehives, and bees.");

		//Misc Items
		enableMutton = getBoolean("enableMutton", catItemMisc, true, "");
		enableBeetroot = getBoolean("enableBeetroot", catItemMisc, true, "");
		enableIronNugget = getBoolean("enableIronNugget", catItemMisc, true, "");
		enableTippedArrows = getBoolean("enableTippedArrows", catItemMisc, true, "");
		enableSpectralArrows = getBoolean("enableSpectralArrows", catItemMisc, true, "Arrows that make what they hit glow for ten seconds. Also enables the glowing effect, which shows an outline that can be seen through walls.");
		enableCrossbow = getBoolean("enableCrossbow", catItemMisc, true, "It takes arrows from the inventory. To load it with a firework, put this in the offhand (Backhand mod) or in the hotbar slot beside the crossbow. Pillagers use it.");
		enableTrident = getBoolean("enableTrident", catItemMisc, true, "A weapon that can also be thrown. There is no recipe, only drowned have it.");
		enableMace = getBoolean("enableMace", catItemMisc, true, "A weapon that does more damage the further its user falls before the hit. It is made of a heavy core and a breeze rod, so the recipe needs breezes and heavy cores.");
		enableSpears = getBoolean("enableSpears", catItemMisc, true, "Weapons with a long reach. Hold the attack button to jab everyone in a line. Hold the use button to keep the spear forward: the faster you move, for example on a horse, the more damage it does. Zombies, husks, piglins and riders use them.");
		enableLodestoneCompass = getBoolean("enableLodestoneCompass", catItemMisc, true, "Points to the lodestone it was used on, in the same dimension. Requires enableLodestone.");
		enableBannerPatterns = getBoolean("enableBannerPatterns", catItemMisc, true, "Items for the loom with the patterns that are not in its list. They are not used up. Requires enableBanners and enableLoom.");
		enableSmithingTemplates = getBoolean("enableSmithingTemplates", catItemMisc, true, "Gives the smithing table a third slot and adds the 18 templates that decorate armor, and the one for netherite. Requires enableSmithingTable.");
		enableShield = getBoolean("enableShield", catItemMisc, true, "Stops all damage from the front while it is used. It works in the main hand, and in the off hand if a mod like Backhand adds one. Banners can be put on it.");
		enableBundles = getBoolean("enableBundles", catItemMisc, true, "Bundles in 17 colors hold as many items as one stack, of any kinds. The mouse wheel selects what to take out.");
		enableSpyglass = getBoolean("enableSpyglass", catItemMisc, true, "Shows what is far away while it is used.");
		enableRecoveryCompass = getBoolean("enableRecoveryCompass", catItemMisc, true, "Points to where the player last died, in the same dimension. It is made of echo shards, see echoShardChestWeight.");
		enableDebugStick = getBoolean("enableDebugStick", catItemMisc, true, "Changes the metadata of blocks. It only works for operators in creative mode. Some blocks of other mods may not expect every value.");
		netheriteUpgradeNeedsTemplate = getBoolean("netheriteUpgradeNeedsTemplate", catItemMisc, true, "Upgrading diamond gear to netherite uses up a netherite upgrade template, as in new versions. It is in the chests of bastions, which VitaGenesis generates, and of nether fortresses, see netheriteTemplateChestWeight. Seven diamonds and netherrack make a copy of it. Requires enableSmithingTemplates.");
		trimModdedArmor = getBoolean("trimModdedArmor", catItemMisc, false, "Armor of other mods can be decorated with smithing templates too. If it has a model of its own the decoration can look wrong.");
		enableCopperEquipment = getBoolean("enableCopperEquipment", catItemMisc, true, "Copper tools, weapons and armor, between stone or leather and iron. They are made and repaired with any copper ingot.");
		enableMissingSpawnEggs = getBoolean("enableMissingSpawnEggs", catItemMisc, true, "Spawn eggs for the mobs of 1.7.10 that have none: donkey, mule, skeleton and zombie horse, wither skeleton, iron and snow golem, wither and ender dragon. They are only in the creative inventory.");
		enableHorseArmors = getBoolean("enableHorseArmors", catItemMisc, true, "Leather, copper and netherite armor for horses. Leather can be dyed. Copper has no recipe.");
		enableGearSmelting = getBoolean("enableGearSmelting", catItemMisc, true, "Iron, chain, gold and copper equipment can be smelted into one nugget.");
		enableLingeringPotions = getBoolean("enableLingeringPotions", catItemMisc, true, "");
		enableRawOres = getBoolean("enableRawOres", catItemMisc, true, "If true, vanilla and Et Futurum copper ores will drop raw ore items.");

		enableTotemUndying = getBoolean("enableTotemUndying", catItemMisc, true, "");
		enableSuspiciousStew = getBoolean("enableSuspiciousStew", catItemMisc, true, "");
		enableNewDyes = getBoolean("enableNewDyes", catItemMisc, true, "");
		enableNewPaintings = getBoolean("enableNewPaintings", catItemMisc, true, "Adds the paintings of newer versions, and items for the creative inventory that always place the same one. When a painting is placed, only the biggest ones that fit can be chosen, like in newer versions.");

		enablePigstep = getBoolean("enablePigstep", catItemMisc, true, "Appears in Nether fortress chest loot.");
		enableOtherside = getBoolean("enableOtherside", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enablePrecipice = getBoolean("enablePrecipice", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enableCreatorMusicBox = getBoolean("enableCreatorMusicBox", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enableCreator = getBoolean("enableCreator", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enableTears = getBoolean("enableTears", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enableLavaChicken = getBoolean("enableLavaChicken", catItemMisc, true, "Appears only when zombie juvenile variant riding a chicken.");
		enableRelic = getBoolean("enableRelic", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enableBounce = getBoolean("enableBounce", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enableFlurry = getBoolean("enableFlurry", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");
		enable5 = getBoolean("enable5", catItemMisc, true, "Appears in stronghold corridor and dungeon chests.");

		//Equipment Items
		netheriteToolDurability = getInt("netheriteToolDurability", catItemEquipment, 2031, 1, Integer.MAX_VALUE, "");
		netheriteEnchantability = getInt("netheriteEnchantability", catItemEquipment, 15, 1, Integer.MAX_VALUE, "");
		netheriteHarvestLevel = getInt("netheriteHarvestLevel", catItemEquipment, 4, 0, Integer.MAX_VALUE, "Netherite harvest level, Diamond is 3");
		netheriteSpeed = getFloat("netheriteSpeed", catItemEquipment, 9.0f, 0.1f, Float.MAX_VALUE, "Nethherite mining speed, Diamond is 8.0");
		netheriteDamageBase = getFloat("netheriteDamageBase", catItemEquipment, 4.0f, 0.0f, Float.MAX_VALUE, "Netherite base damage, Diamond is 3.0");
		netheriteArmourDurabilityFactor = getInt("netheriteArmourDurabilityFactor", catItemEquipment, 37, 1, Integer.MAX_VALUE, "Used by the game to generate the durability value for the armor set. The higher the better.");
		netheritePickaxeDurability = getInt("netheritePickaxeDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Pickaxe Durability, -1 to use netheriteToolDurability");
		netheriteSwordDurability = getInt("netheriteSwordDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Sword Durability, -1 to use netheriteToolDurability");
		netheriteHoeDurability = getInt("netheriteHoeDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Hoe Durability, -1 to use netheriteToolDurability");
		netheriteAxeDurability = getInt("netheriteAxeDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Axe Durability, -1 to use netheriteToolDurability");
		netheriteSpadeDurability = getInt("netheriteSpadeDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Shovel Durability, -1 to use netheriteToolDurability");
		netheriteHelmetDurability = getInt("netheriteHelmetDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Helmet Durability, -1 to no override");
		netheriteChestplateDurability = getInt("netheriteChestplateDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Chestplate Durability, -1 for no override");
		netheriteLeggingsDurability = getInt("netheriteLeggingsDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Leggings Durability, -1 for no override");
		netheriteBootsDurability = getInt("netheriteBootsDurability", catItemEquipment, -1, -1, Integer.MAX_VALUE, "Override Netherite Boots Durability, -1 for no override");
		netheriteHelmetProtection = getInt("netheriteHelmetProtection", catItemEquipment, 3, 1, Integer.MAX_VALUE, "Netherite Helmet Protection");
		netheriteChestplateProtection = getInt("netheriteChestplateProtection", catItemEquipment, 8, 1, Integer.MAX_VALUE, "Netherite Chestplate Protection");
		netheriteLeggingsProtection = getInt("netheriteLeggingsProtection", catItemEquipment, 6, 1, Integer.MAX_VALUE, "Netherite Leggings Protection");
		netheriteBootsProtection = getInt("netheriteBootsProtection", catItemEquipment, 3, 1, Integer.MAX_VALUE, "Netherite Boots Protection");

		//Entity Items
		enableArmourStand = getBoolean("enableArmorStand", catItemEntity, true, "");
		enableGlowItemFrames = getBoolean("enableGlowItemFrames", catItemEntity, true, "Item frames whose item or map is bright in the dark. They are made with a glow ink sac, so the recipe needs glow squids.");
		enableCushions = getBoolean("enableCushions", catItemEntity, true, "Cushions in all 16 colors, which players can put on blocks and sit on. They are made of wool slabs, or of carpets if those are disabled.");
		enableNewBoats = getBoolean("enableNewBoats", catItemEntity, true, "New boats from 1.9+, including the new rowing sounds. All vanilla wood variants included.");

		replaceOldBoats = getBoolean("replaceOldBoats", catItemEntity, true, "If true, old boats will be replaced with the new oak boat and the item sprite will also be changned. False means the new and old boat and item for it exists separately, and the new boats will use a wooden shovel in their crafting recipe. If this is enabled, a boat that has an entity in it will not be replaced until the entity gets out.\nTHIS WILL NOT WORK PROPERLY WITH BETTER BOATS INSTALLED");
		newBoatMaxLandSpeed = getFloat("newBoatMaxLandSpeed", catItemEntity, 0.986F, 0.1F, 1, "The maximum speed a boat can travel by while on land. This option exists because boats are very very fast when travelling on slippery blocks. Land speed = 0.6, Regular/Packed Ice Speed = 0.98, Packed Ice Speed = 0.986. Anything smaller than 0.6 is really, REALLY slow on land.\nThe speed values are just block slipperiness values, and are averaged by the slippery blocks around the bottom of the boat. This option does nothing to old boats.");
		newBoatSpeed = getFloat("newBoatSpeed", catItemEntity, 1F, 0.1F, 2, "The speed multiplier for boats while in water. Use this if you want to make the boats faster or slower. 1 = no speed change");
		newBoatPassengerSeat = getBoolean("newBoatPassengerSeat", catItemEntity, true, "If disabled, only one person can sit in the new boat at a time. The new seat is actually an invisible entity that follows new boats.");
		Property newBoatEntityBlacklistProp = get(catItemEntity, "newBoatEntityBlacklist", new String[]{});
		newBoatEntityBlacklistProp.comment = "What entities shouldn't be able to sit in the boat? This is ONLY for new boats. You can either provide an entity ID (modid.entityid, for vanilla entities type just entity ID), or search for a string in the classpath (classpath:stringtofind).\nSeparate entries in the list by a new line. Note that players can always sit even if blacklisted, and some entities, like horses, water mobs or nonliving entities, will never be allowed to sit in boats.\nIt's a little hard to explain, a more detailed explanation and list of examples can be found here: https://gist.github.com/Roadhog360/0a9975d113217e65cc6b06c494454e4f";
		newBoatEntityBlacklist = newBoatEntityBlacklistProp.getStringList();
		newBoatEntityBlacklistAsWhitelist = getBoolean("newBoatEntityBlacklistAsWhitelist", catItemEntity, false, "Treat the entity blacklist as a whitelist, ONLY entities matching that criteria will be allowed.");

		//      endGatewaySpawnColor = getInt("endGatewaySpawnColor", catAbandoned, 2, 0, 15, "The color of the end gateway beam when the gateway first appears.");
//      endGatewayEntryColor = getInt("endGatewayEntryColor", catAbandoned, 2, 0, 15, "The color of the end gateway beam when an entity enters it. Originally, this value was 4 (yellow) before version 1.11.");

		needsModernTextures = enableCopper || ConfigExperiments.enableLightningRod || enableCalcite || enablePaleOakBlocks || enablePoplarBlocks || enableSulfur || enableCinnabar || enableResin || enableFroglights || enableRootedDirt || enablePaleMoss
				|| enableReinforcedDeepslate || enableChiseledSoulshale || enablePackedIceBricks || enableSnowBricks || enableDriedKelpBlock || ConfigExperiments.enableSculk
				|| enableBush || enableFireflyBush || enableCactusFlower || enableDryGrass || enableLeafLitter || enableWildflowers || enableGoldenDandelion || enableEyeblossoms
				|| enableTorchflower || enablePitcherPlant || enableRedShrub || enableShelfMushroom || enableDripleaf || enableSporeBlossom || enableHangingRoots || enableIceCaveBlocks
				|| enableCandles || enableHangingSigns || enableShelves || enableBell || enableCampfires || enableChiseledBookshelf || enableCrafter || enableDecoratedPot
				|| enableMobHeads || enableGrindstone || enableHeavyCore || enableLectern || enablePowderSnow || enableRespawnAnchor || enableScaffolding || enableStrawBed
				|| enableCorals || enableKelp || enableSeagrass || enableSeaPickle || enableConduit
				|| enableFrogspawn || enableDriedGhast || enableSnifferEgg || enableTurtleEgg || enableSuspiciousBlocks || enableCrossbow || enableTrident || enableMace || enableSpears || enableLodestoneCompass || enableShield || enableBundles || enableSpyglass || enableRecoveryCompass || enableStonecutter || enableCartographyTable || enableExplorationMaps || enableLoom || enableSmithingTemplates || enableCopperEquipment || enableHorseArmors || enableMissingSpawnEggs || enableCreakingHeart || enableTrialChamberBlocks
				|| enableNewCommandBlocks || enableStructureBlocks || enableTestBlocks
				|| enableSpectralArrows || enableGlowItemFrames || enableCushions || enableBounce || enableFlurry;
	}

	@Override
	protected void initValues() {
		if (!ModsList.IRON_CHEST.isLoaded()) {
			ConfigModCompat.shulkerBoxesIronChest = false;
			ConfigModCompat.barrelIronChest = false;
		}
	}
}
