package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ChunkCoordinates;

import java.util.List;

/**
 * Ways through a village, for those who open doors and swim: further than what a mob of this version sees.
 */
public final class VillagerWays {

	private static final int RANGE = 48;

	private VillagerWays() {
	}

	/**
	 * @param reach How many blocks from the target are close enough, counted along the axes
	 * @return null if there is nowhere to go
	 */
	public static WalkingPathFinder.Result find(EntityLiving entity, List<ChunkCoordinates> targets, int reach) {
		return WalkingPathFinder.find(entity, targets, reach, RANGE, true, true, true);
	}

	/**
	 * To one place. If it is in the air it leads to the ground below, and if it is a block, on top of it.
	 */
	public static WalkingPathFinder.Result find(EntityLiving entity, ChunkCoordinates target) {
		return WalkingPathFinder.find(entity, target, RANGE, true, true, true);
	}
}
