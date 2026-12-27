package ganymedes01.etfuturum.ducks;

import ganymedes01.etfuturum.world.map.MapMark;
import ganymedes01.etfuturum.world.map.MapTarget;
import net.minecraft.world.storage.MapData;

import java.util.List;

/**
 * A map that can lead to a structure.
 */
public interface IExplorationMap {

	/**
	 * Only on the server. The map also shows players from anywhere then.
	 */
	void etfuturum$addTarget(MapTarget target, int x, int z);

	void etfuturum$copyTargets(MapData from);

	/**
	 * Only on the client.
	 */
	List<MapMark> etfuturum$getMarks();
}
