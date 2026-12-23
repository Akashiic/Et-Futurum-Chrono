package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

/**
 * For copper blocks that need their metadata for something else, so each oxidation stage has its own ID.
 */
public interface IDegradableStages extends IDegradable {

	String[] STAGE_PREFIXES = {"", "exposed_", "weathered_", "oxidized_"};

	/**
	 * @return The 4 stages, followed by their waxed versions
	 */
	ModBlocks[] getStages();

	/**
	 * @return Index of this block in {@link #getStages()}
	 */
	int getStage();

	static String getName(int stage, String name) {
		return (stage > 3 ? "waxed_" : "") + getTextureName(stage, name);
	}

	/**
	 * Waxed blocks look the same as the ones that aren't.
	 */
	static String getTextureName(int stage, String name) {
		return STAGE_PREFIXES[stage % 4] + name;
	}

	static boolean canDegrade(int stage) {
		return stage < 3;
	}

	@Override
	default int getCopperMeta(int meta) {
		return getStage() + (getStage() > 3 ? 4 : 0);
	}

	@Override
	default int getFinalCopperMeta(IBlockAccess world, int x, int y, int z, int meta, int worldMeta) {
		return worldMeta;
	}

	@Override
	default Block getCopperBlockFromMeta(int meta) {
		return getStages()[meta - (meta > 7 ? 4 : 0)].get();
	}
}
