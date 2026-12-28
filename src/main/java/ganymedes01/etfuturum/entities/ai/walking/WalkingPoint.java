package ganymedes01.etfuturum.entities.ai.walking;

import net.minecraft.pathfinding.PathPoint;

/**
 * A point of a way that {@link WalkingPathFinder} found.
 */
public final class WalkingPoint extends PathPoint {

	private final boolean canCutCorner;

	WalkingPoint(int x, int y, int z, GroundType type) {
		super(x, y, z);
		canCutCorner = type != GroundType.FIRE_IN_NEIGHBOR && type != GroundType.DAMAGING_IN_NEIGHBOR && type != GroundType.WALKABLE_DOOR;
	}

	/**
	 * @return If it doesn't have to be reached before going on to the next one
	 */
	public boolean canCutCorner() {
		return canCutCorner;
	}
}
