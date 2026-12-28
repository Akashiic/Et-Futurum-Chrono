package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.Block.SoundType;

import java.util.ArrayList;
import java.util.List;

public class ModSounds {

	/** Instead of a sound that isn't played */
	public static final String SILENT = "none";

	private static final List<CustomSound> SOUNDS_REGISTRY = new ArrayList<>();

	public static List<CustomSound> getSounds() {
		return SOUNDS_REGISTRY;
	}

	/** The one of 1.7.10 has no sound for being walked on or mined. */
	public static final SoundType soundAnvil = new CustomSound("anvil", 0.3F, 1).setDisabledSound(Block.soundTypeAnvil);
	public static final SoundType soundSlime = new CustomSound("slime_block") {
		@Override
		public SoundType getDisabledSound() {
			return this;
		}
	};
	public static final SoundType soundLantern = new CustomSound("lantern").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundSoulSand = new CustomSound("soul_sand").setDisabledSound(Block.soundTypeSand);
	public static final SoundType soundSoulSoil = new CustomSound("soul_soil").setDisabledSound(Block.soundTypeGravel);
	public static final SoundType soundNetherBricks = new CustomSound("nether_bricks");
	public static final SoundType soundBoneBlock = new CustomSound("bone_block");
	public static final SoundType soundNetherrack = new CustomSound("netherrack");
	public static final SoundType soundNetherOre = new CustomSound("nether_ore");
	public static final SoundType soundGildedBlackstone = new CustomSound("gilded_blackstone");
	public static final SoundType soundAncientDebris = new CustomSound("ancient_debris");
	public static final SoundType soundBasalt = new CustomSound("basalt");
	public static final SoundType soundNetherite = new CustomSound("netherite_block").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundCrops = new CustomSound("crop") {
		@Override
		public String getStepResourcePath() {
			return Block.soundTypeGrass.getStepResourcePath();
		}

		@Override
		public String func_150496_b() {
			return Reference.MCAssetVer + ":item." + soundName + ".plant";
		}
	}.withOnlyStepSound().setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCropWarts = new CustomSound("nether_wart") {
		@Override
		public String getStepResourcePath() {
			return Block.soundTypeStone.getStepResourcePath();
		}

		@Override
		public String func_150496_b() {
			return Reference.MCAssetVer + ":item." + soundName + ".plant";
		}
	}.withOnlyStepSound().setDisabledSound(Block.soundTypeStone);
	public static final SoundType soundCopper = new CustomSound("copper").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundCopperGrate = new CustomSound("copper_grate").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundCopperBulb = new CustomSound("copper_bulb").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundBerryBush = new CustomSound("sweet_berry_bush") {
		@Override
		public String getStepResourcePath() {
			return Block.soundTypeGrass.getStepResourcePath();
		}
	}.withOnlyStepSound().setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundDeepslate = new CustomSound("deepslate");
	public static final SoundType soundDeepslateBricks = new CustomSound("deepslate_bricks");
	public static final SoundType soundDeepslateTiles = new CustomSound("deepslate_tiles");
	public static final SoundType soundTuff = new CustomSound("tuff");
	public static final SoundType soundPolishedTuff = new CustomSound("polished_tuff");
	public static final SoundType soundTuffBricks = new CustomSound("tuff_bricks");
	public static final SoundType soundSculk = new CustomSound("sculk").setDisabledSound(soundSlime);
	public static final SoundType soundSculkCatalyst = new CustomSound("sculk_catalyst");
	public static final SoundType soundSculkVein = new CustomSound("sculk_vein").setDisabledSound(soundSlime);
	public static final SoundType soundSculkSensor = new CustomSound("sculk_sensor");
	public static final SoundType soundSculkShrieker = new CustomSound("sculk_shrieker");
	public static final SoundType soundVines = new CustomSound("vine").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCalcite = new CustomSound("calcite");
	public static final SoundType soundAmethystBlock = new CustomSound("amethyst_block");
	public static final SoundType soundAmethystBudSmall = new CustomSound("small_amethyst_bud") {
		@Override
		public String getStepResourcePath() {
			return soundAmethystCluster.getStepResourcePath();
		}
	}.withHitSound("amethyst_cluster").withFallSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundAmethystBudMed = new CustomSound("medium_amethyst_bud") {
		@Override
		public String getStepResourcePath() {
			return soundAmethystCluster.getStepResourcePath();
		}
	}.withHitSound("amethyst_cluster").withFallSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundAmethystBudLrg = new CustomSound("large_amethyst_bud") {
		@Override
		public String getStepResourcePath() {
			return soundAmethystCluster.getStepResourcePath();
		}
	}.withHitSound("amethyst_cluster").withFallSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundAmethystCluster = new CustomSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundResin = new CustomSound("resin").withSilentMining();
	public static final SoundType soundResinBricks = new CustomSound("resin_bricks");
	public static final SoundType soundFroglight = new CustomSound("froglight");
	public static final SoundType soundSulfur = modern("sulfur", Block.soundTypeStone);
	public static final SoundType soundCinnabar = modern("cinnabar", Block.soundTypeStone);
	public static final SoundType soundPackedIce = modern("packed_ice", Block.soundTypeGlass);
	public static final SoundType soundChiseledSoulshale = modern("chiseled_soulshale", Block.soundTypeStone);
	public static final SoundType soundPoplarLeaves = modern("poplar_leaves", Block.soundTypeGrass);
	public static final SoundType soundLodestone = new CustomSound("lodestone");
	public static final SoundType soundDripstoneBlock = new CustomSound("dripstone_block");
	public static final SoundType soundPointedDripstone = new CustomSound("pointed_dripstone");
	public static final SoundType soundWetGrass = new CustomSound("wet_grass").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundHoneyBlock = new CustomSound("honey_block").setDisabledSound(soundSlime);
	public static final SoundType soundCoralBlock = new CustomSound("coral_block").setDisabledSound(soundSlime);
	public static final SoundType soundChain = new CustomSound("chain").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundSponge = new CustomSound("sponge").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundWetSponge = new CustomSound("wet_sponge").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundNylium = new CustomSound("nylium");
	public static final SoundType soundNetherRoots = new CustomSound("roots").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundNetherSprouts = new CustomSound("nether_sprouts").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundWartBlock = new CustomSound("wart_block").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundShroomlight = new CustomSound("shroomlight").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundWeepingVines = new CustomSound("weeping_vines").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundStem = new CustomSound("stem").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundFungus = new CustomSound("fungus").withSilentMining().setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundNetherWood = new CustomSound("nether_wood").setDisabledSound(Block.soundTypeWood);

	public static final SoundType soundMud = new CustomSound("mud").setDisabledSound(Block.soundTypeGravel);
	public static final SoundType soundMangroveRoots = new CustomSound("mangrove_roots").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundMuddyMangroveRoots = new CustomSound("muddy_mangrove_roots").setDisabledSound(Block.soundTypeGravel);
	public static final SoundType soundPackedMud = new CustomSound("packed_mud");
	public static final SoundType soundMudBricks = new CustomSound("mud_bricks");

	public static final SoundType soundAzalea = new CustomSound("azalea").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundAzaleaLeaves = new CustomSound("azalea_leaves").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundHangingRoots = new CustomSound("hanging_roots").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundRootedDirt = new CustomSound("rooted_dirt").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundMoss = new CustomSound("moss").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundMossCarpet = new CustomSound("moss_carpet").setDisabledSound(Block.soundTypeGrass);

	public static final SoundType soundCherrySapling = new CustomSound("cherry_sapling").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCherryLeaves = new CustomSound("cherry_leaves").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCherryWood = new CustomSound("cherry_wood").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundPinkPetals = new CustomSound("pink_petals").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundBamboo = new CustomSound("bamboo").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundBambooWood = new CustomSound("bamboo_wood").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundBambooSapling = new CustomSound("bamboo_sapling") {
		@Override
		public String getStepResourcePath() {
			return soundBamboo.getStepResourcePath();
		}
	}.withFallSound("bamboo").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCactusFlower = withGrassSteps(Reference.MCAssetVer, "cactus_flower").setDisabledSound(Block.soundTypeCloth);
	public static final SoundType soundRedShrub = withGrassSteps(Reference.MODERN_ASSET_VER, "red_shrub").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundLeafLitter = new CustomSound("leaf_litter").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundSporeBlossom = new CustomSound("spore_blossom").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundSmallDripleaf = new CustomSound("small_dripleaf").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundBigDripleaf = new CustomSound("big_dripleaf").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundShelfMushroom = modern("shelf_mushroom", Block.soundTypeGrass).withSilentMining();
	public static final SoundType soundSulfurSpike = modern("sulfur_spike", Block.soundTypeStone);
	public static final SoundType soundPotentSulfur = modern("potent_sulfur", Block.soundTypeStone);
	public static final SoundType soundIcicle = modern("icicle", Block.soundTypeGlass);
	public static final SoundType soundIceCrystal = modern("ice_crystal", Block.soundTypeGlass);
	public static final SoundType soundBrittleIce = modern("brittle_ice", Block.soundTypeGlass);
	public static final SoundType soundCandle = new CustomSound("candle").setDisabledSound(Block.soundTypeCloth);
	public static final SoundType soundHangingSign = new CustomSound("hanging_sign").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundNetherWoodHangingSign = new CustomSound("nether_wood_hanging_sign").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundCherryWoodHangingSign = new CustomSound("cherry_wood_hanging_sign").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundBambooWoodHangingSign = new CustomSound("bamboo_wood_hanging_sign").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundShelf = new CustomSound("shelf").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundChiseledBookshelf = new CustomSound("chiseled_bookshelf").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundDecoratedPot = new CustomSound("decorated_pot").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundHeavyCore = new CustomSound("heavy_core").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundPowderSnow = new CustomSound("powder_snow").setDisabledSound(Block.soundTypeSnow);
	public static final SoundType soundScaffolding = new CustomSound("scaffolding").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundCopperGolemStatue = new CustomSound("copper_golem_statue").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundFrogspawn = new CustomSound("frogspawn").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundDriedGhast = new CustomSound("dried_ghast").withSilentMining().setDisabledSound(Block.soundTypeStone);
	public static final SoundType soundSuspiciousSand = new CustomSound("suspicious_sand").setDisabledSound(Block.soundTypeSand);
	public static final SoundType soundSuspiciousGravel = new CustomSound("suspicious_gravel").setDisabledSound(Block.soundTypeGravel);
	public static final SoundType soundCreakingHeart = new CustomSound("creaking_heart").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundTrialSpawner = new CustomSound("trial_spawner").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundVault = new CustomSound("vault").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundStrawBed = modern("straw_bed", Block.soundTypeGrass);
	public static final SoundType soundCobweb = modern("cobweb", Block.soundTypeStone);
	public static final SoundType soundIron = modern("iron", Block.soundTypeMetal);
	public static final SoundType soundSpawner = modern("spawner", Block.soundTypeMetal);
	public static final SoundType soundIce = modern("ice", Block.soundTypeGlass);
	public static final SoundType soundBlueIce = modern("blue_ice", Block.soundTypeGlass);
	public static final SoundType soundFrostedIce = modern("frosted_ice", Block.soundTypeGlass);
	public static final SoundType soundNetherGoldOre = modern("nether_gold_ore", Block.soundTypeStone);
	public static final SoundType soundPolishedDeepslate = modern("polished_deepslate", Block.soundTypeStone);
	public static final SoundType soundFloweringAzalea = modern("flowering_azalea", Block.soundTypeGrass);
	public static final SoundType soundCaveVines = modern("cave_vines", Block.soundTypeGrass);
	public static final SoundType soundLilyPad = new CustomSound("big_dripleaf") {
		@Override
		public String func_150496_b() {
			return Reference.MCAssetVer + ":block.lily_pad.place";
		}
	}.setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundHardCrops = new CustomSound("wood") {
		@Override
		public String getBreakSound() {
			return Block.soundTypeWood.getBreakSound();
		}

		@Override
		public String getStepResourcePath() {
			return Block.soundTypeWood.getStepResourcePath();
		}

		@Override
		public String func_150496_b() {
			return Reference.MCAssetVer + ":item.crop.plant";
		}
	}.withOnlyStepSound().setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundGlowLichen = new CustomSound("vine") {
		@Override
		public String getBreakSound() {
			return Block.soundTypeGrass.getBreakSound();
		}

		@Override
		public String func_150496_b() {
			return Block.soundTypeGrass.func_150496_b();
		}
	}.withHitSound("grass").withFallSound("grass").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundPainting = new CustomSound("painting") {
		@Override
		public String getBreakSound() {
			return Reference.MCAssetVer + ":entity.painting.break";
		}

		@Override
		public String getStepResourcePath() {
			return Block.soundTypeWood.getStepResourcePath();
		}

		@Override
		public String func_150496_b() {
			return Reference.MCAssetVer + ":entity.painting.place";
		}
	}.withOnlyStepSound().setDisabledSound(Block.soundTypeWood);

	/**
	 * For plants that only have sounds for breaking and placing them.
	 */
	private static CustomSound withGrassSteps(String assetVer, String name) {
		return new CustomSound(assetVer, name, 1, 1) {
			@Override
			public String getStepResourcePath() {
				return Block.soundTypeGrass.getStepResourcePath();
			}
		}.withOnlyStepSound();
	}

	/**
	 * @return what plays while the block is being mined
	 */
	public static String getHitSound(SoundType type) {
		return type instanceof CustomSound sound && sound.hitSound != null ? sound.hitSound : type.getStepResourcePath();
	}

	/**
	 * @return what plays when something falls on the block
	 */
	public static String getFallSound(SoundType type) {
		return type instanceof CustomSound sound && sound.fallSound != null ? sound.fallSound : type.getStepResourcePath();
	}

	private static CustomSound modern(String name, SoundType disabledSound) {
		return new CustomSound(Reference.MODERN_ASSET_VER, name, 1, 1).setDisabledSound(disabledSound);
	}

	public static class CustomSound extends SoundType {

		private final String assetVer;
		private SoundType disabledSound;
		private String hitSound;
		private String fallSound;

		/**
		 * @param assetVer {@link Reference#MCAssetVer} or {@link Reference#MODERN_ASSET_VER}
		 */
		public CustomSound(String assetVer, String name, float volume, float pitch) {
			super(name, volume, pitch);
			this.assetVer = assetVer;
			SOUNDS_REGISTRY.add(this);
			disabledSound = Block.soundTypeStone;
			withHitSound(name);
			withFallSound(name);
		}

		public CustomSound(String name, float volume, float pitch) {
			this(Reference.MCAssetVer, name, volume, pitch);
		}

		public CustomSound(String name) {
			this(name, 1f, 1f);
		}

		@Override
		public String getBreakSound() {
			return assetVer + ":block." + soundName + ".break";
		}

		@Override
		public String getStepResourcePath() {
			return assetVer + ":block." + soundName + ".step";
		}

		/**
		 * MCP name: {@code getPlaceSound}
		 */
		@Override
		public String func_150496_b() {
			return assetVer + ":block." + soundName + ".place";
		}

		public SoundType getDisabledSound() {
			return disabledSound;
		}

		protected CustomSound setDisabledSound(SoundType type) {
			disabledSound = type;
			return this;
		}

		/**
		 * For blocks where being mined doesn't sound like being walked on.
		 */
		protected CustomSound withHitSound(String block) {
			hitSound = assetVer + ":block." + block + ".hit";
			return this;
		}

		/**
		 * For blocks where being fallen on doesn't sound like being walked on.
		 */
		protected CustomSound withFallSound(String block) {
			fallSound = assetVer + ":block." + block + ".fall";
			return this;
		}

		/**
		 * For blocks where being mined and being fallen on sounds like being walked on.
		 */
		protected CustomSound withOnlyStepSound() {
			hitSound = null;
			fallSound = null;
			return this;
		}

		/**
		 * For blocks that don't make a sound while they are mined.
		 */
		protected CustomSound withSilentMining() {
			hitSound = SILENT;
			return this;
		}

	}
}