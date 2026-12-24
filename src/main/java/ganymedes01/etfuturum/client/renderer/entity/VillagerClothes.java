package ganymedes01.etfuturum.client.renderer.entity;

import com.google.common.collect.ImmutableSet;
import ganymedes01.etfuturum.entities.EntityZombieVillager;
import ganymedes01.etfuturum.entities.villager.VillagerBiome;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * What villagers wear, which depends on the biome they come from and, for adults, on their job.
 */
final class VillagerClothes {

	/** Professions of this version, as the job that they look like if the server doesn't tell. */
	private static final VillagerJob[] PROFESSIONS = {VillagerJob.FARMER, VillagerJob.LIBRARIAN, VillagerJob.CLERIC, VillagerJob.ARMORER, VillagerJob.BUTCHER};
	/** These cover the whole head. */
	private static final Set<VillagerJob> HATS = ImmutableSet.of(VillagerJob.FARMER, VillagerJob.FISHERMAN, VillagerJob.FLETCHER, VillagerJob.LIBRARIAN, VillagerJob.SHEPHERD);
	/** Leaves the hats of biomes that don't cover the whole head. */
	private static final VillagerJob HEADBAND = VillagerJob.BUTCHER;
	private static final Set<String> BIOME_HATS = ImmutableSet.of("desert", "snow");
	private static final String[] BADGES = {"stone", "iron", "gold", "emerald", "diamond"};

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
	 * @param profession Only if the server doesn't tell what job it is. Those that this version doesn't know have none.
	 */
	ResourceLocation getTexture(Entity villager, int profession) {
		VillagerJob job = null;
		int level = 1;
		if (villager instanceof EntityZombieVillager zombie) {
			job = zombie.getJob();
			level = zombie.getLevel();
		} else {
			VillagerData data = VillagerData.get(villager);
			if (data != null && data.hasLook()) {
				job = data.getJob();
				level = data.getLevel();
			}
		}
		if (job == null) {
			job = profession >= 0 && profession < PROFESSIONS.length ? PROFESSIONS[profession] : VillagerJob.NITWIT;
		}
		return getTexture(getType(villager), job, BADGES[Math.max(Math.min(level, BADGES.length), 1) - 1]);
	}

	private ResourceLocation getTexture(String type, VillagerJob job, String badge) {
		return LayeredTextures.create(name + "_" + type + "+" + job.getName() + (job.isEmployed() ? "+" + badge : ""), () -> createTexture(type, job, badge));
	}

	private VillagerTexture createTexture(String type, VillagerJob job, String badge) {
		String clothes = name + "_" + type;
		if (job == VillagerJob.NONE) {
			return new VillagerTexture(name, clothes, false);
		}
		boolean isHatHidden = HATS.contains(job) || job == HEADBAND && hasBiomeHats && BIOME_HATS.contains(type);
		String jobClothes = name + "_" + job.getName();
		return job.isEmployed() ? new VillagerTexture(name, clothes, isHatHidden, jobClothes, name + "_badge_" + badge)
				: new VillagerTexture(name, clothes, isHatHidden, jobClothes);
	}

	private static String getType(Entity villager) {
		if (villager instanceof EntityZombieVillager zombie && zombie.getBiome() != null) {
			return zombie.getBiome();
		}
		VillagerData data = VillagerData.get(villager);
		if (data != null && data.hasLook()) {
			return data.getBiome();
		}
		String type = KNOWN.get(villager);
		if (type == null) {
			type = VillagerBiome.get(villager);
			if (type == null) {
				return VillagerBiome.DEFAULT;
			}
			KNOWN.put(villager, type);
		}
		return type;
	}
}
