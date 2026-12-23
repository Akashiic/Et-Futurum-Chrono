package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.Block.SoundType;

import java.util.ArrayList;
import java.util.List;

public class ModSounds {

	private static final List<CustomSound> SOUNDS_REGISTRY = new ArrayList<>();

	public static List<CustomSound> getSounds() {
		return SOUNDS_REGISTRY;
	}

	public static final SoundType soundSlime = new CustomSound("slime_block") {
		@Override
		public SoundType getDisabledSound() {
			return this;
		}
	};
	public static final SoundType soundLantern = new CustomSound("lantern", true).withHitSound("lantern").setDisabledSound(Block.soundTypeMetal);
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
	}.setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCropWarts = new CustomSound("nether_wart") {
		@Override
		public String getStepResourcePath() {
			return Reference.MCAssetVer + ":block.fungus.step";
		}

		@Override
		public String func_150496_b() {
			return Reference.MCAssetVer + ":item." + soundName + ".plant";
		}
	}.setDisabledSound(Block.soundTypeStone);
	public static final SoundType soundCopper = new CustomSound("copper").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundCopperGrate = new CustomSound("copper_grate").setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundCopperBulb = new CustomSound("copper_bulb", true).setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundBerryBush = new CustomSound("sweet_berry_bush", true) {
		@Override
		public String getStepResourcePath() {
			return Block.soundTypeGrass.getStepResourcePath();
		}
	}.setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundDeepslate = new CustomSound("deepslate", true);
	public static final SoundType soundDeepslateBricks = new CustomSound("deepslate_bricks");
	public static final SoundType soundDeepslateTiles = new CustomSound("deepslate_tiles");
	public static final SoundType soundTuff = new CustomSound("tuff");
	public static final SoundType soundPolishedTuff = new CustomSound("polished_tuff");
	public static final SoundType soundTuffBricks = new CustomSound("tuff_bricks");
	public static final SoundType soundSculk = new CustomSound("sculk", true).setDisabledSound(soundSlime);
	public static final SoundType soundSculkCatalyst = new CustomSound("sculk_catalyst", true);
	public static final SoundType soundSculkVein = new CustomSound("sculk_vein", true).setDisabledSound(soundSlime);
	public static final SoundType soundSculkSensor = new CustomSound("sculk_sensor", true);
	public static final SoundType soundSculkShrieker = new CustomSound("sculk_shrieker", true);
	public static final SoundType soundVines = new CustomSound("vine").withHitSound("vine").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCalcite = new CustomSound("calcite", true);
	public static final SoundType soundAmethystBlock = new CustomSound("amethyst_block", true).withHitAndFallSounds();
	public static final SoundType soundAmethystBudSmall = new CustomSound("small_amethyst_bud", true) {
		@Override
		public String getStepResourcePath() {
			return soundAmethystCluster.getStepResourcePath();
		}
	}.withHitSound("amethyst_cluster").withFallSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundAmethystBudMed = new CustomSound("medium_amethyst_bud", true) {
		@Override
		public String getStepResourcePath() {
			return soundAmethystCluster.getStepResourcePath();
		}
	}.withHitSound("amethyst_cluster").withFallSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundAmethystBudLrg = new CustomSound("large_amethyst_bud", true) {
		@Override
		public String getStepResourcePath() {
			return soundAmethystCluster.getStepResourcePath();
		}
	}.withHitSound("amethyst_cluster").withFallSound("amethyst_cluster").setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundAmethystCluster = new CustomSound("amethyst_cluster", true).withHitAndFallSounds().setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundResin = new CustomSound("resin", true).withFallSound("resin");
	public static final SoundType soundResinBricks = new CustomSound("resin_bricks", true).withHitAndFallSounds();
	public static final SoundType soundFroglight = new CustomSound("froglight", true);
	public static final SoundType soundSulfur = modern("sulfur", Block.soundTypeStone).withHitAndFallSounds();
	public static final SoundType soundCinnabar = modern("cinnabar", Block.soundTypeStone).withHitAndFallSounds();
	public static final SoundType soundPackedIce = modern("packed_ice", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundChiseledSoulshale = modern("chiseled_soulshale", Block.soundTypeStone).withHitSound("chiseled_soulshale");
	public static final SoundType soundPoplarLeaves = modern("poplar_leaves", Block.soundTypeGrass);
	public static final SoundType soundLodestone = new CustomSound("lodestone", true);
	public static final SoundType soundDripstoneBlock = new CustomSound("dripstone_block");
	public static final SoundType soundPointedDripstone = new CustomSound("pointed_dripstone");
	public static final SoundType soundWetGrass = new CustomSound("wet_grass", true).setDisabledSound(Block.soundTypeGrass);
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
	public static final SoundType soundWeepingVines = new CustomSound("weeping_vines").withHitAndFallSounds().setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundStem = new CustomSound("stem").setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundFungus = new CustomSound("fungus").setDisabledSound(Block.soundTypeGrass);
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
			return Block.soundTypeGrass.getStepResourcePath();
		}
	}.withHitSound("bamboo_sapling").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundCactusFlower = withGrassSteps(Reference.MCAssetVer, "cactus_flower").setDisabledSound(Block.soundTypeCloth);
	public static final SoundType soundRedShrub = withGrassSteps(Reference.MODERN_ASSET_VER, "red_shrub").setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundLeafLitter = new CustomSound("leaf_litter", true).setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundSporeBlossom = new CustomSound("spore_blossom", true).setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundSmallDripleaf = new CustomSound("small_dripleaf", true).setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundBigDripleaf = new CustomSound("big_dripleaf", true).setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundShelfMushroom = modern("shelf_mushroom", Block.soundTypeGrass).withFallSound("shelf_mushroom");
	public static final SoundType soundSulfurSpike = modern("sulfur_spike", Block.soundTypeStone).withHitAndFallSounds();
	public static final SoundType soundPotentSulfur = modern("potent_sulfur", Block.soundTypeStone).withHitAndFallSounds();
	public static final SoundType soundIcicle = modern("icicle", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundIceCrystal = modern("ice_crystal", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundBrittleIce = modern("brittle_ice", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundCandle = new CustomSound("candle", true).setDisabledSound(Block.soundTypeCloth);
	public static final SoundType soundHangingSign = new CustomSound("hanging_sign", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundNetherWoodHangingSign = new CustomSound("nether_wood_hanging_sign", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundCherryWoodHangingSign = new CustomSound("cherry_wood_hanging_sign", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundBambooWoodHangingSign = new CustomSound("bamboo_wood_hanging_sign", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundShelf = new CustomSound("shelf", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundChiseledBookshelf = new CustomSound("chiseled_bookshelf", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundDecoratedPot = new CustomSound("decorated_pot", true).setDisabledSound(Block.soundTypeGlass);
	public static final SoundType soundHeavyCore = new CustomSound("heavy_core", true).setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundPowderSnow = new CustomSound("powder_snow", true).setDisabledSound(Block.soundTypeSnow);
	public static final SoundType soundScaffolding = new CustomSound("scaffolding", true).setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundCopperGolemStatue = new CustomSound("copper_golem_statue", true).setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundFrogspawn = new CustomSound("frogspawn", true).setDisabledSound(Block.soundTypeGrass);
	public static final SoundType soundDriedGhast = new CustomSound("dried_ghast", true).setDisabledSound(Block.soundTypeStone);
	public static final SoundType soundSuspiciousSand = new CustomSound("suspicious_sand", true).setDisabledSound(Block.soundTypeSand);
	public static final SoundType soundSuspiciousGravel = new CustomSound("suspicious_gravel", true).setDisabledSound(Block.soundTypeGravel);
	public static final SoundType soundCreakingHeart = new CustomSound("creaking_heart", true).withHitAndFallSounds().setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundTrialSpawner = new CustomSound("trial_spawner", true).setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundVault = new CustomSound("vault", true).setDisabledSound(Block.soundTypeMetal);
	public static final SoundType soundStrawBed = modern("straw_bed", Block.soundTypeGrass).withHitAndFallSounds();
	public static final SoundType soundCobweb = modern("cobweb", Block.soundTypeStone);
	public static final SoundType soundIron = modern("iron", Block.soundTypeMetal);
	public static final SoundType soundSpawner = modern("spawner", Block.soundTypeMetal);
	public static final SoundType soundIce = modern("ice", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundBlueIce = modern("blue_ice", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundFrostedIce = modern("frosted_ice", Block.soundTypeGlass).withHitAndFallSounds();
	public static final SoundType soundNetherGoldOre = modern("nether_gold_ore", Block.soundTypeStone);
	public static final SoundType soundPolishedDeepslate = modern("polished_deepslate", Block.soundTypeStone);
	public static final SoundType soundFloweringAzalea = modern("flowering_azalea", Block.soundTypeGrass);
	public static final SoundType soundCaveVines = modern("cave_vines", Block.soundTypeGrass);
	public static final SoundType soundLilyPad = new CustomSound("big_dripleaf", true) {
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
	}.setDisabledSound(Block.soundTypeWood);
	public static final SoundType soundGlowLichen = new CustomSound("vine") {
		@Override
		public String getBreakSound() {
			return Block.soundTypeGrass.getBreakSound();
		}
	}.setDisabledSound(Block.soundTypeGrass);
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
	}.setDisabledSound(Block.soundTypeWood);

	/**
	 * For plants that only have sounds for breaking and placing them.
	 */
	private static CustomSound withGrassSteps(String assetVer, String name) {
		return new CustomSound(assetVer, name, 1, 1, true) {
			@Override
			public String getStepResourcePath() {
				return Block.soundTypeGrass.getStepResourcePath();
			}
		};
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
		return new CustomSound(Reference.MODERN_ASSET_VER, name, 1, 1, true).setDisabledSound(disabledSound);
	}

	public static class CustomSound extends SoundType {

		private final String assetVer;
		private final boolean placeSound;
		private SoundType disabledSound;
		private String hitSound;
		private String fallSound;

		public CustomSound(String name, boolean placeSound) {
			this(name, 1, 1, placeSound);
		}

		public CustomSound(String name, float volume, float pitch, boolean placeSound) {
			this(Reference.MCAssetVer, name, volume, pitch, placeSound);
		}

		/**
		 * @param assetVer {@link Reference#MCAssetVer} or {@link Reference#MODERN_ASSET_VER}
		 */
		public CustomSound(String assetVer, String name, float volume, float pitch, boolean placeSound) {
			super(name, volume, pitch);
			this.assetVer = assetVer;
			this.placeSound = placeSound;
			SOUNDS_REGISTRY.add(this);
			disabledSound = Block.soundTypeStone;
		}

		public CustomSound(String name, float volume, float pitch) {
			this(name, volume, pitch, false);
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
			return placeSound ? assetVer + ":block." + soundName + ".place" : this.getBreakSound();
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

		protected CustomSound withHitAndFallSounds() {
			return withHitSound(soundName).withFallSound(soundName);
		}
	}
}