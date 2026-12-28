package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatWater;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.world.World;

/**
 * Finds paths that go up and down in water, and also over land or through the air if the mob can walk or fly.
 */
public class AquaticPathFinder extends PathFinder {

	private static final int NORMAL_VISITED_POINTS = 512;
	private static final int MAX_FALL = 3;
	private static final int[][] SIDES = {{0, 1}, {-1, 0}, {1, 0}, {0, -1}};
	private static final int[][] CORNERS = {{0, 1}, {0, 2}, {3, 1}, {3, 2}};

	private final World world;
	private final int minY;
	private final boolean canWalk;
	private final boolean canFly;
	private final boolean avoidsWater;
	private int maxVisitedPoints = NORMAL_VISITED_POINTS;
	private int visitedPoints;

	public AquaticPathFinder(World world, AquaticPathNavigator.Movement movement) {
		super(world, false, false, false, false);
		this.world = world;
		minY = CompatBelowCore.getMinY(world);
		canWalk = movement == AquaticPathNavigator.Movement.WALK;
		avoidsWater = movement == AquaticPathNavigator.Movement.FLY_DRY;
		canFly = avoidsWater || movement == AquaticPathNavigator.Movement.FLY;
	}

	public void setMaxVisitedPoints(int points) {
		maxVisitedPoints = points;
	}

	@Override
	public PathEntity createEntityPathTo(Entity entity, double x, double y, double z, float maxDistance) {
		visitedPoints = 0;
		return super.createEntityPathTo(entity, x, y, z, maxDistance);
	}

	@Override
	protected int findPathOptions(Entity entity, PathPoint point, PathPoint size, PathPoint target, float maxDistance) {
		if (++visitedPoints > maxVisitedPoints) {
			return 0;
		}
		int count = 0;
		int x = point.xCoord;
		int y = point.yCoord;
		int z = point.zCoord;
		boolean[] openSides = new boolean[SIDES.length];
		boolean canStepUp = canWalk && getSpace(x, y + 1, z, size) != Space.BLOCKED;
		for (int i = 0; i < SIDES.length; i++) {
			PathPoint next = getSidePoint(x + SIDES[i][0], y, z + SIDES[i][1], size, canStepUp);
			openSides[i] = next != null && next.yCoord == y;
			count = add(next, target, maxDistance, count);
		}
		for (int[] corner : CORNERS) {
			if (openSides[corner[0]] && openSides[corner[1]]) {
				count = add(getSidePoint(x + SIDES[corner[1]][0], y, z + SIDES[corner[0]][1], size, false), target, maxDistance, count);
			}
		}
		for (int offset = -1; offset <= 1; offset += 2) {
			if (getSpace(x, y + offset, z, size) == Space.OPEN || offset == 1 && canWalk && isAtSurface(x, y + 1, z, size)) {
				count = add(openPoint(x, y + offset, z), target, maxDistance, count);
			}
		}
		return count;
	}

	/**
	 * Tall mobs have to stick out of the water to climb a shore.
	 */
	private boolean isAtSurface(int x, int y, int z, PathPoint size) {
		return size.yCoord > 1 && CompatWater.isWater(world, x, y, z) && getSpace(x, y, z, size) == Space.AIR;
	}

	private int add(PathPoint point, PathPoint target, float maxDistance, int count) {
		if (point != null && !point.isFirst && point.distanceTo(target) < maxDistance) {
			pathOptions[count++] = point;
		}
		return count;
	}

	private PathPoint getSidePoint(int x, int y, int z, PathPoint size, boolean canStepUp) {
		Space space = getSpace(x, y, z, size);
		if (space == Space.OPEN) {
			return openPoint(x, y, z);
		}
		if (!canWalk) {
			return null;
		}
		if (space == Space.BLOCKED) {
			if (canStepUp && (getSpace(x, y + 1, z, size) == Space.OPEN || getSpace(x, y + 1, z, size) == Space.AIR && canStandOn(x, y, z, size))) {
				return openPoint(x, y + 1, z);
			}
			return null;
		}
		for (int fall = 0; fall <= MAX_FALL && y - fall > minY; fall++) {
			if (canStandOn(x, y - fall - 1, z, size)) {
				return openPoint(x, y - fall, z);
			}
			space = getSpace(x, y - fall - 1, z, size);
			if (space != Space.AIR) {
				return space == Space.OPEN ? openPoint(x, y - fall - 1, z) : null;
			}
		}
		return null;
	}

	private boolean canStandOn(int x, int y, int z, PathPoint size) {
		for (int i = x; i < x + size.xCoord; i++) {
			for (int j = z; j < z + size.zCoord; j++) {
				Block block = world.getBlock(i, y, j);
				if (!block.getBlocksMovement(world, i, y, j) && block.getCollisionBoundingBoxFromPool(world, i, y, j) != null && !isHarmful(block)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * @return What the mob would be in, it is only open if the whole mob fits in
	 */
	private Space getSpace(int x, int y, int z, PathPoint size) {
		Space space = Space.OPEN;
		for (int i = x; i < x + size.xCoord; i++) {
			for (int k = z; k < z + size.zCoord; k++) {
				if (!world.blockExists(i, y, k)) {
					return Space.BLOCKED;
				}
				for (int j = y; j < y + size.yCoord; j++) {
					Block block = world.getBlock(i, j, k);
					if (block.getMaterial() == Material.air) {
						if (!canFly) {
							space = Space.AIR;
						}
					} else if (isHarmful(block) || avoidsWater && block.getMaterial() == Material.water || !block.getBlocksMovement(world, i, j, k)) {
						return Space.BLOCKED;
					} else if (!canFly && !CompatWater.isWater(world, i, j, k)) {
						space = Space.AIR;
					}
				}
			}
		}
		return space;
	}

	private static boolean isHarmful(Block block) {
		Material material = block.getMaterial();
		return material == Material.lava || material == Material.fire || material == Material.cactus;
	}

	private enum Space {
		/** The mob can go up and down in it. */
		OPEN,
		/** The mob falls in it. */
		AIR,
		BLOCKED
	}
}
