package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * The jobs of newer versions. Each belongs to one of the five professions of this version, which is what other mods see.
 */
public enum VillagerJob {

	NONE(0),
	NITWIT(0),
	FARMER(0, ModBlocks.COMPOSTER),
	FISHERMAN(0, ModBlocks.BARREL),
	SHEPHERD(0, ModBlocks.LOOM),
	FLETCHER(0, ModBlocks.FLETCHING_TABLE),
	LIBRARIAN(1, ModBlocks.LECTERN),
	CARTOGRAPHER(1, ModBlocks.CARTOGRAPHY_TABLE),
	CLERIC(2, ModBlocks.BREWING_STAND),
	ARMORER(3, ModBlocks.BLAST_FURNACE, ModBlocks.LIT_BLAST_FURNACE),
	WEAPONSMITH(3, ModBlocks.GRINDSTONE),
	TOOLSMITH(3, ModBlocks.SMITHING_TABLE),
	MASON(3, ModBlocks.STONECUTTER),
	BUTCHER(4, ModBlocks.SMOKER, ModBlocks.LIT_SMOKER),
	LEATHERWORKER(4, ModBlocks.LAVA_CAULDRON, ModBlocks.POWDER_SNOW_CAULDRON, ModBlocks.POTION_CAULDRON);

	/** The professions from here on belong to other mods, which decide what those villagers do. */
	public static final int PROFESSIONS = 5;

	private static final VillagerJob[] VALUES = values();
	private static final Map<Block, VillagerJob> BY_BLOCK = new IdentityHashMap<>();

	private final int profession;
	private final ModBlocks[] workBlocks;
	private final String name = name().toLowerCase(Locale.ENGLISH);

	VillagerJob(int profession, ModBlocks... workBlocks) {
		this.profession = profession;
		this.workBlocks = workBlocks;
	}

	/**
	 * Once all blocks exist.
	 */
	public static void init() {
		for (VillagerJob job : VALUES) {
			for (ModBlocks block : job.workBlocks) {
				if (block.isEnabled()) {
					BY_BLOCK.put(block.get(), job);
				}
			}
		}
		BY_BLOCK.put(Blocks.brewing_stand, CLERIC);
		BY_BLOCK.put(Blocks.cauldron, LEATHERWORKER);
	}

	/**
	 * @return Who works at the block, or null
	 */
	public static VillagerJob byBlock(Block block) {
		return BY_BLOCK.get(block);
	}

	/**
	 * @return null if there is none
	 */
	public static VillagerJob byName(String name) {
		for (VillagerJob job : VALUES) {
			if (job.name.equals(name)) {
				return job;
			}
		}
		return null;
	}

	public static VillagerJob byId(int id) {
		return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
	}

	/**
	 * @return One of the jobs that a profession of this version stands for
	 */
	public static VillagerJob choose(int profession, Random random) {
		List<VillagerJob> jobs = new ArrayList<>();
		for (VillagerJob job : VALUES) {
			if (job.isEmployed() && job.profession == profession) {
				jobs.add(job);
			}
		}
		return jobs.isEmpty() ? NONE : jobs.get(random.nextInt(jobs.size()));
	}

	public int getProfession() {
		return profession;
	}

	public boolean isEmployed() {
		return this != NONE && this != NITWIT;
	}

	/**
	 * @return As in the names of files, sounds and saved data
	 */
	public String getName() {
		return name;
	}
}
