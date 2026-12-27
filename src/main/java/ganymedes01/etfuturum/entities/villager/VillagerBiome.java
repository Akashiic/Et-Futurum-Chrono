package ganymedes01.etfuturum.entities.villager;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;

/**
 * Where a villager comes from, which decides its clothes and some of its trades.
 */
public final class VillagerBiome {

	public static final String DEFAULT = "plains";

	private VillagerBiome() {
	}

	/**
	 * @return null as long as the place is not loaded
	 */
	public static String get(Entity villager) {
		int x = MathHelper.floor_double(villager.posX);
		int z = MathHelper.floor_double(villager.posZ);
		return villager.worldObj.getChunkFromBlockCoords(x, z).isEmpty() ? null : get(villager.worldObj.getBiomeGenForCoords(x, z));
	}

	private static String get(BiomeGenBase biome) {
		if (is(biome, Type.SNOWY)) {
			return "snow";
		} else if (is(biome, Type.JUNGLE)) {
			return "jungle";
		} else if (is(biome, Type.SAVANNA)) {
			return "savanna";
		} else if (is(biome, Type.SWAMP)) {
			return "swamp";
		} else if (is(biome, Type.MESA) || is(biome, Type.SANDY) && !is(biome, Type.BEACH)) {
			return "desert";
		} else if (is(biome, Type.CONIFEROUS) || is(biome, Type.MOUNTAIN) && !(biome instanceof OverworldBiome)) {
			return "taiga";
		}
		return DEFAULT;
	}

	private static boolean is(BiomeGenBase biome, Type type) {
		return BiomeDictionary.isBiomeOfType(biome, type);
	}
}
