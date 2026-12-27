package ganymedes01.etfuturum.world.overworld.biome;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.NoiseGeneratorPerlin;

import java.util.Random;

/**
 * A biome of the Overworld that 1.7.10 doesn't have. They are all of this class, what makes them different is in {@link OverworldBiomeManager}.
 */
public final class OverworldBiome extends BiomeGenBase {

	/**
	 * The color of fog in almost all biomes.
	 */
	public static final int DEFAULT_FOG_COLOR = 0xC0D8FF;

	private static final int UNSET = -1;
	private static final int SEA_LEVEL = 63;
	/**
	 * Below it the height does not make it colder. Lower in 1.7.10.
	 */
	private static final int SNOW_LEVEL = SEA_LEVEL + 17;
	private static final float SWAMP_GRASS_THRESHOLD = -0.1F;
	private static final float WARM_PATCH_TEMPERATURE = 0.2F;
	private static final NoiseGeneratorPerlin ICE_PATCH_NOISE = new NoiseGeneratorPerlin(new Random(3456), 3);

	/**
	 * How it is called in newer versions, like {@code cherry_grove}
	 */
	public final String name;

	/**
	 * The biome of 1.7.10 that is the most similar. Mobs of other mods that live there also live here.
	 */
	private BiomeGenBase relative = plains;
	private Climate animalClimate = Climate.TEMPERATE;
	private Climate frogClimate = Climate.TEMPERATE;
	private int skyColor = UNSET;
	private int fogColor = DEFAULT_FOG_COLOR;
	private int grassColor = UNSET;
	private int foliageColor = UNSET;
	private int dryFoliageColor = UNSET;
	private boolean swampGrass;
	private boolean icePatches;

	OverworldBiome(int id, String name) {
		super(id);
		this.name = name;
		field_76754_C/*fillerBlockMetadata*/ = 0;
	}

	OverworldBiome setClimate(float temperature, float rainfall) {
		setTemperatureRainfall(temperature, rainfall);
		return this;
	}

	OverworldBiome setLand(float height, float variation) {
		setHeight(new Height(height, variation));
		return this;
	}

	OverworldBiome setOcean(boolean deep) {
		setHeight(deep ? height_DeepOceans : height_Oceans);
		spawnableCreatureList.clear();
		return this;
	}

	OverworldBiome setGround(Block top, Block filler) {
		topBlock = top;
		fillerBlock = filler;
		return this;
	}

	OverworldBiome setRelative(BiomeGenBase relative) {
		this.relative = relative;
		return this;
	}

	OverworldBiome setAnimals(Climate animals, Climate frogs) {
		animalClimate = animals;
		frogClimate = frogs;
		return this;
	}

	OverworldBiome setSkyColor(int color) {
		skyColor = color;
		return this;
	}

	OverworldBiome setFogColor(int color) {
		fogColor = color;
		return this;
	}

	OverworldBiome setPlantColors(int grass, int foliage) {
		grassColor = grass;
		foliageColor = foliage;
		return this;
	}

	OverworldBiome setDryFoliageColor(int color) {
		dryFoliageColor = color;
		return this;
	}

	/**
	 * The grass has two colors, like in swamps.
	 */
	OverworldBiome setSwampGrass(int foliage) {
		swampGrass = true;
		foliageColor = foliage;
		waterColorMultiplier = swampland.waterColorMultiplier;
		return this;
	}

	/**
	 * There are places that are a bit warmer or colder than the others.
	 */
	OverworldBiome setIcePatches() {
		icePatches = true;
		return this;
	}

	OverworldBiome setSnowy() {
		setEnableSnow();
		return this;
	}

	OverworldBiome setFlowers(Block... blocks) {
		flowers.clear();
		for (Block block : blocks) {
			addFlower(block, 0, 1);
		}
		return this;
	}

	public BiomeGenBase getRelative() {
		return relative;
	}

	/**
	 * @return Which variant of cows, pigs and chickens lives there. That is not always what the temperature says.
	 */
	public Climate getAnimalClimate() {
		return animalClimate;
	}

	public Climate getFrogClimate() {
		return frogClimate;
	}

	public int getFogColor() {
		return fogColor;
	}

	public boolean hasDryFoliageColor() {
		return dryFoliageColor != UNSET;
	}

	public int getDryFoliageColor() {
		return dryFoliageColor;
	}

	/**
	 * It gets colder from another height on than in the biomes of 1.7.10, and more slowly, so that the snow begins where it does in newer versions.
	 */
	public float getTemperatureAt(int x, int y, int z) {
		float base = icePatches && isWarmPatch(x, z) ? WARM_PATCH_TEMPERATURE : temperature;
		if (y <= SNOW_LEVEL) {
			return base;
		}
		float variation = (float) temperatureNoise.func_151601_a(x / 8D, z / 8D) * 8;
		return base - (variation + y - SNOW_LEVEL) * 0.05F / 40;
	}

	private static boolean isWarmPatch(int x, int z) {
		double large = ICE_PATCH_NOISE.func_151601_a(x * 0.05D, z * 0.05D);
		double edge = plantNoise.func_151601_a(x * 0.2D, z * 0.2D);
		return large + edge < 0.3D && plantNoise.func_151601_a(x * 0.09D, z * 0.09D) < 0.8D;
	}

	/**
	 * What grows there is up to the mod that generates the terrain. Vanilla would add its own trees.
	 */
	@Override
	public void decorate(World world, Random rand, int x, int z) {
	}

	/**
	 * Vanilla only compares the classes.
	 */
	@Override
	public boolean isEqualTo(BiomeGenBase biome) {
		return biome == this;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSkyColorByTemp(float temperature) {
		return skyColor == UNSET ? super.getSkyColorByTemp(temperature) : skyColor;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBiomeGrassColor(int x, int y, int z) {
		int color;
		if (swampGrass) {
			color = plantNoise.func_151601_a(x * 0.0225D, z * 0.0225D) < SWAMP_GRASS_THRESHOLD ? 0x4C763C : 0x6A7039;
		} else if (grassColor != UNSET) {
			color = grassColor;
		} else {
			color = ColorizerGrass.getGrassColor(MathHelper.clamp_float(temperature, 0, 1), MathHelper.clamp_float(rainfall, 0, 1));
		}
		return getModdedBiomeGrassColor(color);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBiomeFoliageColor(int x, int y, int z) {
		return getModdedBiomeFoliageColor(foliageColor != UNSET ? foliageColor
				: ColorizerFoliage.getFoliageColor(MathHelper.clamp_float(temperature, 0, 1), MathHelper.clamp_float(rainfall, 0, 1)));
	}

	public enum Climate {
		COLD,
		TEMPERATE,
		WARM
	}
}
