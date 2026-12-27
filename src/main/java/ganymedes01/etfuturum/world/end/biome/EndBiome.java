package ganymedes01.etfuturum.world.end.biome;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.util.List;
import java.util.Random;

/**
 * A biome of the outer islands. They only differ in what generates there, the biome of the main island is that of vanilla.
 */
public final class EndBiome extends BiomeGenBase {

	/**
	 * How it is called in newer versions, like {@code end_highlands}
	 */
	public final String name;

	EndBiome(int id, String name) {
		super(id);
		this.name = name;
		setDisableRain();
		setTemperatureRainfall(0.5F, 0.5F);
		setColor(0x8080FF);
		topBlock = fillerBlock = Blocks.end_stone;
		field_150604_aj/*topBlockMetadata*/ = field_76754_C/*fillerBlockMetadata*/ = 0;
		for (EnumCreatureType type : EnumCreatureType.values()) {
			List<SpawnListEntry> spawns = getSpawns(type);
			if (spawns != null) { //Types that other mods add have none
				spawns.clear(); //Filled by copySpawns
			}
		}
		BiomeDictionary.registerBiomeType(this, BiomeDictionary.Type.END);
	}

	/**
	 * The outer islands always had the biome of vanilla, so they keep exactly its mobs: those that mods add only to it, and none of those that they add to
	 * every other biome, like the androids of Matter Overdrive.
	 */
	void copySpawns(BiomeGenBase from) {
		for (EnumCreatureType type : EnumCreatureType.values()) {
			List<SpawnListEntry> spawns = getSpawns(type);
			@SuppressWarnings("unchecked") List<SpawnListEntry> others = from.getSpawnableList(type);
			if (spawns == null || others == null) {
				continue;
			}
			spawns.clear();
			for (SpawnListEntry other : others) {
				spawns.add(new SpawnListEntry(other.entityClass, other.itemWeight, other.minGroupCount, other.maxGroupCount));
			}
		}
	}

	@SuppressWarnings("unchecked")
	private List<SpawnListEntry> getSpawns(EnumCreatureType type) {
		return getSpawnableList(type);
	}

	/**
	 * What decorates it is up to the mod that generates the End. Vanilla would add plants of the Overworld.
	 */
	@Override
	public void decorate(World world, Random rand, int x, int z) {
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getSkyColorByTemp(float temperature) {
		return 0;
	}
}
