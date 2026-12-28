package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.IWorldGenerator;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.api.NetherAPI;
import ganymedes01.etfuturum.api.OverworldAPI;
import ganymedes01.etfuturum.blocks.BlockChorusFlower;
import ganymedes01.etfuturum.command.CommandLocate;
import ganymedes01.etfuturum.command.LocateTarget;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.world.end.dimension.WorldProviderEFREnd;
import ganymedes01.etfuturum.world.generate.WorldGenDeepslateLayerBlob;
import ganymedes01.etfuturum.world.generate.WorldGenMinableCustom;
import ganymedes01.etfuturum.world.generate.WorldGenScatteredOre;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenBamboo;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenCaveVines;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenCherryTrees;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenGlowLichen;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenMangroveTree;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenPaleOakTrees;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenPinkPetals;
import ganymedes01.etfuturum.world.generate.decorate.WorldGenPoplarTrees;
import ganymedes01.etfuturum.world.generate.feature.WorldGenDripstoneCluster;
import ganymedes01.etfuturum.world.generate.feature.WorldGenFossil;
import ganymedes01.etfuturum.world.generate.structure.WorldGenRuinedPortal;
import ganymedes01.etfuturum.world.generate.structure.WorldGenShipwreck;
import ganymedes01.etfuturum.world.generate.feature.WorldGenGeode;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.structure.MapGenMesaMineshaft;
import ganymedes01.etfuturum.world.structure.OceanMonument;
import ganymedes01.etfuturum.world.structure.OceanMonumentData;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderFlat;
import net.minecraft.world.gen.ChunkProviderServer;

import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenClay;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class EtFuturumWorldGenerator implements IWorldGenerator {

	public static final EtFuturumWorldGenerator INSTANCE = new EtFuturumWorldGenerator();

	protected final List<WorldGenMinable> stoneGen = new LinkedList<WorldGenMinable>();

	protected final WorldGenMinable copperGen = new WorldGenMinable(ModBlocks.COPPER_ORE.get(), ConfigWorld.maxCopperPerCluster);

	protected final WorldGenMinable magmaGen = new WorldGenMinable(ModBlocks.MAGMA.get(), ConfigWorld.maxMagmaPerCluster, Blocks.netherrack);
	protected final WorldGenMinable netherGoldGen = new WorldGenMinable(ModBlocks.NETHER_GOLD_ORE.get(), ConfigWorld.maxNetherGoldPerCluster, Blocks.netherrack);
	protected final WorldGenMinable debrisGen = new WorldGenScatteredOre(ModBlocks.ANCIENT_DEBRIS.get(), ConfigWorld.debrisMax, Blocks.netherrack, ConfigWorld.enableAirDebris);
	protected final WorldGenMinable smallDebrisGen = new WorldGenScatteredOre(ModBlocks.ANCIENT_DEBRIS.get(), ConfigWorld.smallDebrisMax, Blocks.netherrack, ConfigWorld.enableAirDebris);
	protected final WorldGenMinable mesaGoldGen = new WorldGenMinable(Blocks.gold_ore, 8);

	protected final WorldGenMinable deepslateBlobGen = new WorldGenDeepslateLayerBlob(ConfigWorld.maxDeepslatePerCluster, false);
	protected final WorldGenMinable tuffGen = new WorldGenDeepslateLayerBlob(ConfigWorld.maxTuffPerCluster, true);

	protected WorldGenerator amethystGen;
	protected WorldGenerator fossilGen;
	protected WorldGenerator berryBushGen;
	protected WorldGenerator cornflowerGen;
	protected WorldGenerator lilyValleyGen;
	protected WorldGenerator pinkPetalsGen;
	protected WorldGenerator bambooGen;
	protected WorldGenerator glowLichenGen;
	protected WorldGenerator caveVineGen;
	protected WorldGenerator mudGen;
	protected WorldGenerator shipwreckGen;
	protected WorldGenerator ruinedPortalGen;

	private List<BiomeGenBase> fossilBiomes;
	private List<BiomeGenBase> shipwreckBiomes;
	private List<BiomeGenBase> berryBushBiomes;
	private List<BiomeGenBase> cornflowerBiomes;
	private List<BiomeGenBase> lilyValleyBiomes;
	private List<BiomeGenBase> bambooBiomes;
	private List<BiomeGenBase> mudBiomes;

	protected WorldGenerator dripstoneGen;

	//trees
	protected WorldGenAbstractTree cherryTreeGen;
	private List<BiomeGenBase> cherryBiomes;
	protected WorldGenAbstractTree mangroveTreeGen;
	private List<BiomeGenBase> mangroveBiomes;
	protected WorldGenAbstractTree paleOakTreeGen;
	private List<BiomeGenBase> paleOakBiomes;
	protected WorldGenAbstractTree poplarTreeGen;
	private List<BiomeGenBase> poplarBiomes;

	protected EtFuturumWorldGenerator() {
		stoneGen.add(new WorldGenMinableCustom(ModBlocks.STONE.get(), 1, ConfigWorld.maxStonesPerCluster, Blocks.stone));
		stoneGen.add(new WorldGenMinableCustom(ModBlocks.STONE.get(), 3, ConfigWorld.maxStonesPerCluster, Blocks.stone));
		stoneGen.add(new WorldGenMinableCustom(ModBlocks.STONE.get(), 5, ConfigWorld.maxStonesPerCluster, Blocks.stone));
	}

	public void postInit() {
		if (ConfigWorld.enableAmethystGeodes && ModBlocks.AMETHYST_BLOCK.isEnabled() && ModBlocks.AMETHYST_CLUSTER_1.isEnabled() && ModBlocks.AMETHYST_CLUSTER_2.isEnabled()
				&& ModBlocks.BUDDING_AMETHYST.isEnabled() && ConfigWorld.amethystOuterBlock != null && ConfigWorld.amethystMiddleBlock != null) {
			amethystGen = new WorldGenGeode(ConfigWorld.amethystOuterBlock, ConfigWorld.amethystMiddleBlock);
		}

		if (ConfigWorld.enableFossils && ConfigWorld.fossilBlock != null) {
			//Add biomes that are hot AND dry AND sandy but no badlands, and add all swamps.
			BiomeGenBase[] fossilBiomesArray = BiomeDictionary.getBiomesForType(Type.SANDY);
			for (BiomeGenBase biome : fossilBiomesArray) {
				if (!BiomeDictionary.isBiomeOfType(biome, Type.HOT) || !BiomeDictionary.isBiomeOfType(biome, Type.DRY) || BiomeDictionary.isBiomeOfType(biome, Type.MESA)) {
					fossilBiomesArray = ArrayUtils.removeElement(fossilBiomesArray, biome);
				}
			}
			fossilBiomesArray = ArrayUtils.addAll(fossilBiomesArray, BiomeDictionary.getBiomesForType(Type.SWAMP));
			fossilBiomesArray = Utils.excludeBiomesFromTypes(fossilBiomesArray, Type.NETHER, Type.END);
			fossilBiomes = Arrays.asList(fossilBiomesArray);
			fossilGen = new WorldGenFossil();
		}

		if (ModBlocks.SWEET_BERRY_BUSH.isEnabled()) {
			berryBushBiomes = withoutNewBiomes(Utils.excludeBiomesFromTypesWithDefaults(BiomeDictionary.getBiomesForType(Type.CONIFEROUS)));
			berryBushGen = new WorldGenFlowers(ModBlocks.SWEET_BERRY_BUSH.get());
			((WorldGenFlowers) berryBushGen).func_150550_a(ModBlocks.SWEET_BERRY_BUSH.get(), 3);
		}

		if (ModBlocks.LILY_OF_THE_VALLEY.isEnabled()) {
			BiomeGenBase[] lilyValleyBiomeArray = BiomeDictionary.getBiomesForType(Type.FOREST);
			lilyValleyBiomeArray = Utils.excludeBiomesFromTypes(lilyValleyBiomeArray, Type.JUNGLE, Type.DRY, Type.HOT, Type.SNOWY, Type.COLD);
			lilyValleyBiomes = withoutNewBiomes(lilyValleyBiomeArray);
			lilyValleyGen = new WorldGenFlowers(ModBlocks.LILY_OF_THE_VALLEY.get());
		}

		if (ModBlocks.CORNFLOWER.isEnabled()) {
			BiomeGenBase[] cornflowerBiomeArray = BiomeDictionary.getBiomesForType(Type.PLAINS);
			cornflowerBiomeArray = Utils.excludeBiomesFromTypes(cornflowerBiomeArray, Type.SAVANNA, Type.SNOWY, Type.SAVANNA);
			cornflowerBiomeArray = ArrayUtils.add(cornflowerBiomeArray, BiomeGenBase.getBiome(BiomeGenBase.forest.biomeID + 128));
			cornflowerBiomes = withoutNewBiomes(cornflowerBiomeArray);
			cornflowerGen = new WorldGenFlowers(ModBlocks.CORNFLOWER.get());
			for (BiomeGenBase biome : cornflowerBiomes) {
				biome.addFlower(ModBlocks.CORNFLOWER.get(), 0, 5);
			}
		}

		if (ModBlocks.BAMBOO.isEnabled() && ConfigWorld.bambooWorldgen) {
			if (ModsList.BIOMES_O_PLENTY.isLoaded()) { //BoP replaces vanilla jungles with a BoP version but forgets to tag them
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(21), Type.JUNGLE); //Gets biomes by ID so we get the BOP version
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(22), Type.JUNGLE);
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(23), Type.JUNGLE);
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(149), Type.JUNGLE);
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(151), Type.JUNGLE);
			}
			bambooGen = new WorldGenBamboo(ModBlocks.BAMBOO.get());
			bambooBiomes = withoutNewBiomes(Utils.excludeBiomesFromTypesWithDefaults(BiomeDictionary.getBiomesForType(Type.JUNGLE)));
		}

		if (ModBlocks.GLOW_LICHEN.isEnabled())
		{
			glowLichenGen = new WorldGenGlowLichen(ModBlocks.GLOW_LICHEN.get());
		}

		if (ModBlocks.CAVE_VINE.isEnabled())
		{
			caveVineGen = new WorldGenCaveVines(ModBlocks.CAVE_VINE.get());
		}
        
		if (ModBlocks.CHERRY_LOG.isEnabled() && ModBlocks.LEAVES.isEnabled()) {
			BiomeGenBase[] cherryBiomeArray = BiomeDictionary.getBiomesForType(Type.MOUNTAIN);
			cherryBiomeArray = Utils.excludeBiomesFromTypesWithDefaults(cherryBiomeArray, Type.SNOWY, Type.HOT, Type.SANDY, Type.MESA, Type.SPARSE, Type.JUNGLE);
			cherryBiomes = withoutNewBiomes(cherryBiomeArray);
			cherryTreeGen = new WorldGenCherryTrees(false);
		}

		if (ModBlocks.PALE_OAK_LOG.isEnabled() && ModBlocks.LEAVES.isEnabled()) {
			//Only the roofed forests are both
			List<BiomeGenBase> biomes = withoutNewBiomes(BiomeDictionary.getBiomesForType(Type.SPOOKY));
			biomes.retainAll(Arrays.asList(BiomeDictionary.getBiomesForType(Type.FOREST)));
			paleOakBiomes = biomes;
			paleOakTreeGen = new WorldGenPaleOakTrees(false);
		}

		if (ModBlocks.POPLAR_LOG.isEnabled() && ModBlocks.POPLAR_LEAVES.isEnabled()) {
			poplarBiomes = withoutNewBiomes(Utils.excludeBiomesFromTypesWithDefaults(BiomeDictionary.getBiomesForType(Type.FOREST),
					Type.SNOWY, Type.HOT, Type.WET, Type.JUNGLE, Type.CONIFEROUS, Type.MOUNTAIN));
			poplarBiomes.removeIf(biome -> biome.temperature < 0.5F); //Some of the taigas are not tagged as such
			poplarTreeGen = new WorldGenPoplarTrees(false);
		}

		if (ModBlocks.WILDFLOWERS.isEnabled()) {
			//They only appear when bone meal is used on the grass of birch forests
			for (BiomeGenBase biome : new BiomeGenBase[]{BiomeGenBase.birchForest, BiomeGenBase.birchForestHills}) {
				for (int facing = 0; facing < 4; facing++) {
					biome.addFlower(ModBlocks.WILDFLOWERS.get(), facing * 4, 1);
				}
			}
		}

		if (ModBlocks.PINK_PETALS.isEnabled()) {
			pinkPetalsGen = new WorldGenPinkPetals(ModBlocks.PINK_PETALS.get());
			for (BiomeGenBase biome : cherryBiomes) {
				biome.addFlower(ModBlocks.PINK_PETALS.get(), 0, 1);
				biome.addFlower(ModBlocks.PINK_PETALS.get(), 4, 1);
				biome.addFlower(ModBlocks.PINK_PETALS.get(), 8, 1);
				biome.addFlower(ModBlocks.PINK_PETALS.get(), 12, 1);
			}
		}

		if (ConfigWorld.enableShipwrecks) {
			BiomeGenBase[] shipwreckBiomeArray = BiomeDictionary.getBiomesForType(Type.OCEAN);
			shipwreckBiomeArray = Utils.excludeBiomesFromTypes(shipwreckBiomeArray, Type.NETHER, Type.END, Type.RIVER);
			shipwreckBiomes = Arrays.asList(shipwreckBiomeArray);
			shipwreckGen = new WorldGenShipwreck();
			CommandLocate.register(new LocateTarget() {
				@Override
				public String getId() {
					return "shipwreck";
				}

				@Override
				public boolean isEnabled() {
					return ConfigWorld.enableShipwrecks;
				}

				@Override
				public boolean isValidWorld(World world) {
					return world.provider.dimensionId == 0 && !OverworldAPI.hasStructure(world, getId());
				}

				@Override
				public int[] findInChunk(World world, int chunkX, int chunkZ) {
					Random shipwreckRand = getShipwreckRandom(world.getSeed(), chunkX, chunkZ);
					if (shipwreckRand.nextInt(ConfigWorld.shipwreckRarity) != 0) {
						return null;
					}
					int x = (chunkX << 4) + shipwreckRand.nextInt(16) + 8;
					int z = (chunkZ << 4) + shipwreckRand.nextInt(16) + 8;
					return shipwreckBiomes.contains(world.getBiomeGenForCoords(x, z)) ? new int[] {x, z} : null;
				}
			});
		}

		if (ConfigWorld.enableRuinedPortals) {
			ruinedPortalGen = new WorldGenRuinedPortal();
			CommandLocate.register(new LocateTarget() {
				@Override
				public String getId() {
					return "ruined_portal";
				}

				@Override
				public boolean isEnabled() {
					return ConfigWorld.enableRuinedPortals;
				}

				@Override
				public boolean isValidWorld(World world) {
					return world.provider.dimensionId == 0 && !OverworldAPI.hasStructure(world, getId());
				}

				@Override
				public int[] findInChunk(World world, int chunkX, int chunkZ) {
					Random portalRand = getRuinedPortalRandom(world.getSeed(), chunkX, chunkZ);
					if (portalRand.nextInt(ConfigWorld.ruinedPortalRarity) != 0) {
						return null;
					}
					int x = (chunkX << 4) + portalRand.nextInt(16) + 8;
					int z = (chunkZ << 4) + portalRand.nextInt(16) + 8;
					return WorldGenRuinedPortal.canGenerateIn(world.getBiomeGenForCoords(x, z)) ? new int[] {x, z} : null;
				}
			});
		}

		if (isMonumentGenerationEnabled()) {
			CommandLocate.register(new LocateTarget() {
				@Override
				public String getId() {
					return "monument";
				}

				@Override
				public boolean isEnabled() {
					return isMonumentGenerationEnabled();
				}

				@Override
				public boolean isValidWorld(World world) {
					return !(world.provider instanceof WorldProviderEnd) && !(world.provider instanceof WorldProviderHell) && !OverworldAPI.hasStructure(world, getId());
				}

				@Override
				public int[] findInChunk(World world, int chunkX, int chunkZ) {
					if (world.getChunkProvider() instanceof ChunkProviderServer serverChunkProvider
							&& !canGenerateDecorations(world, serverChunkProvider.currentChunkProvider)) {
						return null;
					}
					return OceanMonument.canLocateAt(world, chunkX, chunkZ)
							? new int[] {(chunkX << 4) + 8, (chunkZ << 4) + 8} : null;
				}
			});
		}

		if (ConfigWorld.enableMesaMineshaft) {
			CommandLocate.register(new LocateTarget() {
				private final MapGenMesaMineshaft searchGenerator = new MapGenMesaMineshaft();

				@Override
				public String getId() {
					return "mineshaft_mesa";
				}

				@Override
				public boolean isEnabled() {
					return ConfigWorld.enableMesaMineshaft;
				}

				@Override
				public boolean isValidWorld(World world) {
					return world.provider.dimensionId == 0;
				}

				@Override
				public int[] findInChunk(World world, int chunkX, int chunkZ) {
					if (!world.getWorldInfo().isMapFeaturesEnabled()
							|| (world.getChunkProvider() instanceof ChunkProviderServer serverChunkProvider
							&& isFlatWorld(serverChunkProvider.currentChunkProvider))) {
						return null;
					}
					return searchGenerator.canLocateAt(world, chunkX, chunkZ)
							? new int[] {(chunkX << 4) + 2, (chunkZ << 4) + 2} : null;
				}
			});
		}

		if (ModBlocks.MUD.isEnabled()) {
			mudGen = new WorldGenClay(4);
			((WorldGenClay) mudGen).field_150546_a/*block*/ = ModBlocks.MUD.get();

			if (ModsList.BIOMES_O_PLENTY.isLoaded()) { //BoP replaces vanilla swamps with a BoP version but forgets to tag them
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(6), Type.SWAMP); //Gets biomes by ID so we get the BOP version
				BiomeDictionary.registerBiomeType(BiomeGenBase.getBiome(134), Type.SWAMP);
			}

			mudBiomes = withoutNewBiomes(BiomeDictionary.getBiomesForType(Type.SWAMP));
		}

		if (ModBlocks.MANGROVE_LOG.isEnabled() && ConfigWorld.mangroveTreeRarity > 0) {
			mangroveTreeGen = new WorldGenMangroveTree(false);
			mangroveBiomes = withoutNewBiomes(Utils.excludeBiomesFromTypes(BiomeDictionary.getBiomesForType(Type.SWAMP), Type.NETHER, Type.END, Type.SNOWY, Type.COLD));
		}

		if (ModBlocks.POINTED_DRIPSTONE.isEnabled() && ConfigWorld.dripstoneClusterRarity > 0) {
			dripstoneGen = new WorldGenDripstoneCluster(2, 7);
		}
	}


	/**
	 * The biomes of newer versions are only complete with a mod that generates them, which also has to add their plants and trees.
	 */
	private static List<BiomeGenBase> withoutNewBiomes(BiomeGenBase[] biomes) {
		List<BiomeGenBase> remaining = new ArrayList<>(Arrays.asList(biomes));
		remaining.removeIf(biome -> biome instanceof OverworldBiome);
		return remaining;
	}

	@Override
	public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
		if (canGenerateDecorations(world, chunkGenerator)) {
			int x;
			int z;
			boolean undergroundIsGenerated = OverworldAPI.isGenerated(world);
			boolean oresAreGenerated = OverworldAPI.hasOres(world);

			if (amethystGen != null && !undergroundIsGenerated && ArrayUtils.contains(ConfigWorld.amethystDimensionBlacklist, world.provider.dimensionId) == ConfigWorld.amethystDimensionBlacklistAsWhitelist) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				if (ConfigWorld.amethystRarity == 1 || rand.nextInt(ConfigWorld.amethystRarity) == 0) {
					amethystGen.generate(world, rand, x, MathHelper.getRandomIntegerInRange(rand, 5, ConfigWorld.amethystMaxY - 5), z);
				}
			}

			if (ModBlocks.COPPER_ORE.isEnabled() && !oresAreGenerated) {
				generateOre(copperGen, world, rand, chunkX, chunkZ, 8, 4, 80);
			}

			if (ConfigWorld.enableExtraMesaGold && !oresAreGenerated) {
				if (ArrayUtils.contains(BiomeDictionary.getTypesForBiome(world.getBiomeGenForCoords(chunkX << 4, chunkZ << 4)), Type.MESA)) {
					generateOre(mesaGoldGen, world, rand, chunkX, chunkZ, 20, 32, 80);
				}
			}

			if (lilyValleyGen != null) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				if (world.getHeightValue(x, z) > 0 && hasPlantsOf(lilyValleyBiomes, world, x, z)) {
					lilyValleyGen.generate(world, rand, x, nextHeightInt(rand, world.getHeightValue(x, z) * 2), z);
				}
			}

			if (cornflowerGen != null) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				if (world.getHeightValue(x, z) > 0 && hasPlantsOf(cornflowerBiomes, world, x, z)) {
					cornflowerGen.generate(world, rand, x, nextHeightInt(rand, world.getHeightValue(x, z) * 2), z);
				}
			}

			if (berryBushGen != null) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				if (world.getHeightValue(x, z) > 0 && hasPlantsOf(berryBushBiomes, world, x, z)) {
					berryBushGen.generate(world, rand, x, nextHeightInt(rand, world.getHeightValue(x, z) * 2), z);
				}
			}

			if (bambooGen != null) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				int y = world.getHeightValue(x, z);
				if (y > 0 && hasPlantsOf(bambooBiomes, world, x, z)) {
					int count = rand.nextInt(256);
					count = count < 240 ? 16 : count;
					for (int i = 0; i < count; i++) {
						int xoff = x + rand.nextInt(10) - rand.nextInt(10);
						int yoff = y + rand.nextInt(4) - rand.nextInt(4);
						int zoff = z + rand.nextInt(10) - rand.nextInt(10);
						bambooGen.generate(world, rand, xoff, yoff, zoff);
					}
				}
			}

			if (glowLichenGen != null && !undergroundIsGenerated && world.provider.dimensionId == 0)
			{
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
                for (int tries = 0; tries < 40; tries++) {
                    int xoff = x + rand.nextInt(10) - rand.nextInt(10);
                    int yoff = rand.nextInt(128);
                    int zoff = z + rand.nextInt(10) - rand.nextInt(10);
                    glowLichenGen.generate(world, rand, xoff, yoff, zoff);
                }
			}

			if (caveVineGen != null && !undergroundIsGenerated && world.provider.dimensionId == 0)
			{
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
                for (int tries = 0; tries < 20; tries++) {
                    int xoff = x + rand.nextInt(10) - rand.nextInt(10);
                    int yoff = rand.nextInt(128);
                    int zoff = z + rand.nextInt(10) - rand.nextInt(10);
                    caveVineGen.generate(world, rand, xoff, yoff, zoff);
                }
			}

			if (cherryTreeGen != null) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				int y = world.getHeightValue(x, z);
				Block block = world.getBlock(x, y - 1, z);
				if (y > 0 && block.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (IPlantable) ModBlocks.SAPLING.get())) {
					int rng = hasPlantsOf(cherryBiomes, world, x, z) ? ConfigWorld.cherryTreeRarity : 0;
					if (rng > 0 && rand.nextInt(rng) == 0) {
						if (cherryTreeGen.generate(world, rand, x, y, z)) {
							cherryTreeGen.func_150524_b(world, rand, x, y, z);
							if (pinkPetalsGen != null) {
								pinkPetalsGen.generate(world, rand, x, y, z);
							}
						}
					}
				}
			}

			generateTree(world, rand, chunkX, chunkZ, paleOakTreeGen, paleOakBiomes, ConfigWorld.paleOakTreeRarity);
			generateTree(world, rand, chunkX, chunkZ, poplarTreeGen, poplarBiomes, ConfigWorld.poplarTreeRarity);

			if (mudGen != null) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				int y = world.getHeightValue(x, z);
				if (y > 0 && hasPlantsOf(mudBiomes, world, x, z)) {
					mudGen.generate(world, rand, x, world.getTopSolidOrLiquidBlock(x, z), z);
				}
			}

			if (mangroveTreeGen != null && rand.nextInt(ConfigWorld.mangroveTreeRarity) == 0) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				int y = world.getTopSolidOrLiquidBlock(x, z); //Ignores water, they can stand in shallow water
				if (y > 0 && hasPlantsOf(mangroveBiomes, world, x, z) && world.getHeightValue(x, z) - y <= 5
						&& world.getBlock(x, y - 1, z).canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (IPlantable) ModBlocks.SAPLING.get())) {
					mangroveTreeGen.generate(world, rand, x, y, z);
				}
			}

			if (dripstoneGen != null && !undergroundIsGenerated && world.provider.dimensionId == 0 && rand.nextInt(ConfigWorld.dripstoneClusterRarity) == 0) {
				for (int tries = 0; tries < 48; tries++) {
					x = (chunkX << 4) + rand.nextInt(16) + 8;
					z = (chunkZ << 4) + rand.nextInt(16) + 8;
					dripstoneGen.generate(world, rand, x, MathHelper.getRandomIntegerInRange(rand, 6, 56), z);
				}
			}

			if (fossilGen != null && !undergroundIsGenerated && rand.nextInt(64) == 0 && ArrayUtils.contains(ConfigWorld.fossilDimensionBlacklist, world.provider.dimensionId) == ConfigWorld.fossilDimensionBlacklistAsWhitelist) {
				x = (chunkX << 4) + rand.nextInt(16) + 8;
				z = (chunkZ << 4) + rand.nextInt(16) + 8;
				if (fossilBiomes.contains(world.getBiomeGenForCoords(x, z))) {
					fossilGen.generate(world, rand, x, MathHelper.getRandomIntegerInRange(rand, 40, 49), z);
				}
			}

			if (shipwreckGen != null && world.provider.dimensionId == 0 && !OverworldAPI.hasStructure(world, "shipwreck")) {
				Random shipwreckRand = getShipwreckRandom(world.getSeed(), chunkX, chunkZ);
				if (shipwreckRand.nextInt(ConfigWorld.shipwreckRarity) == 0) {
					x = (chunkX << 4) + shipwreckRand.nextInt(16) + 8;
					z = (chunkZ << 4) + shipwreckRand.nextInt(16) + 8;
					if (shipwreckBiomes.contains(world.getBiomeGenForCoords(x, z))) {
						shipwreckGen.generate(world, rand, x, 0, z);
					}
				}
			}

			if (ruinedPortalGen != null && world.provider.dimensionId == 0 && !OverworldAPI.hasStructure(world, "ruined_portal")) {
				Random portalRand = getRuinedPortalRandom(world.getSeed(), chunkX, chunkZ);
				if (portalRand.nextInt(ConfigWorld.ruinedPortalRarity) == 0) {
					x = (chunkX << 4) + portalRand.nextInt(16) + 8;
					z = (chunkZ << 4) + portalRand.nextInt(16) + 8;
					ruinedPortalGen.generate(world, portalRand, x, 0, z);
				}
			}

			if (isMonumentGenerationEnabled() && !OverworldAPI.hasStructure(world, "monument")
					&& !(world.provider instanceof WorldProviderEnd) && !(world.provider instanceof WorldProviderHell)) {
				if (OceanMonument.canSpawnAt(world, chunkX, chunkZ)) {
					x = (chunkX << 4) + rand.nextInt(16) + 8;
					z = (chunkZ << 4) + rand.nextInt(16) + 8;
					int y;
					for (y = world.getActualHeight(); y > 0; y--)
						if (!world.isAirBlock(x, y, z))
							break;
					int monumentCeiling = y - (1 + rand.nextInt(3));
					OceanMonument.buildTemple(world, x, monumentCeiling - 22, z);
					if (ConfigEntities.enableGuardians) {
						OceanMonumentData.get(world).add(chunkX, chunkZ, new BlockPos(x, monumentCeiling - 22, z));
						OceanMonument.spawnElders(world, x, monumentCeiling - 22, z);
					}
					return;
				}
			}
		}

		if (world.provider instanceof WorldProviderHell && !NetherAPI.isGenerated(world)) {
			if (ModBlocks.MAGMA.isEnabled()) {
				this.generateOre(magmaGen, world, rand, chunkX, chunkZ, 4, 23, 37);
			}

//          if(ConfigurationHandler.enableBlackstone)
//              this.generateOre(ModBlocks.blackstone, 0, world, rand, chunkX, chunkZ, 1, ConfigurationHandler.maxBlackstonePerCluster, 2, 5, 28, Blocks.netherrack);

			if (ModBlocks.NETHER_GOLD_ORE.isEnabled()) {
				this.generateOre(netherGoldGen, world, rand, chunkX, chunkZ, 10, 10, 117);
			}

			if (ModBlocks.ANCIENT_DEBRIS.isEnabled()) {
				//Most common in the middle, at Y 16
				if (debrisGen.numberOfBlocks > 0) {
					debrisGen.generate(world, rand, (chunkX << 4) + rand.nextInt(16), 8 + rand.nextInt(9) + rand.nextInt(9), (chunkZ << 4) + rand.nextInt(16));
				}
				this.generateOre(smallDebrisGen, world, rand, chunkX, chunkZ, 1, 8, 119);
			}
		}

		if (ModBlocks.CHORUS_PLANT.isEnabled() && ModBlocks.CHORUS_FLOWER.isEnabled() && !(world.provider instanceof WorldProviderEFREnd) && world.provider instanceof WorldProviderEnd) {
			int x = (chunkX << 4) + rand.nextInt(16) + 8;
			int y = world.getActualHeight();
			int z = (chunkZ << 4) + rand.nextInt(16) + 8;
			for (; y > 0; y--) {
				if (!world.getBlock(x, y, z).isAir(world, x, y, z)) {
					if (BlockChorusFlower.canPlantStay(world, x, y + 1, z)) {
						BlockChorusFlower.generatePlant(world, x, y + 1, z, rand, 8);
						break;
					}
				}
			}
		}
	}

	public void generateSingleOre(Block block, int meta, World world, Random random, int chunkX, int chunkZ, float chance, int minY, int maxY, Block generateIn) {
		if (maxY <= 0 || minY < 0 || maxY < minY || chance <= 0)
			return;

		for (int i = 0; i < (chance < 1 ? 1 : chance); i++) {
			if (chance > 1 || random.nextFloat() < chance) {
				int xRand = (chunkX << 4) + random.nextInt(16);
				int yRand = MathHelper.getRandomIntegerInRange(random, minY, maxY);
				int zRand = (chunkZ << 4) + random.nextInt(16);
				if (world.getBlock(xRand, yRand, zRand).isReplaceableOreGen(world, xRand, yRand, zRand, generateIn))
					world.setBlock(xRand, yRand, zRand, block, meta, 3);
			}
		}
	}

	public void generateOre(WorldGenMinable gen, World world, Random random, int chunkX, int chunkZ, float chance, int minY, int maxY) {
		if (maxY <= 0 || minY < 0 || maxY < minY || gen.numberOfBlocks <= 0 || chance <= 0)
			return;

		for (int i = 0; i < (chance < 1 ? 1 : (int) chance); i++) {
			if (chance >= 1 || random.nextFloat() < chance) {
				int xRand = (chunkX << 4) + random.nextInt(16);
				int yRand = MathHelper.getRandomIntegerInRange(random, minY, maxY);
				int zRand = (chunkZ << 4) + random.nextInt(16);

				gen.generate(world, random, xRand, yRand, zRand);
			}
		}
	}

	protected int nextHeightInt(Random rand, int i) {
		if (i <= 1)
			return 1;
		return rand.nextInt(i);
	}

	private boolean canGenerateDecorations(World world, IChunkProvider chunkProvider) {
		return !isFlatWorld(chunkProvider) || world.getWorldInfo().getGeneratorOptions().contains("decoration");
	}

	protected final boolean isFlatWorld(IChunkProvider wrapped) {
		IChunkProvider chunkProvider = ChunkGenerators.unwrap(wrapped);
		return chunkProvider instanceof ChunkProviderFlat && !chunkProvider.getClass().getName().equals("com.rwtema.extrautils.worldgen.Underdark.ChunkProviderUnderdark");
	}

	public static boolean isMonumentGenerationEnabled() {
		return ConfigWorld.enableOceanMonuments && ModBlocks.PRISMARINE_BLOCK.isEnabled() && ModBlocks.SEA_LANTERN.isEnabled();
	}

	public static Random getShipwreckRandom(long worldSeed, int chunkX, int chunkZ) {
		return new Random(worldSeed ^ ((long) chunkX * 341873128712L + (long) chunkZ * 132897987541L));
	}

	public static Random getRuinedPortalRandom(long worldSeed, int chunkX, int chunkZ) {
		// Salt of the vanilla ruined_portals structure set
		return new Random((long) chunkX * 341873128712L + (long) chunkZ * 132897987541L + worldSeed + 34222645L);
	}

	/**
	 * A generator of 26.4.1 adds the plants and trees to the biomes of that version itself. Those of other mods still get ours.
	 */
	private static boolean hasPlantsOf(List<BiomeGenBase> biomes, World world, int x, int z) {
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		return biomes.contains(biome) && (!OverworldAPI.isGenerated(world) || OverworldAPI.getName(biome) == null);
	}

	private static void generateTree(World world, Random rand, int chunkX, int chunkZ, WorldGenAbstractTree tree, List<BiomeGenBase> biomes, int rarity) {
		if (tree == null || rarity <= 0 || rand.nextInt(rarity) != 0) {
			return;
		}
		//These forests are dense, so most positions are under other trees
		for (int tries = 0; tries < 10; tries++) {
			int x = (chunkX << 4) + rand.nextInt(16) + 8;
			int z = (chunkZ << 4) + rand.nextInt(16) + 8;
			if (hasPlantsOf(biomes, world, x, z) && tree.generate(world, rand, x, world.getHeightValue(x, z), z)) {
				return;
			}
		}
	}
}
