package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * What small villagers wear, which depends on the biome where the player saw them first.
 */
final class VillagerClothes {

	private static final String DEFAULT = "plains";

	private final String name;
	private final Map<Entity, String> known = new WeakHashMap<>();

	VillagerClothes(String name) {
		this.name = name;
	}

	ResourceLocation getTexture(Entity villager) {
		String type = known.get(villager);
		if (type == null) {
			World world = villager.worldObj;
			int x = MathHelper.floor_double(villager.posX);
			int z = MathHelper.floor_double(villager.posZ);
			if (world.getChunkFromBlockCoords(x, z).isEmpty()) {
				type = DEFAULT;
			} else {
				type = getType(world.getBiomeGenForCoords(x, z));
				known.put(villager, type);
			}
		}
		return LayeredTextures.get(name, name + "_" + type);
	}

	private static String getType(BiomeGenBase biome) {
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
		} else if (is(biome, Type.CONIFEROUS) || is(biome, Type.MOUNTAIN)) {
			return "taiga";
		}
		return DEFAULT;
	}

	private static boolean is(BiomeGenBase biome, Type type) {
		return BiomeDictionary.isBiomeOfType(biome, type);
	}
}
