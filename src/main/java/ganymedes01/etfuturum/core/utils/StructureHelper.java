package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.mixins.early.structures.MapGenBaseAccessor;
import net.minecraft.world.gen.structure.MapGenStructure;

public final class StructureHelper {

	private StructureHelper() {
	}

	/**
	 * Like {@link MapGenStructure#hasStructureAt}, which crashes if the generator of the world hasn't used the structure yet.
	 *
	 * @param structure Can be null
	 */
	public static boolean hasStructureAt(MapGenStructure structure, int x, int y, int z) {
		return structure != null && ((MapGenBaseAccessor) structure).etfuturum$getWorld() != null && structure.hasStructureAt(x, y, z);
	}
}
