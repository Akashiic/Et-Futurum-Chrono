package ganymedes01.etfuturum.configuration.configs;

import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.api.mappings.RegistryMapping;
import ganymedes01.etfuturum.compat.ExternalContent;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.world.end.biome.NewEndBiomes;
import ganymedes01.etfuturum.world.overworld.biome.NewOverworldBiomes;
import net.minecraft.block.Block;
import net.minecraftforge.common.config.Property;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.WordUtils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ConfigWorld extends ConfigBase {

	public static boolean enableNewNether;
	public static boolean enableNewOverworldBiomes;

	public static String fossilBlockID;
	public static String amethystOuterBlockID;
	public static String amethystMiddleBlockID;
	public static RegistryMapping<Block> fossilBlock;
	public static RegistryMapping<Block> amethystOuterBlock;
	public static RegistryMapping<Block> amethystMiddleBlock;

	public static boolean enableDmgIndicator;
	public static boolean endFlashes;
	public static boolean modernEndAmbientColor;
	public static boolean modernLightmapGamma;
	public static boolean modernBlockLightTint;
	public static boolean modernNightVision;
	public static boolean netherFog;
	public static boolean endFog;
	public static boolean lavaFog;
	public static boolean netherParticles;
	public static boolean enableAirDebris;
	public static int debrisMax = 3;
	public static int maxNetherGoldPerCluster;
	public static int maxMagmaPerCluster;
	public static int maxCopperPerCluster;
	public static int deepslateGenerationMode;
	public static int maxDeepslatePerCluster;
	public static int deepslateMaxY;
	public static boolean deepslateReplacesStones;
	public static boolean deepslateReplacesDirt;
	public static boolean enableFossils;
	public static int maxTuffPerCluster;
	public static int[] fossilDimensionBlacklist;
	public static boolean fossilDimensionBlacklistAsWhitelist;
	public static int tileReplacementMode;
	public static int maxStonesPerCluster;
	public static int smallDebrisMax = 2;
	public static boolean enableOceanMonuments;
	public static boolean enableShipwrecks;
	public static int shipwreckRarity;
	public static boolean enableRuinedPortals;
	public static int ruinedPortalRarity;
	public static int[] deepslateLayerDimensionBlacklist;
	public static boolean deepslateLayerDimensionBlacklistAsWhitelist;
	public static int[] replaceAllStoneWithDeepslateDimensionWhitelist;
	public static boolean enableExtraMesaGold;
	public static boolean enableMesaMineshaft;
	public static boolean enableCoarseDirtReplacement;
	public static boolean enableAmethystGeodes;
	public static int buddingAmethystMode;
	public static int amethystRarity;
	public static int amethystMaxY;
	public static int[] amethystDimensionBlacklist;
	public static boolean amethystDimensionBlacklistAsWhitelist;
	public static int cherryTreeRarity;
	public static int mangroveTreeRarity;
	public static int dripstoneClusterRarity;
	public static int paleOakTreeRarity;
	public static int poplarTreeRarity;

	public static boolean paleOakResin;
	public static int magmaCubeFroglightChance;
	public static int sculkCatalystChestWeight;
	public static int ancientSeedChestWeight;
	public static int potterySherdChestWeight;
	public static int bellChestWeight;
	public static int snifferEggChestWeight;
	public static int heavyCoreChestWeight;
	public static int heartOfTheSeaChestWeight;
	public static int nautilusArmorChestWeight;
	public static int smithingTemplateChestWeight;
	public static int netheriteTemplateChestWeight;
	public static int echoShardChestWeight;
	public static boolean zombiePigmanPiglinHead;
	public static boolean bambooWorldgen;

	public static int crimsonForestID;
	public static int warpedForestID;
	public static int soulSandValleyID;
	public static int basaltDeltasID;
	/**
	 * By their names in newer versions
	 */
	public static final Map<String, Integer> newOverworldBiomeIDs = new HashMap<>();
	public static final Map<String, Integer> newEndBiomeIDs = new HashMap<>();


	public static boolean oldHuskSpawning;
	public static boolean oldStraySpawning;

	public static final String catClient = "client";
	public static final String catGeneration = "generation";
	public static final String catBiomes = "biomes";
	public static final String catMisc = "miscellaneous";
	public static final String catSurvivalSources = "temporary_survival_sources";

	public ConfigWorld(File file) {
		super(file);
		setCategoryComment(catClient, "Client-side only effects.");
		setCategoryComment(catGeneration, "Generation settings.");
		setCategoryComment(catBiomes, "Biome ID settings. These do not disable the respective blocks, go to blocksitems.cfg to disable their blocks.");
		setCategoryComment(catMisc, "For things that affect the world but don't belong in any other category.");
		setCategoryComment(catSurvivalSources, "Ways to get blocks in survival that come from mobs or structures which are not in the mod yet. They will be replaced when the real sources are added.");

		configCats.add(getCategory(catClient));
		configCats.add(getCategory(catGeneration));
		configCats.add(getCategory(catBiomes));
		configCats.add(getCategory(catMisc));
		configCats.add(getCategory(catSurvivalSources));
	}

	@Override
	protected void syncConfigOptions() {
		enableDmgIndicator = getBoolean("enableDmgIndicator", catClient, true, "Heart Damage Indicator");

		endFlashes = getBoolean("endFlashes", catClient, true, "Allow The End dimension to have periodic flashes of light in the sky");
		modernEndAmbientColor = getBoolean("modernEndAmbientColor", catClient, true, "Rebuild The End's lightmap to match modern Minecraft.");
		modernLightmapGamma = getBoolean("modernLightmapGamma", catClient, true, "Replaces the vanilla brightness-slider curve with the modern hue and saturation preserving one.");
		modernBlockLightTint = getBoolean("modernBlockLightTint", catClient, true, "Adjust block light color and gradient to match modern Minecraft.");
		modernNightVision = getBoolean("modernNightVision", catClient, true, "Adjust night vision to match modern Minecraft.");
		netherFog = getBoolean("netherFog", catClient, true, "Each biome of the Nether has the color of fog of newer versions, and the fog always ends at 96 blocks no matter the render distance.");
		endFog = getBoolean("endFog", catClient, true, "Fog of the End like in newer versions: only as far as the render distance, and up to 96 blocks during the fight against the dragon. Before, it always ended at half of the render distance.");
		lavaFog = getBoolean("lavaFog", catClient, true, "See as far inside of lava as in newer versions: almost nothing, or up to 5 blocks with fire resistance.");
		netherParticles = getBoolean("netherParticles", catClient, true, "Spores and ashes in the air of the biomes of the Nether.");
		enableAirDebris = getBoolean("enableAirDebris", catGeneration, false, "Can ancient debris generate next to air?");
		maxStonesPerCluster = getInt("maxStonesPerCluster", catGeneration, 32, 0, 64, "Max vein size for Granite/Andesite/Diorite blocks in a cluster");
		smallDebrisMax = getInt("smallDebrisMax", catGeneration, 2, 0, 64, "The max vein size for the first, typically smaller debris veins which generate from Y 8 to 119");
		debrisMax = getInt("debrisMax", catGeneration, 3, 0, 64, "The max vein size for the second, typically bigger debris veins, which generate from Y 8 to 24");
		maxNetherGoldPerCluster = getInt("maxNetherGoldPerCluster", catGeneration, 10, 0, 64, "Max vein size for nether gold ore blocks in a cluster");
		maxMagmaPerCluster = getInt("maxMagmaPerCluster", catGeneration, 33, 0, 64, "Max vein size for magma blocks in a cluster");
		maxCopperPerCluster = getInt("copperClusterSize", catGeneration, 8, 0, 64, "Max vein size for copper ore blocks in a cluster");
		maxDeepslatePerCluster = getInt("deepslateClusterSize", catGeneration, 64, 0, 128, "If deepslateGenerationMode is set to 1, this value is used to determine how big the clusters are. Otherwise this value is unused.");
		deepslateMaxY = getInt("deepslateMaxY", catGeneration, 22, 0, 255, "How high up deepslate and tuff goes. If deepslateGenerationMode is 0, all stone up to this y level (with a scattering effect a few blocks before then) are replaced with deepslate. If it's 1, the patches can generate to that Y level.");
		deepslateReplacesStones = getBoolean("deepslateReplacesStones", catGeneration, true, "Whether or not Deepslate will overwrite granite, diorite, andesite (Only works when deepslate generation mode is set to 0)");
		deepslateReplacesDirt = getBoolean("deepslateReplacesDirt", catGeneration, true, "Whether or not Deepslate will overwrite dirt (Only works when deepslate generation mode is set to 0)");
		deepslateGenerationMode = getInt("deepslateGenerationMode", catGeneration, 0, -1, 1, "If 0, deepslate replaces all stone below the specified value, with a shattering effect near the top similar to bedrock. If 1, it generates in clusters using the deepslate cluster settings. -1 disables Et Futurum deepslate generation entirely.");
		enableOceanMonuments = getBoolean("enableOceanMonuments", catGeneration, true, "Generate ocean monuments in deep oceans. With enableGuardians in entities.cfg, new ones have three elder guardians, and guardians spawn in all of them, also in those that already exist.");
		enableShipwrecks = getBoolean("enableShipwrecks", catGeneration, true, "Generate shipwrecks in ocean biomes");
		shipwreckRarity = getInt("shipwreckRarity", catGeneration, 500, 1, 10000, "How rare should shipwrecks be? 1/x chance per chunk. Higher = rarer.");
		enableRuinedPortals = getBoolean("enableRuinedPortals", catGeneration, true, "Generate ruined portals in the overworld");
		ruinedPortalRarity = getInt("ruinedPortalRarity", catGeneration, 1600, 1, 10000, "How rare should ruined portals be? 1/x chance per chunk. Higher = rarer. The default of 1600 matches vanilla's average of one portal per 40x40 chunks.");
		enableFossils = getBoolean("enableFossils", catGeneration, true, "");
		if (hasKey(catGeneration, "fossilBoneBlock")) {
			Property oldFossilIDProp = get(catGeneration, "fossilBoneBlock", 0);
			int oldID = oldFossilIDProp.getInt();
			switch (oldID) {
				default:
					fossilBlockID = "etfuturum:bone";
					break;
				case 1:
					fossilBlockID = "netherlicious:BoneBlock";
					break;
				case 2:
					fossilBlockID = "uptodate:bone_block";
					break;
			}
			getCategory(catGeneration).remove("fossilBoneBlock");
			get(catGeneration, "fossilBlockID", "etfuturum:bone").set(fossilBlockID);
			save();
		}
		fossilBlockID = getString("fossilBlockID", catGeneration, "etfuturum:bone", "Use a namespaced ID, + optionally meta (max 3) to choose the block that makes up fossils. The max meta is 3 because the rotations will change the meta. North/South is the meta + 4 and East/West is + 8.\nNetherlicious bone block is \"netherlicious:BoneBlock\" and UpToDate bone block is \"uptodate:bone_block\".\nIf the chosen block does not exist then fossils will not generate. If Netherlicious is installed, its bone block will be used if this is set to \"etfutrum:bone\" and Et Futurum Requiem bone blocks are disabled.");

		if (hasKey(catGeneration, "amethystOuterBlock")) {
			Property oldAmethystOuterIDProp = get(catGeneration, "amethystOuterBlock", 0);
			int oldID = oldAmethystOuterIDProp.getInt();
			switch (oldID) {
				default:
					amethystOuterBlockID = "etfuturum:smooth_basalt";
					break;
				case 1:
					amethystOuterBlockID = "etfuturum:tuff";
					break;
				case 2:
					amethystOuterBlockID = "netherlicious:BasaltBricks:6";
					break;
			}
			getCategory(catGeneration).remove("amethystOuterBlock");
			get(catGeneration, "amethystOuterBlockID", "etfuturum:bone").set(amethystOuterBlockID);
			save();
		}
		amethystOuterBlockID = getString("amethystOuterBlockID", catGeneration, "etfuturum:smooth_basalt", "Use a namespaced ID, + optionally meta (max 15) to choose the block that makes up the outer layer of amethyst geodes.\nThe outer layer was formerly \"etfuturum:tuff\" before it was changed in later 1.17 snapshots. Netherlicious smooth basalt is \"netherlicious:BasaltBricks:6\"\nIf the chosen block does not exist then amethyst geodes will not generate.");

		amethystMiddleBlockID = getString("amethystMiddleBlockID", catGeneration, "etfuturum:calcite", "Use a namespaced ID, + optionally meta (max 15) to choose the block that makes up the middle layer of amethyst geodes.\nIf the chosen block does not exist then amethyst geodes will not generate.");

		Property fossilBlacklistProp = get(catGeneration, "fossilDimensionBlacklist", new int[]{});
		fossilBlacklistProp.comment = "The dimension IDs of the dimensions the fossil structures should not spawn in. Fossils will also not spawn in any dimension that is not an instance of WorldProviderSurface";
		fossilDimensionBlacklist = fossilBlacklistProp.getIntList();
		fossilDimensionBlacklistAsWhitelist = getBoolean("fossilDimensionBlacklistAsWhitelist", catGeneration, false, "Treat the fossil dimension blacklist as a whitelist instead, so fossils will ONLY generate in those dimensions, instead of excluding those dimensions from generation.");
		Property deepslateBlacklistProp = get(catGeneration, "deepslateLayerDimensionBlacklist", new int[]{-1, 1});
		deepslateBlacklistProp.comment = "The dimensions the deepslate layer (deepslate generation mode 0) should not spawn in. Does nothing if other deepslate generation modes are used.";
		deepslateLayerDimensionBlacklist = deepslateBlacklistProp.getIntList();
		deepslateLayerDimensionBlacklistAsWhitelist = getBoolean("deepslateLayerDimensionBlacklistAsWhitelist", catGeneration, false, "Treat the deepslate layer dimension blacklist as a whitelist instead, so it will ONLY generate in those dimensions, instead of excluding those dimensions from generation.");
		Property replaceAllStoneWithDeepslateDimensionWhitelistProp = get(catGeneration,"replaceAllStoneWithDeepslateDimensionWhitelist",new int[]{});
		replaceAllStoneWithDeepslateDimensionWhitelistProp.comment="The dimensions the deepslate layer (deepslate generation mode 0) should replace ALL stone in, rather than adhering to the deepslateMaxY limit. Does nothing if other deepslate generation modes are used. Useful if you have a mod that adds more \"layers\" to the overworld, for example.";
		replaceAllStoneWithDeepslateDimensionWhitelist = replaceAllStoneWithDeepslateDimensionWhitelistProp.getIntList();
		maxTuffPerCluster = getInt("tuffClusterSize", catGeneration, 32, 0, 64, "Max vein size for tuff blocks in a cluster");
		enableExtraMesaGold = getBoolean("enableExtraMesaGold", catGeneration, true, "Generate 20 more veins of gold ore from Y 32 to Y 80 in any Mesa biome.");
		enableMesaMineshaft = getBoolean("enableMesaMineshaft", catGeneration, true, "Generates extra mineshafts in mesa biomes up to y80. If fences are enabled, dark oak wood is used.");
		enableCoarseDirtReplacement = getBoolean("enableCoarseDirtReplacement", catGeneration, true, "Replaces coarse dirt in biomes it (dirt:1) generates in such as shattered savannas or mesa plateaus.");
		enableAmethystGeodes = getBoolean("enableAmethystGeodes", catGeneration, true, "");
		buddingAmethystMode = getInt("buddingAmethystMode", catGeneration, 0, 0, 2, "0 = Budding amethyst cannot be obtained at all even with silk touch. When using this option, attempting to push them using a piston will break it.\n1 = Budding amethyst will drop if you use a silk touch pickaxe.\n2 = Budding amethyst does not need silk touch, just a pickaxe.");
		Property amethystBlacklistProp = get(catGeneration, "amethystDimensionBlacklist", new int[]{-1, 1});
		amethystBlacklistProp.comment = "What dimensions should we ban amethyst geodes from generating in?";
		amethystDimensionBlacklist = amethystBlacklistProp.getIntList();
		amethystDimensionBlacklistAsWhitelist = getBoolean("amethystDimensionBlacklistAsWhitelist", catGeneration, false, "Treat the amethyst dimension blacklist as a whitelist instead, so geodes will ONLY generate in those dimensions, instead of excluding those dimensions from generation.");
		amethystRarity = getInt("amethystRarity", catGeneration, 53, 1, Byte.MAX_VALUE, "How rare should amethyst geodes be? 1/x chance per chunk, 1 means a geode attempts to appear every chunk");
		amethystMaxY = getInt("amethystMaxY", catGeneration, 46, 6, 245, "Max Y level amethyst geodes should attempt to generate at");
		cherryTreeRarity = getInt("cherryTreeRarity", catGeneration, 72, 0, Byte.MAX_VALUE, "How rare should cherry trees be? 1/x chance per chunk, 1 means a tree attempts to appear every chunk. 0 = no cherry trees. They will spawn in mountain-type biomes.");
		mangroveTreeRarity = getInt("mangroveTreeRarity", catGeneration, 4, 0, Byte.MAX_VALUE, "How rare should mangrove trees be? 1/x chance per chunk, 1 means a tree attempts to appear every chunk. 0 = no mangrove trees. They will spawn in swamp-type biomes. Needs the mangrove blocks to be enabled.");
		dripstoneClusterRarity = getInt("dripstoneClusterRarity", catGeneration, 12, 0, Byte.MAX_VALUE, "How rare should caves with dripstone be? 1/x chance per chunk, 1 means every chunk attempts to generate dripstone clusters in its caves. 0 = no dripstone. Needs dripstone to be enabled.");
		paleOakTreeRarity = getInt("paleOakTreeRarity", catGeneration, 24, 0, Byte.MAX_VALUE, "How rare should pale oak trees be? 1/x chance per chunk, 1 means a tree attempts to appear every chunk. 0 = no pale oak trees. They will spawn in roofed forests.");
		poplarTreeRarity = getInt("poplarTreeRarity", catGeneration, 72, 0, Byte.MAX_VALUE, "How rare should poplar trees be? 1/x chance per chunk, 1 means a tree attempts to appear every chunk. 0 = no poplar trees. They will spawn in temperate forests.");
		bambooWorldgen = getBoolean("bambooWorldgen", catGeneration, true, "Whether bamboo should naturally spawn in the overworld. Turning this off allows you to use bamboo based blocks without bamboo world gen for mod compatability.");

		enableNewNether = getBoolean("enableNewNether", catBiomes, true, "Registers the four new Nether biomes, and a Nether that another mod like VitaGenesis can generate. Without such a mod the terrain stays as it is. Has to be the same for all players and the server. Does nothing if Netherlicious is installed.");
		crimsonForestID = getInt("crimsonForestID", catBiomes, 3176, -1, 65535, "Set to -1 to disable Crimson Forests, which also keeps other mods from generating the new Nether. IDs above 255 need EndlessIDs, without it 200 is used instead of them. Has to be the same for all players and the server, and must not change once the biome is in a world.");
		warpedForestID = getInt("warpedForestID", catBiomes, 3178, -1, 65535, "Set to -1 to disable Warped Forests, which also keeps other mods from generating the new Nether. IDs above 255 need EndlessIDs, without it 201 is used instead of them. Has to be the same for all players and the server, and must not change once the biome is in a world.");
		soulSandValleyID = getInt("soulSandValleyID", catBiomes, 3177, -1, 65535, "Set to -1 to disable Soul Sand Valleys, which also keeps other mods from generating the new Nether. IDs above 255 need EndlessIDs, without it 202 is used instead of them. Has to be the same for all players and the server, and must not change once the biome is in a world.");
		basaltDeltasID = getInt("basaltDeltasID", catBiomes, 3175, -1, 65535, "Set to -1 to disable Basalt Deltas, which also keeps other mods from generating the new Nether. IDs above 255 need EndlessIDs, without it 203 is used instead of them. Has to be the same for all players and the server, and must not change once the biome is in a world.");

		enableNewOverworldBiomes = getBoolean("enableNewOverworldBiomes", catBiomes, true, "Registers the biomes of the surface of newer versions that this one doesn't have, like cherry groves and warm oceans. They only generate with another mod like VitaGenesis. Has to be the same for all players and the server, and must not be turned off once the biomes are in a world.");
		for (int i = 0; i < NewOverworldBiomes.NAMES.size(); i++) {
			String name = NewOverworldBiomes.NAMES.get(i);
			String displayName = WordUtils.capitalize(name.replace('_', ' '));
			newOverworldBiomeIDs.put(name, getInt(StringUtils.uncapitalize(displayName.replace(" ", "")) + "ID", catBiomes, NewOverworldBiomes.FIRST_ID + i, -1, 65535, "Set to -1 to disable the biome " + displayName
					+ ". IDs above 255 need EndlessIDs, without it " + (NewOverworldBiomes.FIRST_SMALL_ID + i) + " is used instead of them. Has to be the same for all players and the server, and must not change once the biome is in a world."));
		}
		for (int i = 0; i < NewEndBiomes.NAMES.size(); i++) {
			String name = NewEndBiomes.NAMES.get(i);
			String displayName = WordUtils.capitalize(name.replace('_', ' '));
			newEndBiomeIDs.put(name, getInt(StringUtils.uncapitalize(displayName.replace(" ", "")) + "ID", catBiomes, NewEndBiomes.FIRST_ID + i, -1, 65535, "Set to -1 to disable the biome " + displayName
					+ ", which also keeps other mods from generating the new End. Only used if endDimensionProvider in experiments.cfg is on. IDs above 255 need EndlessIDs, without it " + (NewEndBiomes.FIRST_SMALL_ID + i)
					+ " is used instead of them. Has to be the same for all players and the server, and must not change once the biome is in a world."));
		}



		paleOakResin = getBoolean("paleOakResin", catSurvivalSources, true, "Pale oaks that grow from saplings have resin clumps on their trunk.");
		magmaCubeFroglightChance = getInt("magmaCubeFroglightChance", catSurvivalSources, 10, 0, 100, "The chance in percent that the smallest magma cubes drop a random froglight when a player kills them. 0 = never. Only used if frogs are disabled, they get froglights by eating magma cubes.");
		sculkCatalystChestWeight = getInt("sculkCatalystChestWeight", catSurvivalSources, 3, 0, 100, "How often sculk catalysts are in the chests of dungeons and strongholds. For comparison, a saddle in a dungeon chest has a weight of 10. 0 = never.");
		ancientSeedChestWeight = getInt("ancientSeedChestWeight", catSurvivalSources, 5, 0, 100, "How often torchflower seeds and pitcher pods are in the chests of dungeons, desert pyramids and jungle pyramids. 0 = never.");
		potterySherdChestWeight = getInt("potterySherdChestWeight", catSurvivalSources, 10, 0, 100, "How often a random pottery sherd is in the chests of dungeons, desert pyramids and jungle pyramids. 0 = never.");
		bellChestWeight = getInt("bellChestWeight", catSurvivalSources, 5, 0, 100, "How often bells are in the chests of blacksmiths. 0 = never.");
		snifferEggChestWeight = getInt("snifferEggChestWeight", catSurvivalSources, 3, 0, 100, "How often sniffer eggs are in the treasure chests of shipwrecks and in the chests of desert pyramids. 0 = never.");
		heavyCoreChestWeight = getInt("heavyCoreChestWeight", catSurvivalSources, 1, 0, 100, "How often heavy cores are in the chests of strongholds. 0 = never.");
		heartOfTheSeaChestWeight = getInt("heartOfTheSeaChestWeight", catSurvivalSources, 5, 0, 100, "How often the heart of the sea is in the treasure chests of shipwrecks and in the chests of dungeons. 0 = never.");
		nautilusArmorChestWeight = getInt("nautilusArmorChestWeight", catSurvivalSources, 10, 0, 100, "How often nautilus armor is in the treasure chests of shipwrecks. This is the weight of copper armor, iron has half of it, gold a quarter and diamond a tenth. 0 = never.");
		echoShardChestWeight = getInt("echoShardChestWeight", catSurvivalSources, 4, 0, 100, "How often echo shards are in the chests of dungeons and strongholds, because there are no ancient cities yet. 0 = never.");
		netheriteTemplateChestWeight = getInt("netheriteTemplateChestWeight", catSurvivalSources, 10, 0, 100, "How often the netherite upgrade template is in the chests of nether fortresses, so that it can be found without bastions. With 10 about one of four chests has it. The fortresses of the new Nether of VitaGenesis don't use this, because there the bastions have it. 0 = never, which makes netherite gear impossible without bastions, unless netheriteUpgradeNeedsTemplate is off.");
		smithingTemplateChestWeight = getInt("smithingTemplateChestWeight", catSurvivalSources, 3, 0, 100, "How often smithing templates and banner patterns of structures that are not in the mod yet are in the chests of dungeons, mineshafts, strongholds and nether fortresses. The item is random. 0 = never.");
		zombiePigmanPiglinHead = getBoolean("zombiePigmanPiglinHead", catSurvivalSources, true, "Zombie pigmen drop a piglin head when they are killed by a charged creeper. Requires enableSkullDrop. Only used if piglins are disabled, they drop it themselves.");

		tileReplacementMode = getInt("tileReplacementMode", catMisc, 0, -1, 1, "Replace old Brewing Stands/Enchanting Tables/Daylight Sensors/Beacons with new one on the fly.\n-1 = Disabled, no conversion even if the replacement tile entities are on\n0 = Convert the vanilla tile entities to their Et Futurum versions\n1 = Convert Et Futurum replacement tile entities back to default ones. Useful if you want to turn those off.");
		oldHuskSpawning = getBoolean("oldHuskSpawning", catMisc, false, "Enables the old husk spawning logic. Instead of replacing 80% of zombies exposed to the sky in the right biomes, they'll reduce the spawn rate of normal zombies and spawn anywhere in the correct biomes.\nOptiFine breaks the sky-exposure behavior so this option will be forced on when OptiFine is detected.");
		oldStraySpawning = getBoolean("oldStraySpawning", catMisc, false, "Enables the old stray spawning logic. Instead of replacing 80% of skeletons exposed to the sky in the right biomes, they'll reduce the spawn rate of normal skeletons and spawn anywhere in the correct biomes.\nOptiFine breaks the sky-exposure behavior so this option will be forced on when OptiFine is detected.");
	}

	@Override
	protected void initValues() {
		if (enableFossils) {
			if (ModsList.NETHERLICIOUS.isLoaded() && fossilBlockID.equals("etfuturum:bone_block") && !ModBlocks.BONE.isEnabled()) {
				fossilBlock = new RegistryMapping<>(ExternalContent.Blocks.NETHERLICIOUS_BONE_BLOCK.get(), 0);
			} else {
				String[] fossilBlockArray = fossilBlockID.split(":");
				if ((fossilBlockArray.length == 2 || fossilBlockArray.length == 3) && GameRegistry.findBlock(fossilBlockArray[0], fossilBlockArray[1]) != null) {
					int meta = 0;
					if (fossilBlockArray.length == 3) {
						try {
							meta = Integer.parseInt(fossilBlockArray[2]);
						} catch (NumberFormatException e) {
							Logger.error("Specified bone block for fossils: " + fossilBlockID + " has invalid metadata specified! (Not an integer)");
							Logger.error("Defaulting to 0.");
						}
						if (meta > 3 || meta < 0) {
							Logger.error("Specified bone block for fossils: " + fossilBlockID + " has invalid metadata specified! (Value cannot be greater than 3 or lower than 0)");
							Logger.error("Defaulting to 0.");
							meta = 0;
						}
					}
					fossilBlock = new RegistryMapping<>(GameRegistry.findBlock(fossilBlockArray[0], fossilBlockArray[1]), meta);
				} else {
					Logger.error("Fossil block " + fossilBlockID + " does not exist or is malformed, therefore fossils will not generate!");
				}
			}
		}

		if (enableAmethystGeodes && ModBlocks.AMETHYST_BLOCK.isEnabled() && ModBlocks.AMETHYST_CLUSTER_1.isEnabled() && ModBlocks.AMETHYST_CLUSTER_2.isEnabled()) {
			String[] amethystOuterBlockArray = amethystOuterBlockID.split(":");
			if ((amethystOuterBlockArray.length == 2 || amethystOuterBlockArray.length == 3) && GameRegistry.findBlock(amethystOuterBlockArray[0], amethystOuterBlockArray[1]) != null) {
				int meta = 0;
				if (amethystOuterBlockArray.length == 3) {
					try {
						meta = Integer.parseInt(amethystOuterBlockArray[2]);
					} catch (NumberFormatException e) {
						Logger.error("Specified block for amethystOuterLayer: " + amethystOuterBlockID + " has invalid metadata specified! (Not an integer)");
						Logger.error("Defaulting to 0.");
					}
					if (meta > 15 || meta < 0) {
						Logger.error("Specified block for amethystOuterLayer: " + amethystOuterBlockID + " has invalid metadata specified! (Value cannot be greater than 15 or lower than 0)");
						Logger.error("Defaulting to 0.");
						meta = 0;
					}
				}
				amethystOuterBlock = new RegistryMapping<>(GameRegistry.findBlock(amethystOuterBlockArray[0], amethystOuterBlockArray[1]), meta);
			}

			String[] amethystMiddleBlockArray = amethystMiddleBlockID.split(":");
			if ((amethystMiddleBlockArray.length == 2 || amethystMiddleBlockArray.length == 3) && GameRegistry.findBlock(amethystMiddleBlockArray[0], amethystMiddleBlockArray[1]) != null) {
				int meta = 0;
				if (amethystMiddleBlockArray.length == 3) {
					try {
						meta = Integer.parseInt(amethystMiddleBlockArray[2]);
					} catch (NumberFormatException e) {
						Logger.error("Specified block for amethystMiddleLayer: " + amethystMiddleBlockID + " has invalid metadata specified! (Not an integer)");
						Logger.error("Defaulting to 0.");
					}
					if (meta > 15 || meta < 0) {
						Logger.error("Specified block for amethystMiddleLayer: " + amethystMiddleBlockID + " has invalid metadata specified! (Value cannot be greater than 15 or lower than 0)");
						Logger.error("Defaulting to 0.");
						meta = 0;
					}
				}
				amethystMiddleBlock = new RegistryMapping<>(GameRegistry.findBlock(amethystMiddleBlockArray[0], amethystMiddleBlockArray[1]), meta);
			}
		}
	}
}
