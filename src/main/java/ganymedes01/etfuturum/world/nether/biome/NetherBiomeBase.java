package ganymedes01.etfuturum.world.nether.biome;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Random;

public class NetherBiomeBase extends BiomeGenBase {

	public int fogSkyColor;

	public NetherBiomeBase(int id) {
		super(id);
		this.setDisableRain();
		this.setTemperatureRainfall(2.0F, 0.0F);

		field_150604_aj/*topBlockMetadata*/ = field_76754_C/*fillerBlockMetadata*/ = 0;

		BiomeDictionary.registerBiomeType(this, BiomeDictionary.Type.NETHER);

		//Filled by NetherSpawnLists
		this.spawnableMonsterList.clear();
		this.spawnableCreatureList.clear();
		this.spawnableWaterCreatureList.clear();
		this.spawnableCaveCreatureList.clear();
	}

	/**
	 * What decorates it is up to the mod that generates the Nether. Vanilla would add plants of the Overworld.
	 */
	@Override
	public void decorate(World world, Random rand, int x, int z) {
	}

	@Override
	public int getSkyColorByTemp(float par1) {
		return this.fogSkyColor;
	}
}
