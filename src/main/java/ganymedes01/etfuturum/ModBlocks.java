package ganymedes01.etfuturum;

import cpw.mods.fml.common.registry.GameRegistry;


import ganymedes01.etfuturum.blocks.BlockBambooFenceGate;
import ganymedes01.etfuturum.blocks.BlockCryingObsidian;
import ganymedes01.etfuturum.blocks.BaseBlock;
import ganymedes01.etfuturum.blocks.BaseColumnBlock;
import ganymedes01.etfuturum.blocks.BaseDoor;
import ganymedes01.etfuturum.blocks.BaseFlower;
import ganymedes01.etfuturum.blocks.BaseLeaves;
import ganymedes01.etfuturum.blocks.BaseLog;
import ganymedes01.etfuturum.blocks.BasePillar;
import ganymedes01.etfuturum.blocks.BaseSlab;
import ganymedes01.etfuturum.blocks.BaseStairs;
import ganymedes01.etfuturum.blocks.BaseSubtypesBlock;
import ganymedes01.etfuturum.blocks.BaseTrapdoor;
import ganymedes01.etfuturum.blocks.BaseWall;
import ganymedes01.etfuturum.blocks.BlockAmethystBlock;
import ganymedes01.etfuturum.blocks.BlockAmethystCluster;
import ganymedes01.etfuturum.blocks.BlockAncientDebris;
import ganymedes01.etfuturum.blocks.BlockAzalea;
import ganymedes01.etfuturum.blocks.BlockAzaleaLeaves;
import ganymedes01.etfuturum.blocks.BlockBamboo;
import ganymedes01.etfuturum.blocks.BlockBambooBlock;
import ganymedes01.etfuturum.blocks.BlockBambooMosaic;
import ganymedes01.etfuturum.blocks.BlockBambooShoot;
import ganymedes01.etfuturum.blocks.BlockBanner;
import ganymedes01.etfuturum.blocks.BlockBarrel;
import ganymedes01.etfuturum.blocks.BlockBarrier;
import ganymedes01.etfuturum.blocks.BlockBasalt;
import ganymedes01.etfuturum.blocks.BlockBeeHive;
import ganymedes01.etfuturum.blocks.BlockBeetroot;
import ganymedes01.etfuturum.blocks.BlockBell;
import ganymedes01.etfuturum.blocks.BlockBerryBush;
import ganymedes01.etfuturum.blocks.BlockBigDripleaf;
import ganymedes01.etfuturum.blocks.BlockBigDripleafStem;
import ganymedes01.etfuturum.blocks.BlockBlackstone;
import ganymedes01.etfuturum.blocks.BlockBlackstoneSlab;
import ganymedes01.etfuturum.blocks.BlockBlackstoneWall;
import ganymedes01.etfuturum.blocks.BlockBlastFurnace;
import ganymedes01.etfuturum.blocks.BlockBlueIce;
import ganymedes01.etfuturum.blocks.BlockBone;
import ganymedes01.etfuturum.blocks.BlockBountifulStone;
import ganymedes01.etfuturum.blocks.BlockBrittleIce;
import ganymedes01.etfuturum.blocks.BlockBubbleColumn;
import ganymedes01.etfuturum.blocks.BlockBuddingAmethyst;
import ganymedes01.etfuturum.blocks.BlockCactusFlower;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockCandle;
import ganymedes01.etfuturum.blocks.BlockCandleCake;
import ganymedes01.etfuturum.blocks.BlockCartographyTable;
import ganymedes01.etfuturum.blocks.BlockCaveVines;
import ganymedes01.etfuturum.blocks.BlockCaveVinesPlant;
import ganymedes01.etfuturum.blocks.BlockChain;
import ganymedes01.etfuturum.blocks.BlockChiseledBookshelf;
import ganymedes01.etfuturum.blocks.BlockChiseledCopper;
import ganymedes01.etfuturum.blocks.BlockChorusFlower;
import ganymedes01.etfuturum.blocks.BlockChorusPlant;
import ganymedes01.etfuturum.blocks.BlockCoarseDirt;
import ganymedes01.etfuturum.blocks.BlockCalciteSlab;
import ganymedes01.etfuturum.blocks.BlockCalibratedSculkSensor;
import ganymedes01.etfuturum.blocks.BlockColoredSlab;
import ganymedes01.etfuturum.blocks.BlockComposter;
import ganymedes01.etfuturum.blocks.BlockConcretePowder;
import ganymedes01.etfuturum.blocks.BlockConduit;
import ganymedes01.etfuturum.blocks.BlockCopper;
import ganymedes01.etfuturum.blocks.BlockCopperBars;
import ganymedes01.etfuturum.blocks.BlockCopperBulb;
import ganymedes01.etfuturum.blocks.BlockCopperChain;
import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.blocks.BlockCopperDoor;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockCopperLantern;
import ganymedes01.etfuturum.blocks.BlockCopperLightningRod;
import ganymedes01.etfuturum.blocks.BlockCopperTorch;
import ganymedes01.etfuturum.blocks.BlockCopperTrapdoor;
import ganymedes01.etfuturum.blocks.BlockCoral;
import ganymedes01.etfuturum.blocks.BlockCoralBlock;
import ganymedes01.etfuturum.blocks.BlockCoralFan;
import ganymedes01.etfuturum.blocks.BlockCrafter;
import ganymedes01.etfuturum.blocks.BlockCreakingHeart;
import ganymedes01.etfuturum.blocks.BlockCutCopperSlab;
import ganymedes01.etfuturum.blocks.BlockCutCopperStairs;
import ganymedes01.etfuturum.blocks.BlockDecoratedPot;
import ganymedes01.etfuturum.blocks.BlockDeepslate;
import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.blocks.BlockDirtPath;
import ganymedes01.etfuturum.blocks.BlockDriedGhast;
import ganymedes01.etfuturum.blocks.BlockDryGrass;
import ganymedes01.etfuturum.blocks.BlockDyedBed;
import ganymedes01.etfuturum.blocks.BlockEndBricks;
import ganymedes01.etfuturum.blocks.BlockEndGateway;
import ganymedes01.etfuturum.blocks.BlockEndRod;
import ganymedes01.etfuturum.blocks.BlockEyeblossom;
import ganymedes01.etfuturum.blocks.BlockFireflyBush;
import ganymedes01.etfuturum.blocks.BlockFletchingTable;
import ganymedes01.etfuturum.blocks.BlockFrogspawn;
import ganymedes01.etfuturum.blocks.BlockFrostedIce;
import ganymedes01.etfuturum.blocks.BlockGildedBlackstone;
import ganymedes01.etfuturum.blocks.BlockGlazedTerracotta;
import ganymedes01.etfuturum.blocks.BlockGlowLichen;
import ganymedes01.etfuturum.blocks.BlockGrindstone;
import ganymedes01.etfuturum.blocks.BlockHangingPlant;
import ganymedes01.etfuturum.blocks.BlockHangingPropagule;
import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.blocks.BlockHeavyCore;
import ganymedes01.etfuturum.blocks.BlockHoney;
import ganymedes01.etfuturum.blocks.BlockIceCrystal;
import ganymedes01.etfuturum.blocks.BlockIcicle;
import ganymedes01.etfuturum.blocks.BlockInfestedDeepslate;
import ganymedes01.etfuturum.blocks.BlockInvertedDaylightDetector;
import ganymedes01.etfuturum.blocks.BlockIronTrapdoor;
import ganymedes01.etfuturum.blocks.BlockJigsaw;
import ganymedes01.etfuturum.blocks.BlockKelp;
import ganymedes01.etfuturum.blocks.BlockLantern;
import ganymedes01.etfuturum.blocks.BlockLavaCauldron;
import ganymedes01.etfuturum.blocks.BlockLeafLitter;
import ganymedes01.etfuturum.blocks.BlockLectern;
import ganymedes01.etfuturum.blocks.BlockLight;
import ganymedes01.etfuturum.blocks.BlockLodestone;
import ganymedes01.etfuturum.blocks.BlockLoom;
import ganymedes01.etfuturum.blocks.BlockMagma;
import ganymedes01.etfuturum.blocks.BlockMangroveRoots;
import ganymedes01.etfuturum.blocks.BlockMobHead;
import ganymedes01.etfuturum.blocks.BlockModernBush;
import ganymedes01.etfuturum.blocks.BlockModernLeaves;
import ganymedes01.etfuturum.blocks.BlockModernSapling;
import ganymedes01.etfuturum.blocks.BlockModernWoodFence;
import ganymedes01.etfuturum.blocks.BlockModernWoodFenceCompat;
import ganymedes01.etfuturum.blocks.BlockModernWoodPlanks;
import ganymedes01.etfuturum.blocks.BlockModernWoodSlab;
import ganymedes01.etfuturum.blocks.BlockMoss;
import ganymedes01.etfuturum.blocks.BlockMossCarpet;
import ganymedes01.etfuturum.blocks.BlockMud;
import ganymedes01.etfuturum.blocks.BlockMuddyMangroveRoots;
import ganymedes01.etfuturum.blocks.BlockNetherFungus;
import ganymedes01.etfuturum.blocks.BlockNetherRoots;
import ganymedes01.etfuturum.blocks.BlockNetherSprouts;
import ganymedes01.etfuturum.blocks.BlockNetherStem;
import ganymedes01.etfuturum.blocks.BlockNetherite;
import ganymedes01.etfuturum.blocks.BlockNetheriteStairs;
import ganymedes01.etfuturum.blocks.BlockNetherwart;
import ganymedes01.etfuturum.blocks.BlockNewAnvil;
import ganymedes01.etfuturum.blocks.BlockNewBeacon;
import ganymedes01.etfuturum.blocks.BlockNewBrewingStand;
import ganymedes01.etfuturum.blocks.BlockNewDaylightSensor;
import ganymedes01.etfuturum.blocks.BlockNewEnchantmentTable;
import ganymedes01.etfuturum.blocks.BlockNewNetherBrick;
import ganymedes01.etfuturum.blocks.BlockNylium;
import ganymedes01.etfuturum.blocks.BlockObserver;
import ganymedes01.etfuturum.blocks.BlockOldGravel;
import ganymedes01.etfuturum.blocks.BlockOldRose;
import ganymedes01.etfuturum.blocks.BlockPackedMud;
import ganymedes01.etfuturum.blocks.BlockPaleHangingMoss;
import ganymedes01.etfuturum.blocks.BlockPaleMoss;
import ganymedes01.etfuturum.blocks.BlockPaleMossCarpet;
import ganymedes01.etfuturum.blocks.BlockPinkPetals;
import ganymedes01.etfuturum.blocks.BlockPitcherCrop;
import ganymedes01.etfuturum.blocks.BlockPitcherPlant;
import ganymedes01.etfuturum.blocks.BlockPointedDripstone;
import ganymedes01.etfuturum.blocks.BlockPolishedBlackstoneButton;
import ganymedes01.etfuturum.blocks.BlockPolishedBlackstonePressurePlate;
import ganymedes01.etfuturum.blocks.BlockPoplarLeaves;
import ganymedes01.etfuturum.blocks.BlockPotentSulfur;
import ganymedes01.etfuturum.blocks.BlockPotionCauldron;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.blocks.BlockPowderSnowCauldron;
import ganymedes01.etfuturum.blocks.BlockPurpur;
import ganymedes01.etfuturum.blocks.BlockPurpurPillar;
import ganymedes01.etfuturum.blocks.BlockPurpurSlab;
import ganymedes01.etfuturum.blocks.BlockRedSandstone;
import ganymedes01.etfuturum.blocks.BlockRedSandstoneSlab;
import ganymedes01.etfuturum.blocks.BlockReinforcedDeepslate;
import ganymedes01.etfuturum.blocks.BlockResinClump;
import ganymedes01.etfuturum.blocks.BlockRespawnAnchor;
import ganymedes01.etfuturum.blocks.BlockRootedDirt;
import ganymedes01.etfuturum.blocks.BlockScaffolding;
import ganymedes01.etfuturum.blocks.BlockSculk;
import ganymedes01.etfuturum.blocks.BlockSculkCatalyst;
import ganymedes01.etfuturum.blocks.BlockSculkSensor;
import ganymedes01.etfuturum.blocks.BlockSculkShrieker;
import ganymedes01.etfuturum.blocks.BlockSculkVein;
import ganymedes01.etfuturum.blocks.BlockSeaLantern;
import ganymedes01.etfuturum.blocks.BlockSeaPickle;
import ganymedes01.etfuturum.blocks.BlockSeagrass;
import ganymedes01.etfuturum.blocks.BlockShelf;
import ganymedes01.etfuturum.blocks.BlockShelfMushroom;
import ganymedes01.etfuturum.blocks.BlockShroomlight;
import ganymedes01.etfuturum.blocks.BlockShulkerBox;
import ganymedes01.etfuturum.blocks.BlockSilkedMushroom;
import ganymedes01.etfuturum.blocks.BlockSlime;
import ganymedes01.etfuturum.blocks.BlockSmallDripleaf;
import ganymedes01.etfuturum.blocks.BlockSmallPlant;
import ganymedes01.etfuturum.blocks.BlockSmithingTable;
import ganymedes01.etfuturum.blocks.BlockSmoker;
import ganymedes01.etfuturum.blocks.BlockSmoothQuartzSlab;
import ganymedes01.etfuturum.blocks.BlockSmoothSandstoneSlab;
import ganymedes01.etfuturum.blocks.BlockSnifferEgg;
import ganymedes01.etfuturum.blocks.BlockSoulSoil;
import ganymedes01.etfuturum.blocks.BlockSoulTorch;
import ganymedes01.etfuturum.blocks.BlockSponge;
import ganymedes01.etfuturum.blocks.BlockSporeBlossom;
import ganymedes01.etfuturum.blocks.BlockStoneSlab1;
import ganymedes01.etfuturum.blocks.BlockStoneWall;
import ganymedes01.etfuturum.blocks.BlockStonecutter;
import ganymedes01.etfuturum.blocks.BlockStrawBed;
import ganymedes01.etfuturum.blocks.BlockStrippedLogCompat;
import ganymedes01.etfuturum.blocks.BlockStrippedNewLog;
import ganymedes01.etfuturum.blocks.BlockStrippedNewWood;
import ganymedes01.etfuturum.blocks.BlockStrippedOldLog;
import ganymedes01.etfuturum.blocks.BlockStrippedOldWood;
import ganymedes01.etfuturum.blocks.BlockStructureBlock;
import ganymedes01.etfuturum.blocks.BlockStructureVoid;
import ganymedes01.etfuturum.blocks.BlockSulfurSpike;
import ganymedes01.etfuturum.blocks.BlockSuspicious;
import ganymedes01.etfuturum.blocks.BlockTallSeagrass;
import ganymedes01.etfuturum.blocks.BlockTarget;
import ganymedes01.etfuturum.blocks.BlockTestBlock;
import ganymedes01.etfuturum.blocks.BlockTestInstance;
import ganymedes01.etfuturum.blocks.BlockTintedGlass;
import ganymedes01.etfuturum.blocks.BlockTorchflowerCrop;
import ganymedes01.etfuturum.blocks.BlockTrialSpawner;
import ganymedes01.etfuturum.blocks.BlockTuff;
import ganymedes01.etfuturum.blocks.BlockTurtleEgg;
import ganymedes01.etfuturum.blocks.BlockTwistingVines;
import ganymedes01.etfuturum.blocks.BlockUncarvedPumpkin;
import ganymedes01.etfuturum.blocks.BlockVault;
import ganymedes01.etfuturum.blocks.BlockWeepingVines;
import ganymedes01.etfuturum.blocks.BlockWitherRose;
import ganymedes01.etfuturum.blocks.BlockWoodBarkNew;
import ganymedes01.etfuturum.blocks.BlockWoodBarkOld;
import ganymedes01.etfuturum.blocks.BlockWoodButton;
import ganymedes01.etfuturum.blocks.BlockWoodFence;
import ganymedes01.etfuturum.blocks.BlockWoodFenceGate;
import ganymedes01.etfuturum.blocks.BlockWoodPressurePlate;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.blocks.CoralTypes;
import ganymedes01.etfuturum.blocks.ISubBlocksBlock;
import ganymedes01.etfuturum.blocks.itemblocks.BaseItemBlock;
import ganymedes01.etfuturum.blocks.itemblocks.BaseLeavesItemBlock;
import ganymedes01.etfuturum.blocks.itemblocks.BasePotableItemBlock;
import ganymedes01.etfuturum.blocks.itemblocks.BaseSlabItemBlock;
import ganymedes01.etfuturum.blocks.itemblocks.BaseSubtypesPotableItemBlock;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockAmethystCluster;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockBanner;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockBarrel;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockCandle;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockDecoratedPot;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockDecorationWorkbench;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockDyedBed;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockEyeblossom;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockFrogspawn;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockHangingSign;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockLantern;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockGlowLichen;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockMobHead;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockNewDoor;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockOminous;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockOperator;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockRedSandstone;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockScaffolding;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockShulkerBox;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockSign;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockTinted;
import ganymedes01.etfuturum.blocks.ores.BlockCopperOre;
import ganymedes01.etfuturum.blocks.ores.BlockDeepslateCopperOre;
import ganymedes01.etfuturum.blocks.ores.BlockDeepslateOre;
import ganymedes01.etfuturum.blocks.ores.BlockDeepslateRedstoneOre;
import ganymedes01.etfuturum.blocks.ores.BlockOreNetherGold;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateAdamantiumOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateArsMagicaOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateBiomesOPlentyOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateBluePowerOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateCertusQuartzOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateDraconiumOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateDragonBlockOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateDragonQuestOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateProjectRedOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockDeepslateThaumcraftOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockGeneralModdedDeepslateOre;
import ganymedes01.etfuturum.blocks.rawore.BlockRawOre;
import ganymedes01.etfuturum.blocks.rawore.modded.BlockGeneralModdedRawOre;
import ganymedes01.etfuturum.blocks.rawore.modded.BlockRawAdamantium;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.ModsList;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.configuration.configs.ConfigTweaks;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.tileentities.TileEntityBarrel;
import ganymedes01.etfuturum.tileentities.TileEntityWoodSign;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAnvilBlock;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public enum ModBlocks {
	STONE(ConfigBlocksItems.enableStones && !ConfigModCompat.disableBaseBountifulStonesOnly, new BlockBountifulStone()),
	PRISMARINE_BLOCK(ConfigBlocksItems.enablePrismarine, new BaseSubtypesBlock(Material.rock, "prismarine", "prismarine_bricks", "dark_prismarine")
			.setHardness(1.5F).setResistance(10.0F)),
	SEA_LANTERN(ConfigBlocksItems.enablePrismarine, new BlockSeaLantern()),
	DAYLIGHT_DETECTOR_INVERTED(ConfigBlocksItems.enableInvertedDaylightSensor, new BlockInvertedDaylightDetector(), null),
	RED_SANDSTONE(ConfigBlocksItems.enableRedSandstone, new BlockRedSandstone(), ItemBlockRedSandstone.class),
	BROWN_MUSHROOM(ConfigFunctions.enableSilkTouchingMushrooms, new BlockSilkedMushroom(Blocks.brown_mushroom_block, "brown_mushroom", BlockSilkedMushroom.CAP)),
	RED_MUSHROOM(ConfigFunctions.enableSilkTouchingMushrooms, new BlockSilkedMushroom(Blocks.red_mushroom_block, "red_mushroom", BlockSilkedMushroom.CAP)),
	MUSHROOM_STEM(ConfigFunctions.enableSilkTouchingMushrooms, new BlockSilkedMushroom(Blocks.brown_mushroom_block, "mushroom_stem", BlockSilkedMushroom.STEM)),
	COARSE_DIRT(ConfigBlocksItems.enableCoarseDirt, new BlockCoarseDirt()),
	BANNER(ConfigBlocksItems.enableBanners, new BlockBanner(), ItemBlockBanner.class),
	SLIME(ConfigBlocksItems.enableSlimeBlock, new BlockSlime()),
	SPONGE(ConfigBlocksItems.enableSponge, new BlockSponge()),
	BEETROOTS(ConfigBlocksItems.enableBeetroot, new BlockBeetroot(), null),
	PURPUR_BLOCK(ConfigBlocksItems.enableChorusFruit, new BlockPurpur()),
	PURPUR_PILLAR(ConfigBlocksItems.enableChorusFruit, new BlockPurpurPillar()),
	END_BRICKS(ConfigBlocksItems.enableChorusFruit, new BlockEndBricks()),
	GRASS_PATH(ConfigBlocksItems.enableGrassPath, new BlockDirtPath()),
	END_ROD(ConfigBlocksItems.enableChorusFruit, new BlockEndRod()),
	CHORUS_PLANT(ConfigBlocksItems.enableChorusFruit, new BlockChorusPlant()),
	CHORUS_FLOWER(ConfigBlocksItems.enableChorusFruit, new BlockChorusFlower()),
	BONE(ConfigBlocksItems.enableBoneBlock, new BlockBone()),
	RED_NETHERBRICK(ConfigBlocksItems.enableNewNetherBricks, new BlockNewNetherBrick()), //Also contains chiseled and cracked nether bricks
	ANCIENT_DEBRIS(ConfigBlocksItems.enableNetherite, new BlockAncientDebris()),
	NETHERITE_BLOCK(ConfigBlocksItems.enableNetherite, new BlockNetherite()),
	NETHER_GOLD_ORE(ConfigBlocksItems.enableNetherGold, new BlockOreNetherGold()),
	BLUE_ICE(ConfigBlocksItems.enableBlueIce, new BlockBlueIce()),
	SMOOTH_STONE(ConfigBlocksItems.enableSmoothStone, new BaseBlock(Material.rock).setUnlocalizedNameWithPrefix("smooth_stone")
			.setBlockTextureName("stone_slab_top").setHardness(2F).setResistance(6F)),
	SMOOTH_SANDSTONE(ConfigBlocksItems.enableSmoothSandstone, new BaseBlock(Material.rock).setUnlocalizedNameWithPrefix("smooth_sandstone")
			.setBlockTextureName("sandstone_top").setHardness(2F).setResistance(6F)),
	SMOOTH_RED_SANDSTONE(ConfigBlocksItems.enableRedSandstone, new BaseBlock(Material.rock).setUnlocalizedNameWithPrefix("smooth_red_sandstone")
			.setBlockTextureName("red_sandstone_top").setHardness(2F).setResistance(6F)),
	SMOOTH_QUARTZ(ConfigBlocksItems.enableSmoothQuartz, new BaseBlock(Material.rock).setUnlocalizedNameWithPrefix("smooth_quartz")
			.setBlockTextureName("quartz_block_bottom").setHardness(2F).setResistance(10F)),
	QUARTZ_BRICKS(ConfigBlocksItems.enableQuartzBricks, new BaseBlock(Material.rock).setNames("quartz_bricks")
			.setHardness(.8F)),
	LOG_STRIPPED(ConfigBlocksItems.enableStrippedLogs, new BlockStrippedOldLog()),
	LOG2_STRIPPED(ConfigBlocksItems.enableStrippedLogs, new BlockStrippedNewLog()),
	BARK(ConfigBlocksItems.enableBarkLogs, new BlockWoodBarkOld()),
	BARK2(ConfigBlocksItems.enableBarkLogs, new BlockWoodBarkNew()),
	WOOD_STRIPPED(ConfigBlocksItems.enableStrippedLogs && ConfigBlocksItems.enableBarkLogs, new BlockStrippedOldWood()),
	WOOD2_STRIPPED(ConfigBlocksItems.enableStrippedLogs && ConfigBlocksItems.enableBarkLogs, new BlockStrippedNewWood()),
	BOP_LOG_STRIPPED(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_log", false, true, "sacredoak", "cherry", "dark", "fir")),
	BOP_LOG_STRIPPED2(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_log2", false, true, "ethereal", "magic", "mangrove", "palm")),
	BOP_LOG_STRIPPED3(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_log3", false, true, "redwood", "willow", "dead", "bigflowerstem")),
	BOP_LOG_STRIPPED4(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_log4", false, true, "pine", "hellbark", "jacaranda", "mahogany")),
	BOP_WOOD(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_wood", true, false, "sacredoak", "cherry", "dark", "fir")),
	BOP_WOOD2(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_wood2", true, false, "ethereal", "magic", "mangrove", "palm")),
	BOP_WOOD3(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_wood3", true, false, "redwood", "willow", "dead", "bigflowerstem")),
	BOP_WOOD4(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_wood4", true, false, "pine", "hellbark", "jacaranda", "mahogany")),
	BOP_WOOD_STRIPPED(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_wood", true, true, "sacredoak", "cherry", "dark", "fir")),
	BOP_WOOD_STRIPPED2(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_wood2", true, true, "ethereal", "magic", "mangrove", "palm")),
	BOP_WOOD_STRIPPED3(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_wood3", true, true, "redwood", "willow", "dead", "bigflowerstem")),
	BOP_WOOD_STRIPPED4(ConfigBlocksItems.enableStrippedLogs && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockStrippedLogCompat("bop", "bop_stripped_wood4", true, true, "pine", "hellbark", "jacaranda", "mahogany")),
	WITCHERY_LOG_STRIPPED(ConfigBlocksItems.enableStrippedLogs && ModsList.WITCHERY.isLoaded(), new BlockStrippedLogCompat("witchery", "witchery_stripped_log", false, true, "rowan", "alder", "hawthorn")),
	WITCHERY_WOOD(ConfigBlocksItems.enableStrippedLogs && ModsList.WITCHERY.isLoaded(), new BlockStrippedLogCompat("witchery", "witchery_wood", true, false, "rowan", "alder", "hawthorn")),
	WITCHERY_WOOD_STRIPPED(ConfigBlocksItems.enableStrippedLogs && ModsList.WITCHERY.isLoaded(), new BlockStrippedLogCompat("witchery", "witchery_stripped_wood", true, true, "rowan", "alder", "hawthorn")),
	CONCRETE(ConfigBlocksItems.enableConcrete, new BaseSubtypesBlock(Material.rock, "white_concrete", "orange_concrete", "magenta_concrete", "light_blue_concrete", "yellow_concrete", "lime_concrete", "pink_concrete",
			"gray_concrete", "light_gray_concrete", "cyan_concrete", "purple_concrete", "blue_concrete", "brown_concrete", "green_concrete", "red_concrete", "black_concrete").setNames("concrete")
			.setMapColorBaseBlock(Blocks.wool).setHardness(1.8F).setResistance(1.8F),
			BaseItemBlock.class),
	CONCRETE_POWDER(ConfigBlocksItems.enableConcrete, new BlockConcretePowder()),
	COPPER_ORE(ConfigBlocksItems.enableCopper && !ConfigModCompat.disableCopperOreAndIngotOnly, new BlockCopperOre()),
	DEEPSLATE_COPPER_ORE((ConfigBlocksItems.enableCopper || ConfigModCompat.moddedDeepslateOres) && ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateCopperOre()),
	CORNFLOWER(ConfigBlocksItems.enableCornflower, new BaseFlower().setNames("cornflower")),
	LILY_OF_THE_VALLEY(ConfigBlocksItems.enableLilyOfTheValley, new BaseFlower().setNames("lily_of_the_valley")),
	WITHER_ROSE(ConfigBlocksItems.enableWitherRose, new BlockWitherRose()),
	SWEET_BERRY_BUSH(ConfigBlocksItems.enableSweetBerryBushes, new BlockBerryBush(), null),
	WHITE_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(0)),
	ORANGE_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(1)),
	MAGENTA_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(2)),
	LIGHT_BLUE_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(3)),
	YELLOW_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(4)),
	LIME_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(5)),
	PINK_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(6)),
	GRAY_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(7)),
	LIGHT_GRAY_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(8)),
	CYAN_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(9)),
	PURPLE_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(10)),
	BLUE_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(11)),
	BROWN_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(12)),
	GREEN_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(13)),
	RED_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(14)),
	BLACK_GLAZED_TERRACOTTA(ConfigBlocksItems.enableGlazedTerracotta, new BlockGlazedTerracotta(15)),
	COPPER_BLOCK(ConfigBlocksItems.enableCopper, new BlockCopper()),
	CHISELED_COPPER(ConfigBlocksItems.enableCopper, new BlockChiseledCopper()),
	COPPER_GRATE(ConfigBlocksItems.enableCopper, new BlockCopperGrate()),
	COPPER_BULB(ConfigBlocksItems.enableCopper, new BlockCopperBulb(false)),
	POWERED_COPPER_BULB(ConfigBlocksItems.enableCopper, new BlockCopperBulb(true), null),
	LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(0)),
	EXPOSED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(1)),
	WEATHERED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(2)),
	OXIDIZED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(3)),
	WAXED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(4)),
	WAXED_EXPOSED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(5)),
	WAXED_WEATHERED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(6)),
	WAXED_OXIDIZED_LIGHTNING_ROD(ConfigExperiments.enableLightningRod, new BlockCopperLightningRod(7)),
	DEEPSLATE(ConfigBlocksItems.enableDeepslate, new BlockDeepslate()),
	COBBLED_DEEPSLATE(ConfigBlocksItems.enableDeepslate, new BaseBlock(Material.rock).setNames("cobbled_deepslate")
			.setBlockSound(ModSounds.soundDeepslate).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6).setCreativeTab(EtFuturum.creativeTabBlocks)),
	POLISHED_DEEPSLATE(ConfigBlocksItems.enableDeepslate, new BaseBlock(Material.rock).setNames("polished_deepslate")
			.setBlockSound(ModSounds.soundPolishedDeepslate).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6).setCreativeTab(EtFuturum.creativeTabBlocks)),
	DEEPSLATE_BRICKS(ConfigBlocksItems.enableDeepslate, new BaseSubtypesBlock(Material.rock,
			"deepslate_bricks", "cracked_deepslate_bricks", "deepslate_tiles", "cracked_deepslate_tiles", "chiseled_deepslate").setNames("deepslate_bricks")
			.setBlockSound(ModSounds.soundDeepslateBricks).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 3.0f : 3.5f).setResistance(6)),
	TUFF(ConfigBlocksItems.enableTuff, new BlockTuff()),
	RAW_ORE_BLOCK(ConfigBlocksItems.enableRawOres, new BlockRawOre()),
	BASALT(ConfigBlocksItems.enableBasalt, new BlockBasalt()),
	SMOOTH_BASALT(ConfigBlocksItems.enableBasalt, new BaseBlock(Material.rock).setNames("smooth_basalt")
			.setBlockSound(ModSounds.soundBasalt).setHardness(1.25F).setResistance(7F)),
	CALCITE(ConfigBlocksItems.enableCalcite, new BaseBlock(Material.rock).setNames("calcite")
			.setBlockSound(ModSounds.soundCalcite).setHardness(0.75F).setResistance(0.75F)),
	POLISHED_CALCITE(ConfigBlocksItems.enableCalcite, new BaseSubtypesBlock(Material.rock, "polished_calcite", "polished_calcite_bricks")
			.setBlockSound(ModSounds.soundCalcite).setHardness(0.75F)),
	CALCITE_PILLAR(ConfigBlocksItems.enableCalcite, new BasePillar(Material.rock, "calcite_pillar").setBlockSound(ModSounds.soundCalcite).setHardness(0.75F)),
	SULFUR(ConfigBlocksItems.enableSulfur, new BaseSubtypesBlock(Material.rock, "sulfur", "polished_sulfur", "sulfur_bricks", "chiseled_sulfur")
			.setMapColorBaseBlock(Blocks.gold_block).setBlockSound(ModSounds.soundSulfur).setHardness(1.5F).setResistance(10.0F)),
	CINNABAR(ConfigBlocksItems.enableCinnabar, new BaseSubtypesBlock(Material.rock, "cinnabar", "polished_cinnabar", "cinnabar_bricks", "chiseled_cinnabar")
			.setMapColorBaseBlock(Blocks.netherrack).setBlockSound(ModSounds.soundCinnabar).setHardness(1.5F).setResistance(10.0F)),
	PACKED_ICE_BRICKS(ConfigBlocksItems.enablePackedIceBricks, new BaseSubtypesBlock(Material.rock, "packed_ice_bricks", "chiseled_packed_ice")
			.setMapColorBaseBlock(Blocks.packed_ice).setBlockSound(ModSounds.soundPackedIce).setHardness(0.5F)),
	SNOW_BRICKS(ConfigBlocksItems.enableSnowBricks, new BaseBlock(Material.craftedSnow).setNames("snow_bricks").setToolClass("shovel", 0).setBlockSound(Block.soundTypeSnow).setHardness(0.6F)),
	RESIN_BLOCK(ConfigBlocksItems.enableResin, new BaseBlock(Material.clay).setNames("resin_block").setMapColorBaseBlock(Blocks.hardened_clay).setBlockSound(ModSounds.soundResin)),
	RESIN_BRICKS(ConfigBlocksItems.enableResin, new BaseSubtypesBlock(Material.rock, "resin_bricks", "chiseled_resin_bricks")
			.setMapColorBaseBlock(Blocks.hardened_clay).setBlockSound(ModSounds.soundResinBricks).setHardness(1.5F).setResistance(10.0F)),
	CHISELED_SOULSHALE(ConfigBlocksItems.enableChiseledSoulshale, new BaseBlock(Material.clay).setNames("chiseled_soulshale").setToolClass("pickaxe", 0).setBlockSound(ModSounds.soundChiseledSoulshale).setHardness(2.0F).setResistance(10.0F)),
	ROOTED_DIRT(ConfigBlocksItems.enableRootedDirt, new BlockRootedDirt()),
	PALE_MOSS_BLOCK(ConfigBlocksItems.enablePaleMoss, new BlockPaleMoss()),
	REINFORCED_DEEPSLATE(ConfigBlocksItems.enableReinforcedDeepslate, new BlockReinforcedDeepslate()),
	INFESTED_DEEPSLATE(ConfigBlocksItems.enableInfestedDeepslate && ConfigBlocksItems.enableDeepslate, new BlockInfestedDeepslate()),
	FROGLIGHT(ConfigBlocksItems.enableFroglights, new BasePillar(Material.clay, "ochre_froglight", "verdant_froglight", "pearlescent_froglight")
			.setBlockSound(ModSounds.soundFroglight).setHardness(0.3F).setLightLevel(1.0F)),
	PUMPKIN(ConfigBlocksItems.enableUncarvedPumpkin, new BlockUncarvedPumpkin()),
	DRIED_KELP_BLOCK(ConfigBlocksItems.enableDriedKelpBlock, new BaseColumnBlock(Material.grass, "dried_kelp_block", "dried_kelp_side", "dried_kelp_top", "dried_kelp_bottom")
			.setToolClass("hoe", 0).setBlockSound(Block.soundTypeGrass).setHardness(0.5F).setResistance(4.2F)),
	LODESTONE(ConfigBlocksItems.enableLodestone, new BlockLodestone().setResistance(5.85F)),
	AMETHYST_BLOCK(ConfigBlocksItems.enableAmethyst, new BlockAmethystBlock()),
	BUDDING_AMETHYST(ConfigBlocksItems.enableAmethyst, new BlockBuddingAmethyst()),
	AMETHYST_CLUSTER_1(ConfigBlocksItems.enableAmethyst, new BlockAmethystCluster(0), ItemBlockAmethystCluster.class),
	AMETHYST_CLUSTER_2(ConfigBlocksItems.enableAmethyst, new BlockAmethystCluster(1), ItemBlockAmethystCluster.class),
	TINTED_GLASS(ConfigBlocksItems.enableAmethyst, new BlockTintedGlass()),

	MUD(ConfigBlocksItems.enableMud, new BlockMud()),
	PACKED_MUD(ConfigBlocksItems.enableMud, new BlockPackedMud()),
	MANGROVE_ROOTS(ConfigExperiments.enableMangroveBlocks, new BlockMangroveRoots()),
	MUDDY_MANGROVE_ROOTS(ConfigExperiments.enableMangroveBlocks, new BlockMuddyMangroveRoots()),

	MOSS_BLOCK(ConfigExperiments.enableMossAzalea, new BlockMoss()),
	MOSS_CARPET(ConfigExperiments.enableMossAzalea, new BlockMossCarpet()),
	AZALEA(ConfigExperiments.enableMossAzalea, new BlockAzalea()),
	AZALEA_LEAVES(ConfigExperiments.enableMossAzalea, new BlockAzaleaLeaves()),

	DEEPSLATE_COAL_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateOre(Blocks.coal_ore)),
	DEEPSLATE_IRON_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateOre(Blocks.iron_ore)),
	DEEPSLATE_GOLD_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateOre(Blocks.gold_ore)),
	DEEPSLATE_REDSTONE_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateRedstoneOre(false)),
	DEEPSLATE_LIT_REDSTONE_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateRedstoneOre(true), null),
	DEEPSLATE_LAPIS_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateOre(Blocks.lapis_ore)),
	DEEPSLATE_DIAMOND_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateOre(Blocks.diamond_ore)),
	DEEPSLATE_EMERALD_ORE(ConfigBlocksItems.enableDeepslate && ConfigBlocksItems.enableDeepslateOres, new BlockDeepslateOre(Blocks.emerald_ore)),
	OBSERVER(ConfigMixins.enableObservers, new BlockObserver()),
	TARGET(ConfigBlocksItems.enableTarget, new BlockTarget()),

	RED_SANDSTONE_SLAB(ConfigBlocksItems.enableRedSandstone, new BlockRedSandstoneSlab(false)),
	DOUBLE_RED_SANDSTONE_SLAB(ConfigBlocksItems.enableRedSandstone, new BlockRedSandstoneSlab(true)),
	PURPUR_SLAB(ConfigBlocksItems.enableChorusFruit, new BlockPurpurSlab(false)),
	DOUBLE_PURPUR_SLAB(ConfigBlocksItems.enableChorusFruit, new BlockPurpurSlab(true)),
	STONE_SLAB(ConfigBlocksItems.enableExtraVanillaSlabs, new BlockStoneSlab1(false)),
	DOUBLE_STONE_SLAB(ConfigBlocksItems.enableExtraVanillaSlabs, new BlockStoneSlab1(true)),
	STONE_SLAB_2(ConfigBlocksItems.enableStones, new BaseSlab(false, Material.rock,
			"granite", "polished_granite", "diorite", "polished_diorite", "andesite", "polished_andesite").setUnlocalizedNameWithPrefix("stone_slab_2")
			.setHardness(2F).setResistance(6F)),
	DOUBLE_STONE_SLAB_2(ConfigBlocksItems.enableStones, new BaseSlab(true, Material.rock,
			"granite", "polished_granite", "diorite", "polished_diorite", "andesite", "polished_andesite").setUnlocalizedNameWithPrefix("stone_slab_2")
			.setHardness(2F).setResistance(6F)),
	SMOOTH_SANDSTONE_SLAB(ConfigBlocksItems.enableSmoothSandstone, new BlockSmoothSandstoneSlab(0, false)),
	DOUBLE_SMOOTH_SANDSTONE_SLAB(ConfigBlocksItems.enableSmoothSandstone, new BlockSmoothSandstoneSlab(0, true)),
	SMOOTH_RED_SANDSTONE_SLAB(ConfigBlocksItems.enableRedSandstone, new BlockSmoothSandstoneSlab(1, false)),
	DOUBLE_SMOOTH_RED_SANDSTONE_SLAB(ConfigBlocksItems.enableSmoothSandstone, new BlockSmoothSandstoneSlab(1, true)),
	PRISMARINE_SLAB(ConfigBlocksItems.enablePrismarine, new BaseSlab(false, Material.rock, "prismarine", "prismarine_bricks", "dark_prismarine")
			.setHardness(1.5F).setResistance(6.0F),
			BaseSlabItemBlock.class),
	DOUBLE_PRISMARINE_SLAB(ConfigBlocksItems.enablePrismarine, new BaseSlab(true, Material.rock, "prismarine", "prismarine_bricks", "dark_prismarine")
			.setHardness(1.5F).setResistance(6.0F),
			BaseSlabItemBlock.class),
	SMOOTH_QUARTZ_SLAB(ConfigBlocksItems.enableSmoothQuartz, new BlockSmoothQuartzSlab(false)),
	DOUBLE_SMOOTH_QUARTZ_SLAB(ConfigBlocksItems.enableSmoothQuartz, new BlockSmoothQuartzSlab(true)),
	RED_NETHERBRICK_SLAB(ConfigBlocksItems.enableNewNetherBricks, new BaseSlab(false, Material.rock, "red_nether_bricks")
			.setResistance(10).setHardness(2.0F),
			BaseSlabItemBlock.class),
	DOUBLE_RED_NETHERBRICK_SLAB(ConfigBlocksItems.enableNewNetherBricks, new BaseSlab(true, Material.rock, "red_nether_bricks")
			.setResistance(10).setHardness(2.0F),
			BaseSlabItemBlock.class),
	END_BRICK_SLAB(ConfigBlocksItems.enableChorusFruit, new BaseSlab(false, Material.rock, "end_bricks")
			.setResistance(9).setHardness(3.0F),
			BaseSlabItemBlock.class),
	DOUBLE_END_BRICK_SLAB(ConfigBlocksItems.enableChorusFruit, new BaseSlab(true, Material.rock, "end_bricks")
			.setResistance(9).setHardness(3.0F),
			BaseSlabItemBlock.class),
	DEEPSLATE_SLAB(ConfigBlocksItems.enableDeepslate, new BaseSlab(false, Material.rock, "cobbled_deepslate", "polished_deepslate").setNames("deepslate_slab")
			.setBlockSound(ModSounds.soundDeepslate).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6)),
	DOUBLE_DEEPSLATE_SLAB(ConfigBlocksItems.enableDeepslate, new BaseSlab(true, Material.rock, "cobbled_deepslate", "polished_deepslate").setNames("deepslate_slab")
			.setBlockSound(ModSounds.soundDeepslate).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6)),
	DEEPSLATE_BRICK_SLAB(ConfigBlocksItems.enableDeepslate, new BaseSlab(false, Material.rock, "deepslate_bricks", "deepslate_tiles")
			.setBlockSound(ModSounds.soundDeepslateBricks).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6)),
	DOUBLE_DEEPSLATE_BRICK_SLAB(ConfigBlocksItems.enableDeepslate, new BaseSlab(true, Material.rock, "deepslate_bricks", "deepslate_tiles")
			.setBlockSound(ModSounds.soundDeepslateBricks).setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6)),
	TUFF_SLAB(ConfigBlocksItems.enableDeepslate, new BaseSlab(false, Material.rock, "tuff", "polished_tuff", "tuff_bricks")
			.setBlockSound(ModSounds.soundTuff).setHardness(1.5F).setResistance(6)),
	DOUBLE_TUFF_SLAB(ConfigBlocksItems.enableDeepslate, new BaseSlab(true, Material.rock, "tuff", "polished_tuff", "tuff_bricks")
			.setBlockSound(ModSounds.soundTuff).setHardness(1.5F).setResistance(6)),
	MUD_BRICK_SLAB(ConfigBlocksItems.enableMud, new BaseSlab(false, Material.rock, "mud_bricks")
			.setBlockSound(ModSounds.soundMudBricks).setHardness(3).setResistance(6)),
	DOUBLE_MUD_BRICK_SLAB(ConfigBlocksItems.enableMud, new BaseSlab(true, Material.rock, "mud_bricks")
			.setBlockSound(ModSounds.soundMudBricks).setHardness(3).setResistance(6)),
	CALCITE_SLAB(ConfigBlocksItems.enableCalcite, new BlockCalciteSlab(false, Material.rock, "calcite", "polished_calcite", "polished_calcite_bricks").setNames("calcite_slab")
			.setBlockSound(ModSounds.soundCalcite).setHardness(0.75F)),
	DOUBLE_CALCITE_SLAB(ConfigBlocksItems.enableCalcite, new BlockCalciteSlab(true, Material.rock, "calcite", "polished_calcite", "polished_calcite_bricks").setNames("calcite_slab")
			.setBlockSound(ModSounds.soundCalcite).setHardness(0.75F)),
	SULFUR_SLAB(ConfigBlocksItems.enableSulfur, new BaseSlab(false, Material.rock, "sulfur", "polished_sulfur", "sulfur_bricks").setNames("sulfur_slab")
			.setMapColorBaseBlock(Blocks.gold_block).setBlockSound(ModSounds.soundSulfur).setHardness(1.5F).setResistance(10.0F)),
	DOUBLE_SULFUR_SLAB(ConfigBlocksItems.enableSulfur, new BaseSlab(true, Material.rock, "sulfur", "polished_sulfur", "sulfur_bricks").setNames("sulfur_slab")
			.setMapColorBaseBlock(Blocks.gold_block).setBlockSound(ModSounds.soundSulfur).setHardness(1.5F).setResistance(10.0F)),
	CINNABAR_SLAB(ConfigBlocksItems.enableCinnabar, new BaseSlab(false, Material.rock, "cinnabar", "polished_cinnabar", "cinnabar_bricks").setNames("cinnabar_slab")
			.setMapColorBaseBlock(Blocks.netherrack).setBlockSound(ModSounds.soundCinnabar).setHardness(1.5F).setResistance(10.0F)),
	DOUBLE_CINNABAR_SLAB(ConfigBlocksItems.enableCinnabar, new BaseSlab(true, Material.rock, "cinnabar", "polished_cinnabar", "cinnabar_bricks").setNames("cinnabar_slab")
			.setMapColorBaseBlock(Blocks.netherrack).setBlockSound(ModSounds.soundCinnabar).setHardness(1.5F).setResistance(10.0F)),
	PACKED_ICE_BRICK_SLAB(ConfigBlocksItems.enablePackedIceBricks, new BaseSlab(false, Material.rock, "packed_ice_bricks").setNames("packed_ice_brick_slab")
			.setMapColorBaseBlock(Blocks.packed_ice).setBlockSound(ModSounds.soundPackedIce).setHardness(0.5F)),
	DOUBLE_PACKED_ICE_BRICK_SLAB(ConfigBlocksItems.enablePackedIceBricks, new BaseSlab(true, Material.rock, "packed_ice_bricks").setNames("packed_ice_brick_slab")
			.setMapColorBaseBlock(Blocks.packed_ice).setBlockSound(ModSounds.soundPackedIce).setHardness(0.5F)),
	SNOW_BRICK_SLAB(ConfigBlocksItems.enableSnowBricks, new BaseSlab(false, Material.craftedSnow, "snow_bricks").setNames("snow_brick_slab")
			.setToolClass("shovel", 0).setBlockSound(Block.soundTypeSnow).setHardness(0.6F)),
	DOUBLE_SNOW_BRICK_SLAB(ConfigBlocksItems.enableSnowBricks, new BaseSlab(true, Material.craftedSnow, "snow_bricks").setNames("snow_brick_slab")
			.setToolClass("shovel", 0).setBlockSound(Block.soundTypeSnow).setHardness(0.6F)),
	RESIN_BRICK_SLAB(ConfigBlocksItems.enableResin, new BaseSlab(false, Material.rock, "resin_bricks").setNames("resin_brick_slab")
			.setMapColorBaseBlock(Blocks.hardened_clay).setBlockSound(ModSounds.soundResinBricks).setHardness(1.5F).setResistance(10.0F)),
	DOUBLE_RESIN_BRICK_SLAB(ConfigBlocksItems.enableResin, new BaseSlab(true, Material.rock, "resin_bricks").setNames("resin_brick_slab")
			.setMapColorBaseBlock(Blocks.hardened_clay).setBlockSound(ModSounds.soundResinBricks).setHardness(1.5F).setResistance(10.0F)),
	CONCRETE_SLAB(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BlockColoredSlab(false, Material.rock, CONCRETE.get(), 0, "concrete").setBlockSound(Block.soundTypeStone).setHardness(1.8F)),
	DOUBLE_CONCRETE_SLAB(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BlockColoredSlab(true, Material.rock, CONCRETE.get(), 0, "concrete").setBlockSound(Block.soundTypeStone).setHardness(1.8F)),
	CONCRETE_SLAB_2(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BlockColoredSlab(false, Material.rock, CONCRETE.get(), 8, "concrete").setBlockSound(Block.soundTypeStone).setHardness(1.8F)),
	DOUBLE_CONCRETE_SLAB_2(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BlockColoredSlab(true, Material.rock, CONCRETE.get(), 8, "concrete").setBlockSound(Block.soundTypeStone).setHardness(1.8F)),
	WOOL_SLAB(ConfigBlocksItems.enableWoolStairsAndSlabs, new BlockColoredSlab(false, Material.cloth, Blocks.wool, 0, "wool").setBlockSound(Block.soundTypeCloth).setHardness(0.8F)),
	DOUBLE_WOOL_SLAB(ConfigBlocksItems.enableWoolStairsAndSlabs, new BlockColoredSlab(true, Material.cloth, Blocks.wool, 0, "wool").setBlockSound(Block.soundTypeCloth).setHardness(0.8F)),
	WOOL_SLAB_2(ConfigBlocksItems.enableWoolStairsAndSlabs, new BlockColoredSlab(false, Material.cloth, Blocks.wool, 8, "wool").setBlockSound(Block.soundTypeCloth).setHardness(0.8F)),
	DOUBLE_WOOL_SLAB_2(ConfigBlocksItems.enableWoolStairsAndSlabs, new BlockColoredSlab(true, Material.cloth, Blocks.wool, 8, "wool").setBlockSound(Block.soundTypeCloth).setHardness(0.8F)),
	CUT_COPPER_SLAB(ConfigBlocksItems.enableCopper, new BlockCutCopperSlab(false)),
	DOUBLE_CUT_COPPER_SLAB(ConfigBlocksItems.enableCopper, new BlockCutCopperSlab(true)),

	PRISMARINE_STAIRS(ConfigBlocksItems.enablePrismarine, new BaseStairs(PRISMARINE_BLOCK.get(), 0).setUnlocalizedNameWithPrefix("prismarine")),
	PRISMARINE_STAIRS_BRICK(ConfigBlocksItems.enablePrismarine, new BaseStairs(PRISMARINE_BLOCK.get(), 1).setUnlocalizedNameWithPrefix("prismarine_brick")),
	PRISMARINE_STAIRS_DARK(ConfigBlocksItems.enablePrismarine, new BaseStairs(PRISMARINE_BLOCK.get(), 2).setUnlocalizedNameWithPrefix("dark_prismarine")),
	SMOOTH_SANDSTONE_STAIRS(ConfigBlocksItems.enableSmoothSandstone, new BaseStairs(SMOOTH_SANDSTONE.get(), 0)),
	SMOOTH_RED_SANDSTONE_STAIRS(ConfigBlocksItems.enableRedSandstone, new BaseStairs(SMOOTH_RED_SANDSTONE.get(), 0)),
	SMOOTH_QUARTZ_STAIRS(ConfigBlocksItems.enableSmoothQuartz, new BaseStairs(SMOOTH_QUARTZ.get(), 0)),
	RED_NETHERBRICK_STAIRS(ConfigBlocksItems.enableNewNetherBricks, new BaseStairs(RED_NETHERBRICK.get(), 0).setUnlocalizedNameWithPrefix("red_nether_brick")),
	GRANITE_STAIRS(ConfigBlocksItems.enableStones, new BaseStairs(STONE.get(), 1).setUnlocalizedNameWithPrefix("granite")),
	POLISHED_GRANITE_STAIRS(ConfigBlocksItems.enableStones, new BaseStairs(STONE.get(), 2).setUnlocalizedNameWithPrefix("polished_granite")),
	DIORITE_STAIRS(ConfigBlocksItems.enableStones, new BaseStairs(STONE.get(), 3).setUnlocalizedNameWithPrefix("diorite")),
	POLISHED_DIORITE_STAIRS(ConfigBlocksItems.enableStones, new BaseStairs(STONE.get(), 4).setUnlocalizedNameWithPrefix("polished_diorite")),
	ANDESITE_STAIRS(ConfigBlocksItems.enableStones, new BaseStairs(STONE.get(), 5).setUnlocalizedNameWithPrefix("andesite")),
	POLISHED_ANDESITE_STAIRS(ConfigBlocksItems.enableStones, new BaseStairs(STONE.get(), 6).setUnlocalizedNameWithPrefix("polished_andesite")),
	MOSSY_STONE_BRICK_STAIRS(ConfigBlocksItems.enableExtraVanillaStairs, new BaseStairs(Blocks.stonebrick, 1).setUnlocalizedNameWithPrefix("mossy_stone_brick")),
	MOSSY_COBBLESTONE_STAIRS(ConfigBlocksItems.enableExtraVanillaStairs, new BaseStairs(Blocks.mossy_cobblestone, 0).setUnlocalizedNameWithPrefix("mossy_cobblestone")),
	STONE_STAIRS(ConfigBlocksItems.enableExtraVanillaStairs, new BaseStairs(Blocks.stone, 0)),
	END_BRICK_STAIRS(ConfigBlocksItems.enableChorusFruit, new BaseStairs(END_BRICKS.get(), 0)),
	RED_SANDSTONE_STAIRS(ConfigBlocksItems.enableRedSandstone, new BaseStairs(RED_SANDSTONE.get(), 0)),
	PURPUR_STAIRS(ConfigBlocksItems.enableChorusFruit, new BaseStairs(PURPUR_BLOCK.get(), 0).setUnlocalizedNameWithPrefix("purpur")),
	COBBLED_DEEPSLATE_STAIRS(ConfigBlocksItems.enableDeepslate, new BaseStairs(COBBLED_DEEPSLATE.get(), 0)),
	POLISHED_DEEPSLATE_STAIRS(ConfigBlocksItems.enableDeepslate, new BaseStairs(POLISHED_DEEPSLATE.get(), 0)),
	DEEPSLATE_BRICK_STAIRS(ConfigBlocksItems.enableDeepslate, new BaseStairs(DEEPSLATE_BRICKS.get(), 0)),
	DEEPSLATE_TILE_STAIRS(ConfigBlocksItems.enableDeepslate, new BaseStairs(DEEPSLATE_BRICKS.get(), 2).setUnlocalizedNameWithPrefix("deepslate_tile")
			.setBlockSound(ModSounds.soundDeepslateTiles)),
	TUFF_STAIRS(ConfigBlocksItems.enableTuff, new BaseStairs(TUFF.get(), 0).setBlockSound(ModSounds.soundTuff)),
	POLISHED_TUFF_STAIRS(ConfigBlocksItems.enableTuff, new BaseStairs(TUFF.get(), 1).setUnlocalizedNameWithPrefix("polished_tuff")
			.setBlockSound(ModSounds.soundPolishedTuff)),
	TUFF_BRICK_STAIRS(ConfigBlocksItems.enableTuff, new BaseStairs(TUFF.get(), 2).setUnlocalizedNameWithPrefix("tuff_bricks")
			.setBlockSound(ModSounds.soundTuffBricks)),
	MUD_BRICK_STAIRS(ConfigBlocksItems.enableMud, new BaseStairs(PACKED_MUD.get(), 1).setUnlocalizedNameWithPrefix("mud_brick")
			.setBlockSound(ModSounds.soundMudBricks)),
	CALCITE_STAIRS(ConfigBlocksItems.enableCalcite, new BaseStairs(CALCITE.get(), 0).setUnlocalizedNameWithPrefix("calcite").setBlockSound(ModSounds.soundCalcite)),
	POLISHED_CALCITE_STAIRS(ConfigBlocksItems.enableCalcite, new BaseStairs(POLISHED_CALCITE.get(), 0).setUnlocalizedNameWithPrefix("polished_calcite").setBlockSound(ModSounds.soundCalcite)),
	POLISHED_CALCITE_BRICK_STAIRS(ConfigBlocksItems.enableCalcite, new BaseStairs(POLISHED_CALCITE.get(), 1).setUnlocalizedNameWithPrefix("polished_calcite_brick").setBlockSound(ModSounds.soundCalcite)),
	SULFUR_STAIRS(ConfigBlocksItems.enableSulfur, new BaseStairs(SULFUR.get(), 0).setUnlocalizedNameWithPrefix("sulfur").setBlockSound(ModSounds.soundSulfur)),
	POLISHED_SULFUR_STAIRS(ConfigBlocksItems.enableSulfur, new BaseStairs(SULFUR.get(), 1).setUnlocalizedNameWithPrefix("polished_sulfur").setBlockSound(ModSounds.soundSulfur)),
	SULFUR_BRICK_STAIRS(ConfigBlocksItems.enableSulfur, new BaseStairs(SULFUR.get(), 2).setUnlocalizedNameWithPrefix("sulfur_brick").setBlockSound(ModSounds.soundSulfur)),
	CINNABAR_STAIRS(ConfigBlocksItems.enableCinnabar, new BaseStairs(CINNABAR.get(), 0).setUnlocalizedNameWithPrefix("cinnabar").setBlockSound(ModSounds.soundCinnabar)),
	POLISHED_CINNABAR_STAIRS(ConfigBlocksItems.enableCinnabar, new BaseStairs(CINNABAR.get(), 1).setUnlocalizedNameWithPrefix("polished_cinnabar").setBlockSound(ModSounds.soundCinnabar)),
	CINNABAR_BRICK_STAIRS(ConfigBlocksItems.enableCinnabar, new BaseStairs(CINNABAR.get(), 2).setUnlocalizedNameWithPrefix("cinnabar_brick").setBlockSound(ModSounds.soundCinnabar)),
	PACKED_ICE_BRICK_STAIRS(ConfigBlocksItems.enablePackedIceBricks, new BaseStairs(PACKED_ICE_BRICKS.get(), 0).setUnlocalizedNameWithPrefix("packed_ice_brick").setBlockSound(ModSounds.soundPackedIce)),
	SNOW_BRICK_STAIRS(ConfigBlocksItems.enableSnowBricks, new BaseStairs(SNOW_BRICKS.get(), 0).setUnlocalizedNameWithPrefix("snow_brick").setToolClass("shovel", 0).setBlockSound(Block.soundTypeSnow)),
	RESIN_BRICK_STAIRS(ConfigBlocksItems.enableResin, new BaseStairs(RESIN_BRICKS.get(), 0).setUnlocalizedNameWithPrefix("resin_brick").setBlockSound(ModSounds.soundResinBricks)),
	WHITE_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 0).setUnlocalizedNameWithPrefix("white_concrete").setBlockSound(Block.soundTypeStone)),
	ORANGE_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 1).setUnlocalizedNameWithPrefix("orange_concrete").setBlockSound(Block.soundTypeStone)),
	MAGENTA_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 2).setUnlocalizedNameWithPrefix("magenta_concrete").setBlockSound(Block.soundTypeStone)),
	LIGHT_BLUE_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 3).setUnlocalizedNameWithPrefix("light_blue_concrete").setBlockSound(Block.soundTypeStone)),
	YELLOW_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 4).setUnlocalizedNameWithPrefix("yellow_concrete").setBlockSound(Block.soundTypeStone)),
	LIME_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 5).setUnlocalizedNameWithPrefix("lime_concrete").setBlockSound(Block.soundTypeStone)),
	PINK_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 6).setUnlocalizedNameWithPrefix("pink_concrete").setBlockSound(Block.soundTypeStone)),
	GRAY_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 7).setUnlocalizedNameWithPrefix("gray_concrete").setBlockSound(Block.soundTypeStone)),
	LIGHT_GRAY_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 8).setUnlocalizedNameWithPrefix("light_gray_concrete").setBlockSound(Block.soundTypeStone)),
	CYAN_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 9).setUnlocalizedNameWithPrefix("cyan_concrete").setBlockSound(Block.soundTypeStone)),
	PURPLE_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 10).setUnlocalizedNameWithPrefix("purple_concrete").setBlockSound(Block.soundTypeStone)),
	BLUE_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 11).setUnlocalizedNameWithPrefix("blue_concrete").setBlockSound(Block.soundTypeStone)),
	BROWN_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 12).setUnlocalizedNameWithPrefix("brown_concrete").setBlockSound(Block.soundTypeStone)),
	GREEN_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 13).setUnlocalizedNameWithPrefix("green_concrete").setBlockSound(Block.soundTypeStone)),
	RED_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 14).setUnlocalizedNameWithPrefix("red_concrete").setBlockSound(Block.soundTypeStone)),
	BLACK_CONCRETE_STAIRS(ConfigBlocksItems.enableConcrete && ConfigBlocksItems.enableConcreteStairsAndSlabs, new BaseStairs(CONCRETE.get(), 15).setUnlocalizedNameWithPrefix("black_concrete").setBlockSound(Block.soundTypeStone)),
	WHITE_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 0).setUnlocalizedNameWithPrefix("white_wool").setBlockSound(Block.soundTypeCloth)),
	ORANGE_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 1).setUnlocalizedNameWithPrefix("orange_wool").setBlockSound(Block.soundTypeCloth)),
	MAGENTA_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 2).setUnlocalizedNameWithPrefix("magenta_wool").setBlockSound(Block.soundTypeCloth)),
	LIGHT_BLUE_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 3).setUnlocalizedNameWithPrefix("light_blue_wool").setBlockSound(Block.soundTypeCloth)),
	YELLOW_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 4).setUnlocalizedNameWithPrefix("yellow_wool").setBlockSound(Block.soundTypeCloth)),
	LIME_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 5).setUnlocalizedNameWithPrefix("lime_wool").setBlockSound(Block.soundTypeCloth)),
	PINK_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 6).setUnlocalizedNameWithPrefix("pink_wool").setBlockSound(Block.soundTypeCloth)),
	GRAY_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 7).setUnlocalizedNameWithPrefix("gray_wool").setBlockSound(Block.soundTypeCloth)),
	LIGHT_GRAY_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 8).setUnlocalizedNameWithPrefix("light_gray_wool").setBlockSound(Block.soundTypeCloth)),
	CYAN_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 9).setUnlocalizedNameWithPrefix("cyan_wool").setBlockSound(Block.soundTypeCloth)),
	PURPLE_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 10).setUnlocalizedNameWithPrefix("purple_wool").setBlockSound(Block.soundTypeCloth)),
	BLUE_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 11).setUnlocalizedNameWithPrefix("blue_wool").setBlockSound(Block.soundTypeCloth)),
	BROWN_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 12).setUnlocalizedNameWithPrefix("brown_wool").setBlockSound(Block.soundTypeCloth)),
	GREEN_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 13).setUnlocalizedNameWithPrefix("green_wool").setBlockSound(Block.soundTypeCloth)),
	RED_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 14).setUnlocalizedNameWithPrefix("red_wool").setBlockSound(Block.soundTypeCloth)),
	BLACK_WOOL_STAIRS(ConfigBlocksItems.enableWoolStairsAndSlabs, new BaseStairs(Blocks.wool, 15).setUnlocalizedNameWithPrefix("black_wool").setBlockSound(Block.soundTypeCloth)),
	CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(4)),
	EXPOSED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(5)),
	WEATHERED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(6)),
	OXIDIZED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(7)),
	WAXED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(12)),
	WAXED_EXPOSED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(13)),
	WAXED_WEATHERED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(14)),
	WAXED_OXIDIZED_CUT_COPPER_STAIRS(ConfigBlocksItems.enableCopper, new BlockCutCopperStairs(15)),


	STONE_WALL(ConfigBlocksItems.enableExtraVanillaWalls, new BlockStoneWall()),
	NETHER_BRICK_WALL(ConfigBlocksItems.enableExtraVanillaWalls, new BaseWall(Material.rock, "nether_brick")
			.setBlockSound(ModSounds.soundNetherBricks).setHardness(2F).setResistance(10F)),
	STONE_WALL_2(ConfigBlocksItems.enableStones, new BaseWall(Material.rock, "granite", "diorite", "andesite")
			.setHardness(1.5F).setResistance(6.0F)),
	RED_SANDSTONE_WALL(ConfigBlocksItems.enableRedSandstone, new BaseWall(Material.rock, "red_sandstone")
			.setHardness(0.8F)),
	PRISMARINE_WALL(ConfigBlocksItems.enablePrismarine, new BaseWall(Material.rock, "prismarine")
			.setHardness(1.5F).setResistance(10.0F)),
	RED_NETHER_BRICK_WALL(ConfigBlocksItems.enableNewNetherBricks, new BaseWall( Material.rock, "red_nether_bricks")
			.setBlockSound(ModSounds.soundNetherBricks).setHardness(2F).setResistance(10F)),
	END_BRICK_WALL(ConfigBlocksItems.enableChorusFruit, new BaseWall(Material.rock, "end_bricks")
			.setHardness(3.0F).setResistance(9.0F)),
	DEEPSLATE_WALL(ConfigBlocksItems.enableDeepslate, new BaseWall(Material.rock, "cobbled_deepslate", "polished_deepslate")
			.setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 2.0f : 3.5f).setResistance(6.0F)),
	DEEPSLATE_BRICK_WALL(ConfigBlocksItems.enableDeepslate, new BaseWall(Material.rock, "deepslate_bricks", "deepslate_tiles")
			.setHardness(ConfigFunctions.useStoneHardnessForDeepslate ? 1.5f : 3.5f).setResistance(6.0F)),
	TUFF_WALL(ConfigBlocksItems.enableTuff, new BaseWall(Material.rock, "tuff", "polished_tuff", "tuff_bricks")
			.setBlockSound(ModSounds.soundTuff).setHardness(1.5F).setResistance(6.0F)),
	MUD_BRICK_WALL(ConfigBlocksItems.enableMud, new BaseWall(Material.rock, "mud_bricks").setBlockSound(ModSounds.soundMudBricks)
			.setHardness(1.5F).setResistance(3.0F)),
	CALCITE_WALL(ConfigBlocksItems.enableCalcite, new BaseWall(Material.rock, "calcite", "polished_calcite", "polished_calcite_bricks").setBlockSound(ModSounds.soundCalcite)
			.setHardness(0.75F).setResistance(1.25F)),
	SULFUR_WALL(ConfigBlocksItems.enableSulfur, new BaseWall(Material.rock, "sulfur", "polished_sulfur", "sulfur_bricks").setMapColorBaseBlock(Blocks.gold_block).setBlockSound(ModSounds.soundSulfur)
			.setHardness(1.5F).setResistance(10.0F)),
	CINNABAR_WALL(ConfigBlocksItems.enableCinnabar, new BaseWall(Material.rock, "cinnabar", "polished_cinnabar", "cinnabar_bricks").setMapColorBaseBlock(Blocks.netherrack).setBlockSound(ModSounds.soundCinnabar)
			.setHardness(1.5F).setResistance(10.0F)),
	PACKED_ICE_BRICK_WALL(ConfigBlocksItems.enablePackedIceBricks, new BaseWall(Material.rock, "packed_ice_bricks").setMapColorBaseBlock(Blocks.packed_ice).setBlockSound(ModSounds.soundPackedIce)
			.setHardness(0.5F).setResistance(0.84F)),
	SNOW_BRICK_WALL(ConfigBlocksItems.enableSnowBricks, new BaseWall(Material.craftedSnow, "snow_bricks").setToolClass("shovel", 0).setBlockSound(Block.soundTypeSnow)
			.setHardness(0.6F).setResistance(1.0F)),
	RESIN_BRICK_WALL(ConfigBlocksItems.enableResin, new BaseWall(Material.rock, "resin_bricks").setMapColorBaseBlock(Blocks.hardened_clay).setBlockSound(ModSounds.soundResinBricks)
			.setHardness(1.5F).setResistance(10.0F)),
	
	COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(0)),
	EXPOSED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(1)),
	WEATHERED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(2)),
	OXIDIZED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(3)),
	WAXED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(8)),
	WAXED_EXPOSED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(9)),
	WAXED_WEATHERED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(10)),
	WAXED_OXIDIZED_COPPER_DOOR(ConfigBlocksItems.enableCopper, new BlockCopperDoor(11)),

	COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(0)),
	EXPOSED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(1)),
	WEATHERED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(2)),
	OXIDIZED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(3)),
	WAXED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(8)),
	WAXED_EXPOSED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(9)),
	WAXED_WEATHERED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(10)),
	WAXED_OXIDIZED_COPPER_TRAPDOOR(ConfigBlocksItems.enableCopper, new BlockCopperTrapdoor(11)),

	COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(0)),
	EXPOSED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(1)),
	WEATHERED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(2)),
	OXIDIZED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(3)),
	WAXED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(4)),
	WAXED_EXPOSED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(5)),
	WAXED_WEATHERED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(6)),
	WAXED_OXIDIZED_COPPER_BARS(ConfigBlocksItems.enableCopper, new BlockCopperBars(7)),

	COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(0)),
	EXPOSED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(1)),
	WEATHERED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(2)),
	OXIDIZED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(3)),
	WAXED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(4)),
	WAXED_EXPOSED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(5)),
	WAXED_WEATHERED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(6)),
	WAXED_OXIDIZED_COPPER_CHAIN(ConfigBlocksItems.enableCopper, new BlockCopperChain(7)),

	COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(0), ItemBlockLantern.class),
	EXPOSED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(1), ItemBlockLantern.class),
	WEATHERED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(2), ItemBlockLantern.class),
	OXIDIZED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(3), ItemBlockLantern.class),
	WAXED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(4), ItemBlockLantern.class),
	WAXED_EXPOSED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(5), ItemBlockLantern.class),
	WAXED_WEATHERED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(6), ItemBlockLantern.class),
	WAXED_OXIDIZED_COPPER_LANTERN(ConfigBlocksItems.enableCopper, new BlockCopperLantern(7), ItemBlockLantern.class),

	COPPER_TORCH(ConfigBlocksItems.enableCopper, new BlockCopperTorch()),

	IRON_TRAPDOOR(ConfigBlocksItems.enableIronTrapdoor, new BlockIronTrapdoor()),
	MAGMA(ConfigBlocksItems.enableMagmaBlock, new BlockMagma()),
	LANTERN(ConfigBlocksItems.enableLantern, new BlockLantern("lantern", 15), ItemBlockLantern.class),
	SOUL_LANTERN(ConfigBlocksItems.enableLantern && ConfigBlocksItems.enableSoulLighting, new BlockLantern("soul_lantern", 10), ItemBlockLantern.class),
	SOUL_TORCH(ConfigBlocksItems.enableSoulLighting, new BlockSoulTorch()),
	SMOKER(ConfigBlocksItems.enableSmoker, new BlockSmoker(false)),
	LIT_SMOKER(ConfigBlocksItems.enableSmoker, new BlockSmoker(true), null),
	BLAST_FURNACE(ConfigBlocksItems.enableBlastFurnace, new BlockBlastFurnace(false)),
	LIT_BLAST_FURNACE(ConfigBlocksItems.enableBlastFurnace, new BlockBlastFurnace(true), null),
	SHULKER_BOX(ConfigBlocksItems.enableShulkerBoxes, new BlockShulkerBox(), ItemBlockShulkerBox.class),
	SMITHING_TABLE(ConfigBlocksItems.enableSmithingTable, new BlockSmithingTable()),
	COMPOSTER(ConfigBlocksItems.enableComposter, new BlockComposter()),
	STONECUTTER(ConfigBlocksItems.enableStonecutter, new BlockStonecutter()),
	FLETCHING_TABLE(ConfigBlocksItems.enableFletchingTable, new BlockFletchingTable(), ItemBlockDecorationWorkbench.class),
	CARTOGRAPHY_TABLE(ConfigBlocksItems.enableCartographyTable, new BlockCartographyTable()),
	LOOM(ConfigBlocksItems.enableLoom, new BlockLoom()),
	DRIPSTONE_BLOCK(ConfigExperiments.enableDripstone, new BaseBlock(Material.rock).setNames("dripstone_block")
			.setBlockSound(ModSounds.soundDripstoneBlock).setHardness(1.5F).setResistance(1F)),
	POINTED_DRIPSTONE(ConfigExperiments.enableDripstone, new BlockPointedDripstone()),
	HONEY_BLOCK(ConfigBlocksItems.enableHoney, new BlockHoney()),
	HONEYCOMB_BLOCK(ConfigBlocksItems.enableHoney, new BaseBlock(Material.clay).setNames("honeycomb_block")
			.setBlockSound(ModSounds.soundCoralBlock).setHardness(0.6F).setResistance(0.6F)),
	BEEHIVE(ConfigEntities.enableBees, new BlockBeeHive().setHiveType("beehive", true)),
	BEE_NEST(ConfigEntities.enableBees, new BlockBeeHive().setHiveType("bee_nest", true)),
	CHAIN(ConfigBlocksItems.enableChain, new BlockChain()),
	BREWING_STAND(ConfigBlocksItems.enableBrewingStands, new BlockNewBrewingStand()),
	BEACON(ConfigBlocksItems.enableColourfulBeacons, new BlockNewBeacon()),
	ENCHANTMENT_TABLE(ConfigBlocksItems.enableEnchantingTable, new BlockNewEnchantmentTable()),
	ANVIL(ConfigBlocksItems.enableAnvil, new BlockNewAnvil(), ItemAnvilBlock.class),
	DAYLIGHT_DETECTOR(ConfigBlocksItems.enableInvertedDaylightSensor && ConfigBlocksItems.enableOldBaseDaylightSensor, new BlockNewDaylightSensor()),
	FROSTED_ICE(ConfigEnchantsPotions.enableFrostWalker, new BlockFrostedIce(), null),
	LAVA_CAULDRON(ConfigBlocksItems.enableLavaCauldrons, new BlockLavaCauldron(), null),
	POWDER_SNOW_CAULDRON(ConfigBlocksItems.enablePowderSnow && ConfigFunctions.enableModernCauldrons, new BlockPowderSnowCauldron(), null),
	POTION_CAULDRON(ConfigBlocksItems.enablePotionCauldron, new BlockPotionCauldron(), null),
	BUBBLE_COLUMN(ConfigBlocksItems.enableBubbleColumns, new BlockBubbleColumn(new Block[]{Blocks.soul_sand}, new Block[]{MAGMA.get()}), null),

	// barrels + iron barrels
	BARREL(ConfigBlocksItems.enableBarrel, new BlockBarrel(TileEntityBarrel.BarrelType.VANILLA), ItemBlockBarrel.class),
	IRON_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.IRON), ItemBlockBarrel.class),
	GOLD_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.GOLD), ItemBlockBarrel.class),
	DIAMOND_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.DIAMOND), ItemBlockBarrel.class),
	COPPER_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.COPPER), ItemBlockBarrel.class),
	SILVER_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.SILVER), ItemBlockBarrel.class),
	STEEL_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.STEEL), ItemBlockBarrel.class),
	OBSIDIAN_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.OBSIDIAN), ItemBlockBarrel.class),
	DARKSTEEL_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.DARKSTEEL), ItemBlockBarrel.class),
	NETHERITE_BARREL(ModsList.IRON_CHEST.isLoaded() && ConfigBlocksItems.enableBarrel && ConfigModCompat.barrelIronChest, new BlockBarrel(TileEntityBarrel.BarrelType.NETHERITE), ItemBlockBarrel.class),

	BLACKSTONE(ConfigBlocksItems.enableBlackstone, new BlockBlackstone()),
	GILDED_BLACKSTONE(ConfigBlocksItems.enableBlackstone, new BlockGildedBlackstone()),
	BLACKSTONE_SLAB(ConfigBlocksItems.enableBlackstone, new BlockBlackstoneSlab(false)),
	DOUBLE_BLACKSTONE_SLAB(ConfigBlocksItems.enableBlackstone, new BlockBlackstoneSlab(true)),

	BLACKSTONE_STAIRS(ConfigBlocksItems.enableBlackstone, new BaseStairs(ModBlocks.BLACKSTONE.get(), 0)),
	POLISHED_BLACKSTONE_STAIRS(ConfigBlocksItems.enableBlackstone, new BaseStairs(ModBlocks.BLACKSTONE.get(), 1).setUnlocalizedNameWithPrefix("polished_blackstone")),
	POLISHED_BLACKSTONE_BRICK_STAIRS(ConfigBlocksItems.enableBlackstone, new BaseStairs(ModBlocks.BLACKSTONE.get(), 2).setUnlocalizedNameWithPrefix("polished_blackstone_brick")),

	BLACKSTONE_WALL(ConfigBlocksItems.enableBlackstone, new BlockBlackstoneWall()),
	POLISHED_BLACKSTONE_PRESSURE_PLATE(ConfigBlocksItems.enableBlackstone, new BlockPolishedBlackstonePressurePlate()),
	POLISHED_BLACKSTONE_BUTTON(ConfigBlocksItems.enableBlackstone, new BlockPolishedBlackstoneButton()),

	SOUL_SOIL(ConfigBlocksItems.enableSoulSoil, new BlockSoulSoil()),
	SHROOMLIGHT(ConfigExperiments.enableCrimsonBlocks || ConfigExperiments.enableWarpedBlocks, new BlockShroomlight()),
	NETHER_ROOTS(ConfigExperiments.enableCrimsonBlocks || ConfigExperiments.enableWarpedBlocks, new BlockNetherRoots(), BaseSubtypesPotableItemBlock.class),
	NETHER_FUNGUS(ConfigExperiments.enableCrimsonBlocks || ConfigExperiments.enableWarpedBlocks, new BlockNetherFungus(), BaseSubtypesPotableItemBlock.class),
	NETHER_SPROUTS(ConfigExperiments.enableWarpedBlocks, new BlockNetherSprouts()),
	NETHER_WART(ConfigBlocksItems.enableNetherwartBlock || ConfigExperiments.enableCrimsonBlocks || ConfigExperiments.enableWarpedBlocks, new BlockNetherwart()),
	NYLIUM(ConfigExperiments.enableCrimsonBlocks || ConfigExperiments.enableWarpedBlocks, new BlockNylium()),
	WEEPING_VINES(ConfigExperiments.enableCrimsonBlocks, new BlockWeepingVines()),
	TWISTING_VINES(ConfigExperiments.enableWarpedBlocks, new BlockTwistingVines()),

	PINK_PETALS(ConfigBlocksItems.enableCherryBlocks, new BlockPinkPetals(), ItemBlock.class), //Should not be potable
	SAPLING(ConfigBlocksItems.enableCherryBlocks || ConfigBlocksItems.enablePaleOakBlocks || ConfigBlocksItems.enablePoplarBlocks || ConfigExperiments.enableMangroveBlocks, new BlockModernSapling()),
	BAMBOO_SAPLING(ConfigBlocksItems.enableBambooBlocks, new BlockBambooShoot(), null),
	LEAVES(ConfigBlocksItems.enableCherryBlocks || ConfigBlocksItems.enablePaleOakBlocks || ConfigExperiments.enableMangroveBlocks, new BlockModernLeaves()),
	POPLAR_LEAVES(ConfigBlocksItems.enablePoplarBlocks, new BlockPoplarLeaves()),
	WOOD_PLANKS(ConfigBlocksItems.woodVariants, new BlockModernWoodPlanks()),
	WOOD_SLAB(ConfigBlocksItems.woodVariants, new BlockModernWoodSlab(false)),
	DOUBLE_WOOD_SLAB(ConfigBlocksItems.woodVariants, new BlockModernWoodSlab(true)),

	//new wood logs
	CRIMSON_STEM(ConfigExperiments.enableCrimsonBlocks, new BlockNetherStem("crimson")),
	WARPED_STEM(ConfigExperiments.enableWarpedBlocks, new BlockNetherStem("warped")),
	MANGROVE_LOG(ConfigExperiments.enableMangroveBlocks, new BaseLog("mangrove")),
	CHERRY_LOG(ConfigBlocksItems.enableCherryBlocks, new BaseLog("cherry").setBlockSound(ModSounds.soundCherryWood)),
	BAMBOO_BLOCK(ConfigBlocksItems.enableBambooBlocks, new BlockBambooBlock("bamboo").setBlockSound(ModSounds.soundBambooWood)),
	PALE_OAK_LOG(ConfigBlocksItems.enablePaleOakBlocks, new BaseLog("pale_oak")),
	POPLAR_LOG(ConfigBlocksItems.enablePoplarBlocks, new BaseLog("poplar")),
	BAMBOO(ConfigBlocksItems.enableBambooBlocks, new BlockBamboo(), null),

	//new wood stairs
	CRIMSON_STAIRS(ConfigExperiments.enableCrimsonBlocks, new BaseStairs(WOOD_PLANKS.get(), 0).setBlockSound(ModSounds.soundNetherWood).setUnlocalizedNameWithPrefix("crimson")),
	WARPED_STAIRS(ConfigExperiments.enableWarpedBlocks, new BaseStairs(WOOD_PLANKS.get(), 1).setBlockSound(ModSounds.soundNetherWood).setUnlocalizedNameWithPrefix("warped")),
	MANGROVE_STAIRS(ConfigExperiments.enableMangroveBlocks, new BaseStairs(WOOD_PLANKS.get(), 2).setBlockSound(Block.soundTypeWood).setUnlocalizedNameWithPrefix("mangrove")),
	CHERRY_STAIRS(ConfigBlocksItems.enableCherryBlocks, new BaseStairs(WOOD_PLANKS.get(), 3).setBlockSound(ModSounds.soundCherryWood).setUnlocalizedNameWithPrefix("cherry")),
	BAMBOO_STAIRS(ConfigBlocksItems.enableBambooBlocks, new BaseStairs(WOOD_PLANKS.get(), 4).setBlockSound(ModSounds.soundBambooWood).setUnlocalizedNameWithPrefix("bamboo")),
	PALE_OAK_STAIRS(ConfigBlocksItems.enablePaleOakBlocks, new BaseStairs(WOOD_PLANKS.get(), 5).setBlockSound(Block.soundTypeWood).setUnlocalizedNameWithPrefix("pale_oak")),
	POPLAR_STAIRS(ConfigBlocksItems.enablePoplarBlocks, new BaseStairs(WOOD_PLANKS.get(), 6).setBlockSound(Block.soundTypeWood).setUnlocalizedNameWithPrefix("poplar")),

	//Not plank, but like plank
	BAMBOO_MOSAIC(ConfigBlocksItems.enableBambooBlocks, new BlockBambooMosaic()),
	BAMBOO_MOSAIC_SLAB(ConfigBlocksItems.enableBambooBlocks, new BaseSlab(false, Material.wood, "bamboo_mosaic").setNames("bamboo_mosaic_slab")
			.setBlockSound(ModSounds.soundBambooWood).setHardness(2).setResistance(3)),
	DOUBLE_BAMBOO_MOSAIC_SLAB(ConfigBlocksItems.enableBambooBlocks, new BaseSlab(true, Material.wood, "bamboo_mosaic").setNames("bamboo_mosaic_slab")
			.setBlockSound(ModSounds.soundBambooWood).setHardness(2).setResistance(3)),
	BAMBOO_MOSAIC_STAIRS(ConfigBlocksItems.enableBambooBlocks, new BaseStairs(BAMBOO_MOSAIC.get(), 0).setBlockSound(ModSounds.soundBambooWood).setUnlocalizedNameWithPrefix("bamboo_mosaic")),

	//legacy fences
	//This is left as-is because fences should really be meta states anyways, so new fences use a different class, so why touch this int-based constructor?
	//Gany, did you waste 4 ID slots just because 1.8 did?
	FENCE_SPRUCE(ConfigBlocksItems.enableVanillaFences, new BlockWoodFence(1)),
	FENCE_BIRCH(ConfigBlocksItems.enableVanillaFences, new BlockWoodFence(2)),
	FENCE_JUNGLE(ConfigBlocksItems.enableVanillaFences, new BlockWoodFence(3)),
	FENCE_ACACIA(ConfigBlocksItems.enableVanillaFences, new BlockWoodFence(4)),
	FENCE_DARK_OAK(ConfigBlocksItems.enableVanillaFences, new BlockWoodFence(5)),

	//new fence, this can just be one block, meta states are fine, the fences above were made by ganymedes01 and not me hence the lack of meta usage
	WOOD_FENCE(ConfigBlocksItems.woodVariants && ConfigBlocksItems.enableNewFences, new BlockModernWoodFence()),

	//MODDED FENCES
	BOP_WOOD_FENCE(ConfigBlocksItems.enableVanillaFences && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockModernWoodFenceCompat("bop", GameRegistry.findBlock("BiomesOPlenty", "planks"), "sacredoak", "cherry", "dark", "fir", "ethereal", "magic", "mangrove", "palm", "redwood", "willow", "bamboo", "pine", "hellbark", "jacaranda", "mahogany")),
	WITCHERY_WOOD_FENCE(ConfigBlocksItems.enableVanillaFences && ModsList.WITCHERY.isLoaded(), new BlockModernWoodFenceCompat("witchery", GameRegistry.findBlock("witchery", "witchwood"), "rowan", "alder", "hawthorn")),

	//legacy buttons
	BUTTON_SPRUCE(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodButton("spruce", Blocks.planks, 1)),
	BUTTON_BIRCH(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodButton("birch", Blocks.planks, 2)),
	BUTTON_JUNGLE(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodButton("jungle", Blocks.planks, 3)),
	BUTTON_ACACIA(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodButton("acacia", Blocks.planks, 4)),
	BUTTON_DARK_OAK(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodButton("dark_oak", Blocks.planks, 5)),

	//new buttons (different ID format)
	CRIMSON_BUTTON(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("crimson", WOOD_PLANKS.get(), 0)),
	WARPED_BUTTON(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("warped", WOOD_PLANKS.get(), 1)),
	MANGROVE_BUTTON(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("mangrove", WOOD_PLANKS.get(), 2)),
	CHERRY_BUTTON(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("cherry", WOOD_PLANKS.get(), 3)),
	BAMBOO_BUTTON(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("bamboo", WOOD_PLANKS.get(), 4)),
	PALE_OAK_BUTTON(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("pale_oak", WOOD_PLANKS.get(), 5)),
	POPLAR_BUTTON(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodButton("poplar", WOOD_PLANKS.get(), 6)),

	//BOP WOOD BUTTONS
	BOP_SACREDOAK_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_sacredoak", GameRegistry.findBlock("BiomesOPlenty", "planks"), 0)),
	BOP_CHERRY_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_cherry", GameRegistry.findBlock("BiomesOPlenty", "planks"), 1)),
	BOP_DARK_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_dark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 2)),
	BOP_FIR_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_fir", GameRegistry.findBlock("BiomesOPlenty", "planks"), 3)),
	BOP_ETHEREAL_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_ethereal", GameRegistry.findBlock("BiomesOPlenty", "planks"), 4)),
	BOP_MAGIC_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_magic", GameRegistry.findBlock("BiomesOPlenty", "planks"), 5)),
	BOP_MANGROVE_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_mangrove", GameRegistry.findBlock("BiomesOPlenty", "planks"), 6)),
	BOP_PALM_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_palm", GameRegistry.findBlock("BiomesOPlenty", "planks"), 7)),
	BOP_REDWOOD_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_redwood", GameRegistry.findBlock("BiomesOPlenty", "planks"), 8)),
	BOP_WILLOW_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_willow", GameRegistry.findBlock("BiomesOPlenty", "planks"), 9)),
	BOP_BAMBOO_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_bamboo", GameRegistry.findBlock("BiomesOPlenty", "planks"), 10)),
	BOP_PINE_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_pine", GameRegistry.findBlock("BiomesOPlenty", "planks"), 11)),
	BOP_HELLBARK_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_hellbark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 12)),
	BOP_JACARANDA_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_jacaranda", GameRegistry.findBlock("BiomesOPlenty", "planks"), 13)),
	BOP_MAHOGANY_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodButton("bop_mahogany", GameRegistry.findBlock("BiomesOPlenty", "planks"), 14)),

	//WITCHERY WOOD BUTTONS
	WITCHERY_ROWAN_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.WITCHERY.isLoaded(), new BlockWoodButton("witchery_rowan", GameRegistry.findBlock("witchery", "witchwood"), 0)),
	WITCHERY_ALDER_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.WITCHERY.isLoaded(), new BlockWoodButton("witchery_alder", GameRegistry.findBlock("witchery", "witchwood"), 1)),
	WITCHERY_HAWTHORN_BUTTON(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.WITCHERY.isLoaded(), new BlockWoodButton("witchery_hawthorn", GameRegistry.findBlock("witchery", "witchwood"), 2)),

	//legacy pressure plates
	PRESSURE_PLATE_SPRUCE(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodPressurePlate("spruce", Blocks.planks, 1)),
	PRESSURE_PLATE_BIRCH(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodPressurePlate("birch", Blocks.planks, 2)),
	PRESSURE_PLATE_JUNGLE(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodPressurePlate("jungle", Blocks.planks, 3)),
	PRESSURE_PLATE_ACACIA(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodPressurePlate("acacia", Blocks.planks, 4)),
	PRESSURE_PLATE_DARK_OAK(ConfigBlocksItems.enableVanillaWoodRedstone, new BlockWoodPressurePlate("dark_oak", Blocks.planks, 5)),

	//new pressure plates (different ID format)
	CRIMSON_PRESSURE_PLATE(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("crimson", WOOD_PLANKS.get(), 0)),
	WARPED_PRESSURE_PLATE(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("warped", WOOD_PLANKS.get(), 1)),
	MANGROVE_PRESSURE_PLATE(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("mangrove", WOOD_PLANKS.get(), 2)),
	CHERRY_PRESSURE_PLATE(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("cherry", WOOD_PLANKS.get(), 3)),
	BAMBOO_PRESSURE_PLATE(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("bamboo", WOOD_PLANKS.get(), 4)),
	PALE_OAK_PRESSURE_PLATE(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("pale_oak", WOOD_PLANKS.get(), 5)),
	POPLAR_PRESSURE_PLATE(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewWoodRedstone, new BlockWoodPressurePlate("poplar", WOOD_PLANKS.get(), 6)),

	//BOP WOOD PRESSURE PLATE
	BOP_SACREDOAK_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_sacredoak", GameRegistry.findBlock("BiomesOPlenty", "planks"), 0)),
	BOP_CHERRY_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_cherry", GameRegistry.findBlock("BiomesOPlenty", "planks"), 1)),
	BOP_DARK_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_dark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 2)),
	BOP_FIR_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_fir", GameRegistry.findBlock("BiomesOPlenty", "planks"), 3)),
	BOP_ETHEREAL_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_ethereal", GameRegistry.findBlock("BiomesOPlenty", "planks"), 4)),
	BOP_MAGIC_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_magic", GameRegistry.findBlock("BiomesOPlenty", "planks"), 5)),
	BOP_MANGROVE_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_mangrove", GameRegistry.findBlock("BiomesOPlenty", "planks"), 6)),
	BOP_PALM_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_palm", GameRegistry.findBlock("BiomesOPlenty", "planks"), 7)),
	BOP_REDWOOD_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_redwood", GameRegistry.findBlock("BiomesOPlenty", "planks"), 8)),
	BOP_WILLOW_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_willow", GameRegistry.findBlock("BiomesOPlenty", "planks"), 9)),
	BOP_BAMBOO_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_bamboo", GameRegistry.findBlock("BiomesOPlenty", "planks"), 10)),
	BOP_PINE_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_pine", GameRegistry.findBlock("BiomesOPlenty", "planks"), 11)),
	BOP_HELLBARK_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_hellbark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 12)),
	BOP_JACARANDA_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_jacaranda", GameRegistry.findBlock("BiomesOPlenty", "planks"), 13)),
	BOP_MAHOGANY_PRESSURE_PLATE(ConfigBlocksItems.enableNewWoodRedstone && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodPressurePlate("bop_mahogany", GameRegistry.findBlock("BiomesOPlenty", "planks"), 14)),

	//WITCHERY PRESSURE PLATE
	WITCHERY_ROWAN_PRESSURE_PLATE(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.WITCHERY.isLoaded(), new BlockWoodPressurePlate("witchery_rowan", GameRegistry.findBlock("witchery", "witchwood"), 0)),
	WITCHERY_ALDER_PRESSURE_PLATE(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.WITCHERY.isLoaded(), new BlockWoodPressurePlate("witchery_alder", GameRegistry.findBlock("witchery", "witchwood"), 1)),
	WITCHERY_HAWTHORN_PRESSURE_PLATE(ConfigBlocksItems.enableVanillaWoodRedstone && ModsList.WITCHERY.isLoaded(), new BlockWoodPressurePlate("witchery_hawthorn", GameRegistry.findBlock("witchery", "witchwood"), 2)),

	//legacy fence gates
	FENCE_GATE_SPRUCE(ConfigBlocksItems.enableVanillaGates, new BlockWoodFenceGate("spruce", Blocks.planks, 1, true)),
	FENCE_GATE_BIRCH(ConfigBlocksItems.enableVanillaGates, new BlockWoodFenceGate("birch", Blocks.planks, 2, true)),
	FENCE_GATE_JUNGLE(ConfigBlocksItems.enableVanillaGates, new BlockWoodFenceGate("jungle", Blocks.planks, 3, true)),
	FENCE_GATE_ACACIA(ConfigBlocksItems.enableVanillaGates, new BlockWoodFenceGate("acacia", Blocks.planks, 4, true)),
	FENCE_GATE_DARK_OAK(ConfigBlocksItems.enableVanillaGates, new BlockWoodFenceGate("dark_oak", Blocks.planks, 5, true)),

	//new fence gates (different ID format)
	CRIMSON_FENCE_GATE(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewGates, new BlockWoodFenceGate("crimson", WOOD_PLANKS.get(), 0, false)),
	WARPED_FENCE_GATE(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewGates, new BlockWoodFenceGate("warped", WOOD_PLANKS.get(), 1, false)),
	MANGROVE_FENCE_GATE(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewGates, new BlockWoodFenceGate("mangrove", WOOD_PLANKS.get(), 2, true)),
	CHERRY_FENCE_GATE(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewGates, new BlockWoodFenceGate("cherry", WOOD_PLANKS.get(), 3, true)),
	BAMBOO_FENCE_GATE(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewGates, new BlockBambooFenceGate(WOOD_PLANKS.get(), 4)),
	PALE_OAK_FENCE_GATE(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewGates, new BlockWoodFenceGate("pale_oak", WOOD_PLANKS.get(), 5, true)),
	POPLAR_FENCE_GATE(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewGates, new BlockWoodFenceGate("poplar", WOOD_PLANKS.get(), 6, true)),

	//BOP FENCE GATE
	BOP_SACREDOAK_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_sacredoak", GameRegistry.findBlock("BiomesOPlenty", "planks"), 0, true)),
	BOP_CHERRY_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_cherry", GameRegistry.findBlock("BiomesOPlenty", "planks"), 1, true)),
	BOP_DARK_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_dark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 2, true)),
	BOP_FIR_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_fir", GameRegistry.findBlock("BiomesOPlenty", "planks"), 3, true)),
	BOP_ETHEREAL_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_ethereal", GameRegistry.findBlock("BiomesOPlenty", "planks"), 4, true)),
	BOP_MAGIC_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_magic", GameRegistry.findBlock("BiomesOPlenty", "planks"), 5, true)),
	BOP_MANGROVE_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_mangrove", GameRegistry.findBlock("BiomesOPlenty", "planks"), 6, true)),
	BOP_PALM_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_palm", GameRegistry.findBlock("BiomesOPlenty", "planks"), 7, true)),
	BOP_REDWOOD_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_redwood", GameRegistry.findBlock("BiomesOPlenty", "planks"), 8, true)),
	BOP_WILLOW_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_willow", GameRegistry.findBlock("BiomesOPlenty", "planks"), 9, true)),
	BOP_BAMBOO_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_bamboo", GameRegistry.findBlock("BiomesOPlenty", "planks"), 10, true)),
	BOP_PINE_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_pine", GameRegistry.findBlock("BiomesOPlenty", "planks"), 11, true)),
	BOP_HELLBARK_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_hellbark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 12, true)),
	BOP_JACARANDA_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_jacaranda", GameRegistry.findBlock("BiomesOPlenty", "planks"), 13, true)),
	BOP_MAHOGANY_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodFenceGate("bop_mahogany", GameRegistry.findBlock("BiomesOPlenty", "planks"), 14, true)),

	//WITCHERY FENCE GATE
	WITCHERY_ROWAN_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.WITCHERY.isLoaded(), new BlockWoodFenceGate("witchery_rowan", GameRegistry.findBlock("witchery", "witchwood"), 0, true)),
	WITCHERY_ALDER_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.WITCHERY.isLoaded(), new BlockWoodFenceGate("witchery_alder", GameRegistry.findBlock("witchery", "witchwood"), 1, true)),
	WITCHERY_HAWTHORN_FENCE_GATE(ConfigBlocksItems.enableVanillaGates && ModsList.WITCHERY.isLoaded(), new BlockWoodFenceGate("witchery_hawthorn", GameRegistry.findBlock("witchery", "witchwood"), 2, true)),

	//legacy doors
	DOOR_SPRUCE(ConfigBlocksItems.enableVanillaDoors, new BaseDoor("spruce")),
	DOOR_BIRCH(ConfigBlocksItems.enableVanillaDoors, new BaseDoor("birch")),
	DOOR_JUNGLE(ConfigBlocksItems.enableVanillaDoors, new BaseDoor("jungle")),
	DOOR_ACACIA(ConfigBlocksItems.enableVanillaDoors, new BaseDoor("acacia")),
	DOOR_DARK_OAK(ConfigBlocksItems.enableVanillaDoors, new BaseDoor("dark_oak")),

	//new doors (different ID format)
	CRIMSON_DOOR(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("crimson").setBlockSound(ModSounds.soundNetherWood)),
	WARPED_DOOR(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("warped").setBlockSound(ModSounds.soundNetherWood)),
	MANGROVE_DOOR(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("mangrove")),
	CHERRY_DOOR(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("cherry").setBlockSound(ModSounds.soundCherryWood)),
	BAMBOO_DOOR(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("bamboo").setBlockSound(ModSounds.soundBambooWood)),
	PALE_OAK_DOOR(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("pale_oak")),
	POPLAR_DOOR(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewDoors, new BaseDoor("poplar")),

	//BOP DOORS
	BOP_SACREDOAK_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_sacredoak")),
	BOP_CHERRY_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_cherry")),
	BOP_DARK_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_dark")),
	BOP_FIR_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_fir")),
	BOP_ETHEREAL_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_ethereal")),
	BOP_MAGIC_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_magic")),
	BOP_MANGROVE_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_mangrove")),
	BOP_PALM_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_palm")),
	BOP_REDWOOD_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_redwood")),
	BOP_WILLOW_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_willow")),
	BOP_BAMBOO_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_bamboo")),
	BOP_PINE_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_pine")),
	BOP_HELLBARK_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_hellbark")),
	BOP_JACARANDA_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_jacaranda")),
	BOP_MAHOGANY_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseDoor("bop_mahogany")),

	//WITCHERY DOORS
	WITCHERY_ROWAN_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.WITCHERY.isLoaded(), new BaseDoor("witchery_rowan")),
	WITCHERY_ALDER_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.WITCHERY.isLoaded(), new BaseDoor("witchery_alder")),
	WITCHERY_HAWTHORN_DOOR(ConfigBlocksItems.enableVanillaDoors && ModsList.WITCHERY.isLoaded(), new BaseDoor("witchery_hawthorn")),

	//legacy trapdoors
	TRAPDOOR_SPRUCE(ConfigBlocksItems.enableVanillaTrapdoors, new BaseTrapdoor("spruce")),
	TRAPDOOR_BIRCH(ConfigBlocksItems.enableVanillaTrapdoors, new BaseTrapdoor("birch")),
	TRAPDOOR_JUNGLE(ConfigBlocksItems.enableVanillaTrapdoors, new BaseTrapdoor("jungle")),
	TRAPDOOR_ACACIA(ConfigBlocksItems.enableVanillaTrapdoors, new BaseTrapdoor("acacia")),
	TRAPDOOR_DARK_OAK(ConfigBlocksItems.enableVanillaTrapdoors, new BaseTrapdoor("dark_oak")),

	//new trapdoors (different ID format)
	CRIMSON_TRAPDOOR(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("crimson").setBlockSound(ModSounds.soundNetherWood)),
	WARPED_TRAPDOOR(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("warped").setBlockSound(ModSounds.soundNetherWood)),
	MANGROVE_TRAPDOOR(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("mangrove")),
	CHERRY_TRAPDOOR(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("cherry").setBlockSound(ModSounds.soundCherryWood)),
	BAMBOO_TRAPDOOR(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("bamboo").setBlockSound(ModSounds.soundBambooWood)),
	PALE_OAK_TRAPDOOR(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("pale_oak")),
	POPLAR_TRAPDOOR(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewTrapdoors, new BaseTrapdoor("poplar")),

	//BOP TRAPDOORS
	BOP_SACREDOAK_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_sacredoak")),
	BOP_CHERRY_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_cherry")),
	BOP_DARK_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_dark")),
	BOP_FIR_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_fir")),
	BOP_ETHEREAL_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_ethereal")),
	BOP_MAGIC_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_magic")),
	BOP_MANGROVE_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_mangrove")),
	BOP_PALM_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_palm")),
	BOP_REDWOOD_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_redwood")),
	BOP_WILLOW_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_willow")),
	BOP_BAMBOO_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_bamboo")),
	BOP_PINE_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_pine")),
	BOP_HELLBARK_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_hellbark")),
	BOP_JACARANDA_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_jacaranda")),
	BOP_MAHOGANY_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.BIOMES_O_PLENTY.isLoaded(), new BaseTrapdoor("bop_mahogany")),

	//WITCHERY TRAPDOORS
	WITCHERY_ROWAN_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.WITCHERY.isLoaded(), new BaseTrapdoor("witchery_rowan")),
	WITCHERY_ALDER_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.WITCHERY.isLoaded(), new BaseTrapdoor("witchery_alder")),
	WITCHERY_HAWTHORN_TRAPDOOR(ConfigBlocksItems.enableVanillaTrapdoors && ModsList.WITCHERY.isLoaded(), new BaseTrapdoor("witchery_hawthorn")),

	//legacy signs
	SIGN_SPRUCE(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "spruce", Blocks.planks, 1), null),
	WALL_SIGN_SPRUCE(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "spruce", Blocks.planks, 1), null),
	SIGN_BIRCH(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "birch", Blocks.planks, 2), null),
	WALL_SIGN_BIRCH(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "birch", Blocks.planks, 2), null),
	SIGN_JUNGLE(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "jungle", Blocks.planks, 3), null),
	WALL_SIGN_JUNGLE(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "jungle", Blocks.planks, 3), null),
	SIGN_ACACIA(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "acacia", Blocks.planks, 4), null),
	WALL_SIGN_ACACIA(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "acacia", Blocks.planks, 4), null),
	SIGN_DARK_OAK(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "dark_oak", Blocks.planks, 5), null),
	WALL_SIGN_DARK_OAK(ConfigBlocksItems.enableVanillaSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "dark_oak", Blocks.planks, 5), null),

	//new wood signs (instead of a separate ItemBlock we use the standing sign as the ItemBlock
	CRIMSON_SIGN(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "crimson", WOOD_PLANKS.get(), 0), ItemBlockSign.class),
	CRIMSON_WALL_SIGN(ConfigExperiments.enableCrimsonBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "crimson", WOOD_PLANKS.get(), 0), null),
	WARPED_SIGN(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "warped", WOOD_PLANKS.get(), 1), ItemBlockSign.class),
	WARPED_WALL_SIGN(ConfigExperiments.enableWarpedBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "warped", WOOD_PLANKS.get(), 1), null),
	MANGROVE_SIGN(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "mangrove", WOOD_PLANKS.get(), 2), ItemBlockSign.class),
	MANGROVE_WALL_SIGN(ConfigExperiments.enableMangroveBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "mangrove", WOOD_PLANKS.get(), 2), null),
	CHERRY_SIGN(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "cherry", WOOD_PLANKS.get(), 3), ItemBlockSign.class),
	CHERRY_WALL_SIGN(ConfigBlocksItems.enableCherryBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "cherry", WOOD_PLANKS.get(), 3), null),
	BAMBOO_SIGN(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "bamboo", WOOD_PLANKS.get(), 4), ItemBlockSign.class),
	BAMBOO_WALL_SIGN(ConfigBlocksItems.enableBambooBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "bamboo", WOOD_PLANKS.get(), 4), null),
	PALE_OAK_SIGN(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "pale_oak", WOOD_PLANKS.get(), 5), ItemBlockSign.class),
	PALE_OAK_WALL_SIGN(ConfigBlocksItems.enablePaleOakBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "pale_oak", WOOD_PLANKS.get(), 5), null),
	POPLAR_SIGN(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, true, "poplar", WOOD_PLANKS.get(), 6), ItemBlockSign.class),
	POPLAR_WALL_SIGN(ConfigBlocksItems.enablePoplarBlocks && ConfigBlocksItems.enableNewSigns, new BlockWoodSign(TileEntityWoodSign.class, false, "poplar", WOOD_PLANKS.get(), 6), null),

	//BOP WOOD SIGNS
	BOP_SACREDOAK_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_sacredoak", GameRegistry.findBlock("BiomesOPlenty", "planks"), 0), ItemBlockSign.class),
	BOP_SACREDOAK_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_sacredoak", GameRegistry.findBlock("BiomesOPlenty", "planks"), 0), null),
	BOP_CHERRY_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_cherry", GameRegistry.findBlock("BiomesOPlenty", "planks"), 1), ItemBlockSign.class),
	BOP_CHERRY_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_cherry", GameRegistry.findBlock("BiomesOPlenty", "planks"), 1), null),
	BOP_DARK_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_dark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 2), ItemBlockSign.class),
	BOP_DARK_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_dark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 2), null),
	BOP_FIR_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_fir", GameRegistry.findBlock("BiomesOPlenty", "planks"), 3), ItemBlockSign.class),
	BOP_FIR_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_fir", GameRegistry.findBlock("BiomesOPlenty", "planks"), 3), null),
	BOP_ETHEREAL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_ethereal", GameRegistry.findBlock("BiomesOPlenty", "planks"), 4), ItemBlockSign.class),
	BOP_ETHEREAL_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_ethereal", GameRegistry.findBlock("BiomesOPlenty", "planks"), 4), null),
	BOP_MAGIC_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_magic", GameRegistry.findBlock("BiomesOPlenty", "planks"), 5), ItemBlockSign.class),
	BOP_MAGIC_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_magic", GameRegistry.findBlock("BiomesOPlenty", "planks"), 5), null),
	BOP_MANGROVE_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_mangrove", GameRegistry.findBlock("BiomesOPlenty", "planks"), 6), ItemBlockSign.class),
	BOP_MANGROVE_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_mangrove", GameRegistry.findBlock("BiomesOPlenty", "planks"), 6), null),
	BOP_PALM_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_palm", GameRegistry.findBlock("BiomesOPlenty", "planks"), 7), ItemBlockSign.class),
	BOP_PALM_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_palm", GameRegistry.findBlock("BiomesOPlenty", "planks"), 7), null),
	BOP_REDWOOD_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_redwood", GameRegistry.findBlock("BiomesOPlenty", "planks"), 8), ItemBlockSign.class),
	BOP_REDWOOD_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_redwood", GameRegistry.findBlock("BiomesOPlenty", "planks"), 8), null),
	BOP_WILLOW_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_willow", GameRegistry.findBlock("BiomesOPlenty", "planks"), 9), ItemBlockSign.class),
	BOP_WILLOW_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_willow", GameRegistry.findBlock("BiomesOPlenty", "planks"), 9), null),
	BOP_BAMBOO_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_bamboo", GameRegistry.findBlock("BiomesOPlenty", "planks"), 10), ItemBlockSign.class),
	BOP_BAMBOO_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_bamboo", GameRegistry.findBlock("BiomesOPlenty", "planks"), 10), null),
	BOP_PINE_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_pine", GameRegistry.findBlock("BiomesOPlenty", "planks"), 11), ItemBlockSign.class),
	BOP_PINE_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_pine", GameRegistry.findBlock("BiomesOPlenty", "planks"), 11), null),
	BOP_HELLBARK_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_hellbark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 12), ItemBlockSign.class),
	BOP_HELLBARK_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_hellbark", GameRegistry.findBlock("BiomesOPlenty", "planks"), 12), null),
	BOP_JACARANDA_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_jacaranda", GameRegistry.findBlock("BiomesOPlenty", "planks"), 13), ItemBlockSign.class),
	BOP_JACARANDA_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_jacaranda", GameRegistry.findBlock("BiomesOPlenty", "planks"), 13), null),
	BOP_MAHOGANY_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "bop_mahogany", GameRegistry.findBlock("BiomesOPlenty", "planks"), 14), ItemBlockSign.class),
	BOP_MAHOGANY_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.BIOMES_O_PLENTY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "bop_mahogany", GameRegistry.findBlock("BiomesOPlenty", "planks"), 14), null),

	WITCHERY_ROWAN_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.WITCHERY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "witchery_rowan", GameRegistry.findBlock("witchery", "witchwood"), 0), ItemBlockSign.class),
	WITCHERY_ROWAN_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.WITCHERY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "witchery_rowan", GameRegistry.findBlock("witchery", "witchwood"), 0), null),
	WITCHERY_ALDER_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.WITCHERY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "witchery_alder", GameRegistry.findBlock("witchery", "witchwood"), 1), ItemBlockSign.class),
	WITCHERY_ALDER_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.WITCHERY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "witchery_alder", GameRegistry.findBlock("witchery", "witchwood"), 1), null),
	WITCHERY_HAWTHORN_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.WITCHERY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, true, "witchery_hawthorn", GameRegistry.findBlock("witchery", "witchwood"), 2), ItemBlockSign.class),
	WITCHERY_HAWTHORN_WALL_SIGN(ConfigBlocksItems.enableNewSigns && ModsList.WITCHERY.isLoaded(), new BlockWoodSign(TileEntityWoodSign.class, false, "witchery_hawthorn", GameRegistry.findBlock("witchery", "witchwood"), 2), null),

	WHITE_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(0), ItemBlockDyedBed.class),
	ORANGE_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(1), ItemBlockDyedBed.class),
	MAGENTA_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(2), ItemBlockDyedBed.class),
	LIGHT_BLUE_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(3), ItemBlockDyedBed.class),
	YELLOW_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(4), ItemBlockDyedBed.class),
	LIME_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(5), ItemBlockDyedBed.class),
	PINK_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(6), ItemBlockDyedBed.class),
	GRAY_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(7), ItemBlockDyedBed.class),
	LIGHT_GRAY_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(8), ItemBlockDyedBed.class),
	CYAN_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(9), ItemBlockDyedBed.class),
	PURPLE_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(10), ItemBlockDyedBed.class),
	BLUE_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(11), ItemBlockDyedBed.class),
	BROWN_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(12), ItemBlockDyedBed.class),
	GREEN_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(13), ItemBlockDyedBed.class),
	BLACK_BED(ConfigBlocksItems.enableDyedBeds, new BlockDyedBed(15), ItemBlockDyedBed.class),

	//Legacy "classic" blocks

	CRYING_OBSIDIAN(ConfigBlocksItems.enableCryingObsidian, new BlockCryingObsidian()
			.setToolClass("pickaxe", 3).setHardness(50.0F).setResistance(2000.0F)),
	ROSE(ConfigTweaks.enableRoses, new BlockOldRose()),
	OLD_GRAVEL(ConfigTweaks.enableOldGravel, new BlockOldGravel()),

	//Unfinished stuff

	SCULK(ConfigExperiments.enableSculk, new BlockSculk()),
	SCULK_CATALYST(ConfigExperiments.enableSculk, new BlockSculkCatalyst()),
	SCULK_VEIN(ConfigExperiments.enableSculk, new BlockSculkVein(), ItemBlockGlowLichen.class),
	SCULK_SENSOR(ConfigExperiments.enableSculk, new BlockSculkSensor()),
	CALIBRATED_SCULK_SENSOR(ConfigExperiments.enableSculk, new BlockCalibratedSculkSensor()),
	SCULK_SHRIEKER(ConfigExperiments.enableSculk, new BlockSculkShrieker()),

	//Creative-only stuff

	NETHERITE_STAIRS(ConfigBlocksItems.enableNetherite, new BlockNetheriteStairs()),
	END_GATEWAY(ConfigExperiments.endDimensionProvider, new BlockEndGateway()),
	LIGHT(ConfigBlocksItems.enableLightBlock, new BlockLight()),
	BARRIER(ConfigBlocksItems.enableBarrier, new BlockBarrier()),

	//Mod support
	MODDED_RAW_ORE_BLOCK(Utils.enableModdedRawOres(), new BlockGeneralModdedRawOre(
			"raw_aluminum_block", "raw_tin_block", "raw_silver_block", "raw_lead_block", "raw_nickel_block", "raw_platinum_block", "raw_mythril_block", "raw_uranium_block",
			"raw_thorium_block", "raw_tungsten_block", "raw_titanium_block", "raw_zinc_block", "raw_magnesium_block", "raw_boron_block")),
	RAW_ADAMANTIUM_BLOCK(Utils.enableModdedRawOres(ModsList.SIMPLEORES), new BlockRawAdamantium()),

	MODDED_DEEPSLATE_ORE(Utils.enableModdedDeepslateOres(), new BlockGeneralModdedDeepslateOre("deepslate_aluminum_ore", "deepslate_tin_ore", "deepslate_silver_ore", "deepslate_lead_ore",
			"deepslate_nickel_ore", "deepslate_platinum_ore", "deepslate_mythril_ore", "deepslate_uranium_ore", "deepslate_thorium_ore", "deepslate_tungsten_ore", "deepslate_titanium_ore",
			"deepslate_zinc_ore", "deepslate_magnesium_ore", "deepslate_boron_ore")),

	DEEPSLATE_CERTUS_QUARTZ_ORE(Utils.enableModdedDeepslateOres(ModsList.APPLIED_ENERGISTICS_2), new BlockDeepslateCertusQuartzOre()),
	DEEPSLATE_DRACONIUM_ORE(Utils.enableModdedDeepslateOres(ModsList.DRACONIC_EVOLUTION), new BlockDeepslateDraconiumOre()),
	DEEPSLATE_ADAMANTIUM_ORE(Utils.enableModdedDeepslateOres(ModsList.SIMPLEORES), new BlockDeepslateAdamantiumOre()),

	DEEPSLATE_AM2_ORE(Utils.enableModdedDeepslateOres(ModsList.ARS_MAGICA_2), new BlockDeepslateArsMagicaOre()),
	DEEPSLATE_THAUMCRAFT_ORE(Utils.enableModdedDeepslateOres(ModsList.THAUMCRAFT), new BlockDeepslateThaumcraftOre()),
	DEEPSLATE_BOP_ORE(Utils.enableModdedDeepslateOres(ModsList.BIOMES_O_PLENTY), new BlockDeepslateBiomesOPlentyOre()),
	DEEPSLATE_PROJRED_ORE(Utils.enableModdedDeepslateOres(ModsList.PROJECT_RED_EXPLORATION), new BlockDeepslateProjectRedOre()),
	DEEPSLATE_BLUEPOWER_ORE(Utils.enableModdedDeepslateOres(ModsList.BLUEPOWER), new BlockDeepslateBluePowerOre()),
	DEEPSLATE_DBC_ORE(Utils.enableModdedDeepslateOres(ModsList.DRAGON_BLOCK_C), new BlockDeepslateDragonBlockOre()),
	DEEPSLATE_DQ_ORE(Utils.enableModdedDeepslateOres(ModsList.DRAGON_QUEST), new BlockDeepslateDragonQuestOre()),
	GLOW_LICHEN(ConfigBlocksItems.enableGlowLichen, new BlockGlowLichen(), ItemBlockGlowLichen.class),
	CAVE_VINE_PLANT(ConfigBlocksItems.enableGlowBerries, new BlockCaveVinesPlant()),
	CAVE_VINE(ConfigBlocksItems.enableGlowBerries, new BlockCaveVines()),
	HANGING_PROPAGULE(ConfigExperiments.enableMangroveBlocks, new BlockHangingPropagule(), null),
	BUSH(ConfigBlocksItems.enableBush, new BlockModernBush(), ItemBlockTinted.class),
	FIREFLY_BUSH(ConfigBlocksItems.enableFireflyBush, new BlockFireflyBush()),
	CACTUS_FLOWER(ConfigBlocksItems.enableCactusFlower, new BlockCactusFlower()),
	SHORT_DRY_GRASS(ConfigBlocksItems.enableDryGrass, new BlockDryGrass(false)),
	TALL_DRY_GRASS(ConfigBlocksItems.enableDryGrass, new BlockDryGrass(true)),
	LEAF_LITTER(ConfigBlocksItems.enableLeafLitter, new BlockLeafLitter()),
	WILDFLOWERS(ConfigBlocksItems.enableWildflowers, new BlockPinkPetals("wildflowers"), ItemBlock.class), //Should not be potable
	GOLDEN_DANDELION(ConfigBlocksItems.enableGoldenDandelion, new BaseFlower().setNames("golden_dandelion")),
	CLOSED_EYEBLOSSOM(ConfigBlocksItems.enableEyeblossoms, new BlockEyeblossom(false)),
	OPEN_EYEBLOSSOM(ConfigBlocksItems.enableEyeblossoms, new BlockEyeblossom(true), ItemBlockEyeblossom.class),
	TORCHFLOWER(ConfigBlocksItems.enableTorchflower, new BaseFlower().setNames("torchflower")),
	TORCHFLOWER_CROP(ConfigBlocksItems.enableTorchflower, new BlockTorchflowerCrop(), null),
	PITCHER_PLANT(ConfigBlocksItems.enablePitcherPlant, new BlockPitcherPlant()),
	PITCHER_CROP(ConfigBlocksItems.enablePitcherPlant, new BlockPitcherCrop(), null),
	RED_SHRUB(ConfigBlocksItems.enableRedShrub, new BlockSmallPlant("red_shrub", ModSounds.soundRedShrub, true, 16, 13)),
	SHELF_MUSHROOM(ConfigBlocksItems.enableShelfMushroom, new BlockShelfMushroom()),
	SMALL_DRIPLEAF(ConfigBlocksItems.enableDripleaf, new BlockSmallDripleaf()),
	BIG_DRIPLEAF(ConfigBlocksItems.enableDripleaf, new BlockBigDripleaf()),
	BIG_DRIPLEAF_STEM(ConfigBlocksItems.enableDripleaf, new BlockBigDripleafStem(), null),
	SPORE_BLOSSOM(ConfigBlocksItems.enableSporeBlossom, new BlockSporeBlossom()),
	HANGING_ROOTS(ConfigBlocksItems.enableHangingRoots, new BlockHangingPlant("hanging_roots", ModSounds.soundHangingRoots, true, 12, 10).setNeedsShearsOnly().setOffset(PlantOffset.HORIZONTAL)),
	PALE_HANGING_MOSS(ConfigBlocksItems.enablePaleMoss, new BlockPaleHangingMoss()),
	PALE_MOSS_CARPET(ConfigBlocksItems.enablePaleMoss, new BlockPaleMossCarpet()),
	RESIN_CLUMP(ConfigBlocksItems.enableResin, new BlockResinClump(), ItemBlockGlowLichen.class),

	SULFUR_SPIKE(ConfigBlocksItems.enableSulfur, new BlockSulfurSpike()),
	POTENT_SULFUR(ConfigBlocksItems.enableSulfur, new BlockPotentSulfur()),
	ICICLE(ConfigBlocksItems.enableIceCaveBlocks, new BlockIcicle()),
	BRITTLE_ICE(ConfigBlocksItems.enableIceCaveBlocks, new BlockBrittleIce()),
	ICE_CRYSTAL(ConfigBlocksItems.enableIceCaveBlocks, new BlockIceCrystal()),

	CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(-1), ItemBlockCandle.class),
	WHITE_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(0), ItemBlockCandle.class),
	ORANGE_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(1), ItemBlockCandle.class),
	MAGENTA_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(2), ItemBlockCandle.class),
	LIGHT_BLUE_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(3), ItemBlockCandle.class),
	YELLOW_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(4), ItemBlockCandle.class),
	LIME_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(5), ItemBlockCandle.class),
	PINK_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(6), ItemBlockCandle.class),
	GRAY_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(7), ItemBlockCandle.class),
	LIGHT_GRAY_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(8), ItemBlockCandle.class),
	CYAN_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(9), ItemBlockCandle.class),
	PURPLE_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(10), ItemBlockCandle.class),
	BLUE_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(11), ItemBlockCandle.class),
	BROWN_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(12), ItemBlockCandle.class),
	GREEN_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(13), ItemBlockCandle.class),
	RED_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(14), ItemBlockCandle.class),
	BLACK_CANDLE(ConfigBlocksItems.enableCandles, new BlockCandle(15), ItemBlockCandle.class),
	CANDLE_CAKE(ConfigBlocksItems.enableCandles, new BlockCandleCake(-1), null),
	DYED_CANDLE_CAKE(ConfigBlocksItems.enableCandles, new BlockCandleCake(0), null),
	DYED_CANDLE_CAKE_2(ConfigBlocksItems.enableCandles, new BlockCandleCake(8), null),

	OAK_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.OAK.isEnabled(), new BlockHangingSign(WoodVariant.OAK, null), ItemBlockHangingSign.class),
	OAK_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.OAK.isEnabled(), new BlockHangingSign(WoodVariant.OAK, OAK_HANGING_SIGN.get()), null),
	SPRUCE_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.SPRUCE.isEnabled(), new BlockHangingSign(WoodVariant.SPRUCE, null), ItemBlockHangingSign.class),
	SPRUCE_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.SPRUCE.isEnabled(), new BlockHangingSign(WoodVariant.SPRUCE, SPRUCE_HANGING_SIGN.get()), null),
	BIRCH_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.BIRCH.isEnabled(), new BlockHangingSign(WoodVariant.BIRCH, null), ItemBlockHangingSign.class),
	BIRCH_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.BIRCH.isEnabled(), new BlockHangingSign(WoodVariant.BIRCH, BIRCH_HANGING_SIGN.get()), null),
	JUNGLE_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.JUNGLE.isEnabled(), new BlockHangingSign(WoodVariant.JUNGLE, null), ItemBlockHangingSign.class),
	JUNGLE_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.JUNGLE.isEnabled(), new BlockHangingSign(WoodVariant.JUNGLE, JUNGLE_HANGING_SIGN.get()), null),
	ACACIA_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.ACACIA.isEnabled(), new BlockHangingSign(WoodVariant.ACACIA, null), ItemBlockHangingSign.class),
	ACACIA_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.ACACIA.isEnabled(), new BlockHangingSign(WoodVariant.ACACIA, ACACIA_HANGING_SIGN.get()), null),
	DARK_OAK_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.DARK_OAK.isEnabled(), new BlockHangingSign(WoodVariant.DARK_OAK, null), ItemBlockHangingSign.class),
	DARK_OAK_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.DARK_OAK.isEnabled(), new BlockHangingSign(WoodVariant.DARK_OAK, DARK_OAK_HANGING_SIGN.get()), null),
	CRIMSON_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.CRIMSON.isEnabled(), new BlockHangingSign(WoodVariant.CRIMSON, null), ItemBlockHangingSign.class),
	CRIMSON_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.CRIMSON.isEnabled(), new BlockHangingSign(WoodVariant.CRIMSON, CRIMSON_HANGING_SIGN.get()), null),
	WARPED_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.WARPED.isEnabled(), new BlockHangingSign(WoodVariant.WARPED, null), ItemBlockHangingSign.class),
	WARPED_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.WARPED.isEnabled(), new BlockHangingSign(WoodVariant.WARPED, WARPED_HANGING_SIGN.get()), null),
	MANGROVE_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.MANGROVE.isEnabled(), new BlockHangingSign(WoodVariant.MANGROVE, null), ItemBlockHangingSign.class),
	MANGROVE_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.MANGROVE.isEnabled(), new BlockHangingSign(WoodVariant.MANGROVE, MANGROVE_HANGING_SIGN.get()), null),
	CHERRY_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.CHERRY.isEnabled(), new BlockHangingSign(WoodVariant.CHERRY, null), ItemBlockHangingSign.class),
	CHERRY_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.CHERRY.isEnabled(), new BlockHangingSign(WoodVariant.CHERRY, CHERRY_HANGING_SIGN.get()), null),
	BAMBOO_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.BAMBOO.isEnabled(), new BlockHangingSign(WoodVariant.BAMBOO, null), ItemBlockHangingSign.class),
	BAMBOO_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.BAMBOO.isEnabled(), new BlockHangingSign(WoodVariant.BAMBOO, BAMBOO_HANGING_SIGN.get()), null),
	PALE_OAK_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.PALE_OAK.isEnabled(), new BlockHangingSign(WoodVariant.PALE_OAK, null), ItemBlockHangingSign.class),
	PALE_OAK_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.PALE_OAK.isEnabled(), new BlockHangingSign(WoodVariant.PALE_OAK, PALE_OAK_HANGING_SIGN.get()), null),
	POPLAR_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.POPLAR.isEnabled(), new BlockHangingSign(WoodVariant.POPLAR, null), ItemBlockHangingSign.class),
	POPLAR_WALL_HANGING_SIGN(ConfigBlocksItems.enableHangingSigns && WoodVariant.POPLAR.isEnabled(), new BlockHangingSign(WoodVariant.POPLAR, POPLAR_HANGING_SIGN.get()), null),

	OAK_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.OAK.isEnabled(), new BlockShelf(WoodVariant.OAK)),
	SPRUCE_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.SPRUCE.isEnabled(), new BlockShelf(WoodVariant.SPRUCE)),
	BIRCH_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.BIRCH.isEnabled(), new BlockShelf(WoodVariant.BIRCH)),
	JUNGLE_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.JUNGLE.isEnabled(), new BlockShelf(WoodVariant.JUNGLE)),
	ACACIA_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.ACACIA.isEnabled(), new BlockShelf(WoodVariant.ACACIA)),
	DARK_OAK_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.DARK_OAK.isEnabled(), new BlockShelf(WoodVariant.DARK_OAK)),
	CRIMSON_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.CRIMSON.isEnabled(), new BlockShelf(WoodVariant.CRIMSON)),
	WARPED_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.WARPED.isEnabled(), new BlockShelf(WoodVariant.WARPED)),
	MANGROVE_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.MANGROVE.isEnabled(), new BlockShelf(WoodVariant.MANGROVE)),
	CHERRY_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.CHERRY.isEnabled(), new BlockShelf(WoodVariant.CHERRY)),
	BAMBOO_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.BAMBOO.isEnabled(), new BlockShelf(WoodVariant.BAMBOO)),
	PALE_OAK_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.PALE_OAK.isEnabled(), new BlockShelf(WoodVariant.PALE_OAK)),
	POPLAR_SHELF(ConfigBlocksItems.enableShelves && WoodVariant.POPLAR.isEnabled(), new BlockShelf(WoodVariant.POPLAR)),

	BELL(ConfigBlocksItems.enableBell, new BlockBell()),
	CAMPFIRE(ConfigBlocksItems.enableCampfires, new BlockCampfire(false)),
	SOUL_CAMPFIRE(ConfigBlocksItems.enableCampfires, new BlockCampfire(true)),
	CHISELED_BOOKSHELF(ConfigBlocksItems.enableChiseledBookshelf, new BlockChiseledBookshelf()),
	CRAFTER(ConfigBlocksItems.enableCrafter, new BlockCrafter()),
	DECORATED_POT(ConfigBlocksItems.enableDecoratedPot, new BlockDecoratedPot(), ItemBlockDecoratedPot.class),
	DRAGON_HEAD(ConfigBlocksItems.enableMobHeads, new BlockMobHead(true), ItemBlockMobHead.class),
	PIGLIN_HEAD(ConfigBlocksItems.enableMobHeads, new BlockMobHead(false), ItemBlockMobHead.class),
	GRINDSTONE(ConfigBlocksItems.enableGrindstone, new BlockGrindstone()),
	HEAVY_CORE(ConfigBlocksItems.enableHeavyCore, new BlockHeavyCore()),
	LECTERN(ConfigBlocksItems.enableLectern, new BlockLectern()),
	POWDER_SNOW(ConfigBlocksItems.enablePowderSnow, new BlockPowderSnow(), null),
	RESPAWN_ANCHOR(ConfigBlocksItems.enableRespawnAnchor, new BlockRespawnAnchor()),
	SCAFFOLDING(ConfigBlocksItems.enableScaffolding, new BlockScaffolding(), ItemBlockScaffolding.class),
	STRAW_BED(ConfigBlocksItems.enableStrawBed, new BlockStrawBed(), ItemBlockDyedBed.class),

	COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(0)),
	EXPOSED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(1)),
	WEATHERED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(2)),
	OXIDIZED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(3)),
	WAXED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(4)),
	WAXED_EXPOSED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(5)),
	WAXED_WEATHERED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(6)),
	WAXED_OXIDIZED_COPPER_CHEST(ConfigBlocksItems.enableCopper, new BlockCopperChest(7)),
	COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(0)),
	EXPOSED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(1)),
	WEATHERED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(2)),
	OXIDIZED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(3)),
	WAXED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(4)),
	WAXED_EXPOSED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(5)),
	WAXED_WEATHERED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(6)),
	WAXED_OXIDIZED_COPPER_GOLEM_STATUE(ConfigBlocksItems.enableCopper, new BlockCopperGolemStatue(7)),

	CORAL_BLOCK(ConfigBlocksItems.enableCorals, new BlockCoralBlock(false)),
	DEAD_CORAL_BLOCK(ConfigBlocksItems.enableCorals, new BlockCoralBlock(true)),
	CORAL(ConfigBlocksItems.enableCorals, new BlockCoral(false)),
	DEAD_CORAL(ConfigBlocksItems.enableCorals, new BlockCoral(true)),
	TUBE_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(0, false)),
	BRAIN_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(1, false)),
	BUBBLE_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(2, false)),
	FIRE_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(3, false)),
	HORN_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(4, false)),
	DEAD_TUBE_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(0, true)),
	DEAD_BRAIN_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(1, true)),
	DEAD_BUBBLE_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(2, true)),
	DEAD_FIRE_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(3, true)),
	DEAD_HORN_CORAL_FAN(ConfigBlocksItems.enableCorals, new BlockCoralFan(4, true)),
	KELP(ConfigBlocksItems.enableKelp, new BlockKelp()),
	SEAGRASS(ConfigBlocksItems.enableSeagrass, new BlockSeagrass()),
	TALL_SEAGRASS(ConfigBlocksItems.enableSeagrass, new BlockTallSeagrass(), null),
	SEA_PICKLE(ConfigBlocksItems.enableSeaPickle, new BlockSeaPickle()),
	CONDUIT(ConfigBlocksItems.enableConduit, new BlockConduit()),
	FROGSPAWN(ConfigBlocksItems.enableFrogspawn, new BlockFrogspawn(), ItemBlockFrogspawn.class),
	DRIED_GHAST(ConfigBlocksItems.enableDriedGhast, new BlockDriedGhast()),
	SNIFFER_EGG(ConfigBlocksItems.enableSnifferEgg, new BlockSnifferEgg()),
	TURTLE_EGG(ConfigBlocksItems.enableTurtleEgg, new BlockTurtleEgg()),
	SUSPICIOUS_SAND(ConfigBlocksItems.enableSuspiciousBlocks, new BlockSuspicious("sand", Blocks.sand, ModSounds.soundSuspiciousSand)),
	SUSPICIOUS_GRAVEL(ConfigBlocksItems.enableSuspiciousBlocks, new BlockSuspicious("gravel", Blocks.gravel, ModSounds.soundSuspiciousGravel)),
	CREAKING_HEART(ConfigBlocksItems.enableCreakingHeart, new BlockCreakingHeart()),
	TRIAL_SPAWNER(ConfigBlocksItems.enableTrialChamberBlocks, new BlockTrialSpawner(), ItemBlockOminous.class),
	VAULT(ConfigBlocksItems.enableTrialChamberBlocks, new BlockVault(), ItemBlockOminous.class),
	CHAIN_COMMAND_BLOCK(ConfigBlocksItems.enableNewCommandBlocks, new BlockDirectionalCommandBlock("chain", true), ItemBlockOperator.class),
	REPEATING_COMMAND_BLOCK(ConfigBlocksItems.enableNewCommandBlocks, new BlockDirectionalCommandBlock("repeating", false), ItemBlockOperator.class),
	STRUCTURE_BLOCK(ConfigBlocksItems.enableStructureBlocks, new BlockStructureBlock(), ItemBlockOperator.class),
	STRUCTURE_VOID(ConfigBlocksItems.enableStructureBlocks, new BlockStructureVoid()),
	JIGSAW(ConfigBlocksItems.enableStructureBlocks, new BlockJigsaw(), ItemBlockOperator.class),
	TEST_BLOCK(ConfigBlocksItems.enableTestBlocks, new BlockTestBlock(), ItemBlockOperator.class),
	TEST_INSTANCE_BLOCK(ConfigBlocksItems.enableTestBlocks, new BlockTestInstance(), ItemBlockOperator.class)
	;

	public static final ModBlocks[] DOORS = new ModBlocks[]{DOOR_SPRUCE, DOOR_BIRCH, DOOR_JUNGLE, DOOR_ACACIA, DOOR_DARK_OAK, CRIMSON_DOOR, WARPED_DOOR, MANGROVE_DOOR, CHERRY_DOOR, BAMBOO_DOOR, PALE_OAK_DOOR, POPLAR_DOOR};
	public static final ModBlocks[] FENCE_GATES = new ModBlocks[]{FENCE_GATE_SPRUCE, FENCE_GATE_BIRCH, FENCE_GATE_JUNGLE, FENCE_GATE_ACACIA, FENCE_GATE_DARK_OAK, CRIMSON_FENCE_GATE, WARPED_FENCE_GATE, MANGROVE_FENCE_GATE, CHERRY_FENCE_GATE, BAMBOO_FENCE_GATE, PALE_OAK_FENCE_GATE, POPLAR_FENCE_GATE};
	public static final ModBlocks[] PRESSURE_PLATES = new ModBlocks[]{PRESSURE_PLATE_SPRUCE, PRESSURE_PLATE_BIRCH, PRESSURE_PLATE_JUNGLE, PRESSURE_PLATE_ACACIA, PRESSURE_PLATE_DARK_OAK, CRIMSON_PRESSURE_PLATE, WARPED_PRESSURE_PLATE, MANGROVE_PRESSURE_PLATE, CHERRY_PRESSURE_PLATE, BAMBOO_PRESSURE_PLATE, PALE_OAK_PRESSURE_PLATE, POPLAR_PRESSURE_PLATE};
	public static final ModBlocks[] BUTTONS = new ModBlocks[]{BUTTON_SPRUCE, BUTTON_BIRCH, BUTTON_JUNGLE, BUTTON_ACACIA, BUTTON_DARK_OAK, CRIMSON_BUTTON, WARPED_BUTTON, MANGROVE_BUTTON, CHERRY_BUTTON, BAMBOO_BUTTON, PALE_OAK_BUTTON, POPLAR_BUTTON};
	public static final ModBlocks[] TRAPDOORS = new ModBlocks[]{TRAPDOOR_SPRUCE, TRAPDOOR_BIRCH, TRAPDOOR_JUNGLE, TRAPDOOR_ACACIA, TRAPDOOR_DARK_OAK, CRIMSON_TRAPDOOR, WARPED_TRAPDOOR, MANGROVE_TRAPDOOR, CHERRY_TRAPDOOR, BAMBOO_TRAPDOOR, PALE_OAK_TRAPDOOR, POPLAR_TRAPDOOR};

	public static final ModBlocks[] FENCES = new ModBlocks[]{FENCE_SPRUCE, FENCE_BIRCH, FENCE_JUNGLE, FENCE_ACACIA, FENCE_DARK_OAK};

	public static final ModBlocks[] BEDS = new ModBlocks[]{WHITE_BED, ORANGE_BED, MAGENTA_BED, LIGHT_BLUE_BED, YELLOW_BED, LIME_BED, PINK_BED, GRAY_BED, LIGHT_GRAY_BED, CYAN_BED,
			PURPLE_BED, BLUE_BED, BROWN_BED, GREEN_BED, BLACK_BED};
	public static final ModBlocks[] TERRACOTTA = new ModBlocks[]{WHITE_GLAZED_TERRACOTTA, ORANGE_GLAZED_TERRACOTTA, MAGENTA_GLAZED_TERRACOTTA, LIGHT_BLUE_GLAZED_TERRACOTTA,
			YELLOW_GLAZED_TERRACOTTA, LIME_GLAZED_TERRACOTTA, PINK_GLAZED_TERRACOTTA, GRAY_GLAZED_TERRACOTTA, LIGHT_GRAY_GLAZED_TERRACOTTA, CYAN_GLAZED_TERRACOTTA,
			PURPLE_GLAZED_TERRACOTTA, BLUE_GLAZED_TERRACOTTA, BROWN_GLAZED_TERRACOTTA, GREEN_GLAZED_TERRACOTTA, RED_GLAZED_TERRACOTTA, BLACK_GLAZED_TERRACOTTA};

	public static final ModBlocks[] COPPER_BARS_STAGES = new ModBlocks[]{COPPER_BARS, EXPOSED_COPPER_BARS, WEATHERED_COPPER_BARS, OXIDIZED_COPPER_BARS, WAXED_COPPER_BARS, WAXED_EXPOSED_COPPER_BARS, WAXED_WEATHERED_COPPER_BARS, WAXED_OXIDIZED_COPPER_BARS};
	public static final ModBlocks[] COPPER_CHAIN_STAGES = new ModBlocks[]{COPPER_CHAIN, EXPOSED_COPPER_CHAIN, WEATHERED_COPPER_CHAIN, OXIDIZED_COPPER_CHAIN, WAXED_COPPER_CHAIN, WAXED_EXPOSED_COPPER_CHAIN, WAXED_WEATHERED_COPPER_CHAIN, WAXED_OXIDIZED_COPPER_CHAIN};
	public static final ModBlocks[] COPPER_LANTERN_STAGES = new ModBlocks[]{COPPER_LANTERN, EXPOSED_COPPER_LANTERN, WEATHERED_COPPER_LANTERN, OXIDIZED_COPPER_LANTERN, WAXED_COPPER_LANTERN, WAXED_EXPOSED_COPPER_LANTERN, WAXED_WEATHERED_COPPER_LANTERN, WAXED_OXIDIZED_COPPER_LANTERN};
	public static final ModBlocks[] LIGHTNING_ROD_STAGES = new ModBlocks[]{LIGHTNING_ROD, EXPOSED_LIGHTNING_ROD, WEATHERED_LIGHTNING_ROD, OXIDIZED_LIGHTNING_ROD, WAXED_LIGHTNING_ROD, WAXED_EXPOSED_LIGHTNING_ROD, WAXED_WEATHERED_LIGHTNING_ROD, WAXED_OXIDIZED_LIGHTNING_ROD};

	public static final ModBlocks[] COPPER_CHEST_STAGES = new ModBlocks[]{COPPER_CHEST, EXPOSED_COPPER_CHEST, WEATHERED_COPPER_CHEST, OXIDIZED_COPPER_CHEST, WAXED_COPPER_CHEST, WAXED_EXPOSED_COPPER_CHEST, WAXED_WEATHERED_COPPER_CHEST, WAXED_OXIDIZED_COPPER_CHEST};
	public static final ModBlocks[] COPPER_GOLEM_STATUE_STAGES = new ModBlocks[]{COPPER_GOLEM_STATUE, EXPOSED_COPPER_GOLEM_STATUE, WEATHERED_COPPER_GOLEM_STATUE, OXIDIZED_COPPER_GOLEM_STATUE, WAXED_COPPER_GOLEM_STATUE, WAXED_EXPOSED_COPPER_GOLEM_STATUE, WAXED_WEATHERED_COPPER_GOLEM_STATUE, WAXED_OXIDIZED_COPPER_GOLEM_STATUE};

	/** In the order of the types in {@link CoralTypes}. */
	public static final ModBlocks[] CORAL_FANS = new ModBlocks[]{TUBE_CORAL_FAN, BRAIN_CORAL_FAN, BUBBLE_CORAL_FAN, FIRE_CORAL_FAN, HORN_CORAL_FAN};
	public static final ModBlocks[] DEAD_CORAL_FANS = new ModBlocks[]{DEAD_TUBE_CORAL_FAN, DEAD_BRAIN_CORAL_FAN, DEAD_BUBBLE_CORAL_FAN, DEAD_FIRE_CORAL_FAN, DEAD_HORN_CORAL_FAN};

	/** The one without a color comes first, the others have the same order as wool. */
	public static final ModBlocks[] CANDLES = new ModBlocks[]{CANDLE, WHITE_CANDLE, ORANGE_CANDLE, MAGENTA_CANDLE, LIGHT_BLUE_CANDLE, YELLOW_CANDLE, LIME_CANDLE, PINK_CANDLE, GRAY_CANDLE, LIGHT_GRAY_CANDLE, CYAN_CANDLE, PURPLE_CANDLE, BLUE_CANDLE, BROWN_CANDLE, GREEN_CANDLE, RED_CANDLE, BLACK_CANDLE};
	/** In the order of {@link WoodVariant}. */
	public static final ModBlocks[] HANGING_SIGNS = new ModBlocks[]{OAK_HANGING_SIGN, SPRUCE_HANGING_SIGN, BIRCH_HANGING_SIGN, JUNGLE_HANGING_SIGN, ACACIA_HANGING_SIGN, DARK_OAK_HANGING_SIGN, CRIMSON_HANGING_SIGN, WARPED_HANGING_SIGN, MANGROVE_HANGING_SIGN, CHERRY_HANGING_SIGN, BAMBOO_HANGING_SIGN, PALE_OAK_HANGING_SIGN, POPLAR_HANGING_SIGN};
	/** In the order of {@link WoodVariant}. */
	public static final ModBlocks[] SHELVES = new ModBlocks[]{OAK_SHELF, SPRUCE_SHELF, BIRCH_SHELF, JUNGLE_SHELF, ACACIA_SHELF, DARK_OAK_SHELF, CRIMSON_SHELF, WARPED_SHELF, MANGROVE_SHELF, CHERRY_SHELF, BAMBOO_SHELF, PALE_OAK_SHELF, POPLAR_SHELF};

	public static final ModBlocks[] CONCRETE_SLABS = new ModBlocks[]{CONCRETE_SLAB, CONCRETE_SLAB_2};
	public static final ModBlocks[] CONCRETE_STAIRS = new ModBlocks[]{WHITE_CONCRETE_STAIRS, ORANGE_CONCRETE_STAIRS, MAGENTA_CONCRETE_STAIRS, LIGHT_BLUE_CONCRETE_STAIRS, YELLOW_CONCRETE_STAIRS,
			LIME_CONCRETE_STAIRS, PINK_CONCRETE_STAIRS, GRAY_CONCRETE_STAIRS, LIGHT_GRAY_CONCRETE_STAIRS, CYAN_CONCRETE_STAIRS, PURPLE_CONCRETE_STAIRS,
			BLUE_CONCRETE_STAIRS, BROWN_CONCRETE_STAIRS, GREEN_CONCRETE_STAIRS, RED_CONCRETE_STAIRS, BLACK_CONCRETE_STAIRS};
	public static final ModBlocks[] WOOL_SLABS = new ModBlocks[]{WOOL_SLAB, WOOL_SLAB_2};
	public static final ModBlocks[] WOOL_STAIRS = new ModBlocks[]{WHITE_WOOL_STAIRS, ORANGE_WOOL_STAIRS, MAGENTA_WOOL_STAIRS, LIGHT_BLUE_WOOL_STAIRS, YELLOW_WOOL_STAIRS,
			LIME_WOOL_STAIRS, PINK_WOOL_STAIRS, GRAY_WOOL_STAIRS, LIGHT_GRAY_WOOL_STAIRS, CYAN_WOOL_STAIRS, PURPLE_WOOL_STAIRS,
			BLUE_WOOL_STAIRS, BROWN_WOOL_STAIRS, GREEN_WOOL_STAIRS, RED_WOOL_STAIRS, BLACK_WOOL_STAIRS};

	/*
	 * Stand-in static final fields because some mods incorrectly referenced my code directly.
	 * They should be using GameRegistry.findBlock but it is what it is I guess.
	 */

	//Immersive Cavegen
	@Deprecated
	public static final Block deepslate = DEEPSLATE.get();

	//D-Mod
	@Deprecated
	public static final Block sweet_berry_bush = SWEET_BERRY_BUSH.get();

	//WTF Cave Biomes
	@Deprecated
	public static final Block prismarine = PRISMARINE_BLOCK.get();
	@Deprecated
	public static final Block sea_lantern = SEA_LANTERN.get();
	@Deprecated
	public static final Block red_sandstone = RED_SANDSTONE.get();

	public static final ModBlocks[] VALUES = values();
	public static void init() {
		for (ModBlocks block : VALUES) {
			if (block.isEnabled()) {
				if (block.getItemBlock() != null || !block.getHasItemBlock()) {
					GameRegistry.registerBlock(block.get(), block.getItemBlock(), block.name().toLowerCase());
					//This part is used if the getItemBlock() is not ItemBlock.class, so we register a custom ItemBlock class as the ItemBlock
					//It is also used if the getItemBlock() == null and getHasItemBlock() is false, meaning we WANT to register it as null, making the block have no inventory item.
				} else {
					GameRegistry.registerBlock(block.get(), block.name().toLowerCase());
					//Used if getItemBlock() == null but getHasItemBlock() is true, registering it with a default inventory item.
				}
			}
		}
	}

	private final boolean isEnabled;
	private final Block theBlock;
	/**
	 * null == default ItemBlock
	 */
	private final Class<? extends ItemBlock> itemBlock;
	/**
	 * Determines if we should register the block with an ItemBlock.
	 * Set to false when the constructor that specifies the ItemBlock is specifically set to false.
	 */
	private boolean hasItemBlock;

	ModBlocks(Boolean enabled, Block block) {
		this(enabled, block,
				block instanceof BaseSlab ? BaseSlabItemBlock.class
//						: block instanceof BaseWall ? BaseWallItemBlock.class
						: block instanceof BaseDoor ? ItemBlockNewDoor.class
						: block instanceof BaseFlower ? BasePotableItemBlock.class
						: block instanceof BaseLeaves ? BaseLeavesItemBlock.class
						: block instanceof ISubBlocksBlock ? BaseItemBlock.class
						: null);
		hasItemBlock = true;
	}

	ModBlocks(Boolean enabled, Block block, Class<? extends ItemBlock> iblock) {
		isEnabled = enabled;
		theBlock = block;
		itemBlock = iblock;
		hasItemBlock = iblock != null;
	}

	/**
	 * If this is false, the block is initialized without an inventory item, or ItemBlock.
	 */
	public boolean getHasItemBlock() {
		return hasItemBlock;
	}

	public Block get() {
		return theBlock;
	}

	public Class<? extends ItemBlock> getItemBlock() {
		return itemBlock;
	}

	public Item getItem() {
		return Item.getItemFromBlock(get());
	}

	public boolean isEnabled() {
		return isEnabled;
	}

	public ItemStack newItemStack() {
		return newItemStack(1);
	}

	public ItemStack newItemStack(int count) {
		return newItemStack(count, 0);
	}

	public ItemStack newItemStack(int count, int meta) {
		return new ItemStack(this.get(), count, meta);
	}
}
