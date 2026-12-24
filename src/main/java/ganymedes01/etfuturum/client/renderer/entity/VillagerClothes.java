package ganymedes01.etfuturum.client.renderer.entity;

import com.google.common.collect.ImmutableSet;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * What villagers wear, which depends on the biome where the player saw them first and, for adults, on their profession.
 */
final class VillagerClothes {

	/** Professions of this version, as the one that newer versions turn them into. The last one is for those without a job. */
	private static final String[] PROFESSIONS = {"farmer", "librarian", "cleric", "armorer", "butcher", "nitwit"};
	private static final int NITWIT = PROFESSIONS.length - 1;
	/** These cover the whole head. */
	private static final Set<String> HATS = ImmutableSet.of("farmer", "librarian");
	/** Leaves the hats of biomes that don't cover the whole head. */
	private static final String HEADBAND = "butcher";
	private static final Set<String> BIOME_HATS = ImmutableSet.of("desert", "snow");

	/** Trades have no levels here, so this is always the badge of the first one. */
	private static final String BADGE = "stone";
	private static final String DEFAULT = "plains";

	private static final Map<Entity, String> KNOWN = new WeakHashMap<>();

	private final String name;
	private final boolean hasBiomeHats;

	/**
	 * @param hasBiomeHats If some biomes have hats that cover the whole head
	 */
	VillagerClothes(String name, boolean hasBiomeHats) {
		this.name = name;
		this.hasBiomeHats = hasBiomeHats;
	}

	/**
	 * For small ones, which have no profession yet.
	 */
	ResourceLocation getTexture(Entity villager) {
		return LayeredTextures.get(name, name + "_" + getType(villager));
	}

	/**
	 * @param profession Those that this version doesn't know have no job
	 */
	ResourceLocation getTexture(Entity villager, int profession) {
		String job = PROFESSIONS[profession >= 0 && profession < NITWIT ? profession : NITWIT];
		String type = getType(villager);
		return LayeredTextures.create(name + "_" + type + "+" + job, () -> createTexture(type, job));
	}

	private VillagerTexture createTexture(String type, String job) {
		boolean isHatHidden = HATS.contains(job) || HEADBAND.equals(job) && hasBiomeHats && BIOME_HATS.contains(type);
		String clothes = name + "_" + type;
		String jobClothes = name + "_" + job;
		return job.equals(PROFESSIONS[NITWIT]) ? new VillagerTexture(name, clothes, isHatHidden, jobClothes)
				: new VillagerTexture(name, clothes, isHatHidden, jobClothes, name + "_badge_" + BADGE);
	}

	private static String getType(Entity villager) {
		String type = KNOWN.get(villager);
		if (type == null) {
			World world = villager.worldObj;
			int x = MathHelper.floor_double(villager.posX);
			int z = MathHelper.floor_double(villager.posZ);
			if (world.getChunkFromBlockCoords(x, z).isEmpty()) {
				type = DEFAULT;
			} else {
				type = getType(world.getBiomeGenForCoords(x, z));
				KNOWN.put(villager, type);
			}
		}
		return type;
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
