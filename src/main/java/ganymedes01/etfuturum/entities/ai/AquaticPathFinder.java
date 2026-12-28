package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.entities.EntityFrog;
import ganymedes01.etfuturum.entities.EntityTurtle;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Finds paths that go up and down in water, and also over land or through the air if the mob can walk or fly.
 */
public class AquaticPathFinder extends PathFinder {

	private static final int NORMAL_VISITED_POINTS = 512;
	private static final int MAX_FALL = 3;
	/** Mobs that also walk take the way through the water if it isn't much longer. */
	private static final int LAND_COST = 6;
	private static final int WATER_BORDER_COST = 4;
	private static final int DEEP_WATER = 53;
	private static final float GUESS = 1.5F;
	private static final int[][] SIDES = {{0, 1}, {-1, 0}, {1, 0}, {0, -1}};
	private static final int[][] CORNERS = {{0, 1}, {0, 2}, {3, 1}, {3, 2}};

	private final World world;
	private final int minY;
	private final boolean canWalk;
	private final boolean canFly;
	private final boolean avoidsWater;
	private int maxVisitedPoints = NORMAL_VISITED_POINTS;
	private int visitedPoints;
	private final Map<PathPoint, Node> nodes = new HashMap<>();
	private final Map<Long, Space> spaces = new HashMap<>();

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
		if (!canWalk) {
			return super.createEntityPathTo(entity, x, y, z, maxDistance);
		}
		nodes.clear();
		PathPoint size = new PathPoint(MathHelper.floor_float(entity.width + 1), MathHelper.floor_float(entity.height + 1), MathHelper.floor_float(entity.width + 1));
		PathPoint start = getPoint(MathHelper.floor_double(entity.boundingBox.minX), MathHelper.floor_double(entity.boundingBox.minY + 0.5D), MathHelper.floor_double(entity.boundingBox.minZ));
		PathPoint target = getPoint(MathHelper.floor_double(x - entity.width / 2), MathHelper.floor_double(y), MathHelper.floor_double(z - entity.width / 2));
		PathEntity path = findCheapest(entity, start, target, size, maxDistance);
		nodes.clear();
		spaces.clear();
		return path;
	}

	/**
	 * The normal search doesn't know that some blocks are worse than others.
	 */
	private PathEntity findCheapest(Entity entity, PathPoint start, PathPoint target, PathPoint size, float maxDistance) {
		boolean avoidsDepth = entity instanceof EntityFrog || entity instanceof EntityTurtle;
		PriorityQueue<Entry> open = new PriorityQueue<>();
		Node first = nodes.get(start);
		Node best = first;
		first.guess = start.distanceTo(target);
		open.add(new Entry(first, 0));
		while (!open.isEmpty()) {
			Node node = open.poll().node;
			if (node.point.isFirst) {
				continue; //It was added again with a shorter way
			}
			if (node.point.equals(target)) {
				best = node;
				break;
			}
			if (node.guess < best.guess) {
				best = node;
			}
			node.point.isFirst = true;
			int count = findPathOptions(entity, node.point, size, target, maxDistance);
			for (int i = 0; i < count; i++) {
				Node next = nodes.get(pathOptions[i]);
				if (next.cost < 0) {
					next.cost = getCost(next.point, size, avoidsDepth);
					next.guess = next.point.distanceTo(target);
				}
				float distance = node.distance + node.point.distanceTo(next.point) + next.cost;
				if (next.previous == null && next != first || distance < next.distance) {
					next.previous = node;
					next.distance = distance;
					open.add(new Entry(next, distance + next.guess * GUESS));
				}
			}
		}
		return best == first ? null : new PathEntity(best.getWay());
	}

	private float getCost(PathPoint point, PathPoint size, boolean avoidsDepth) {
		int x = point.xCoord;
		int y = point.yCoord;
		int z = point.zCoord;
		if (getSpace(x, y, z, size) != Space.OPEN) {
			return LAND_COST;
		}
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			int blockX = x + side.offsetX;
			int blockY = y + side.offsetY;
			int blockZ = z + side.offsetZ;
			if (!world.getBlock(blockX, blockY, blockZ).getBlocksMovement(world, blockX, blockY, blockZ)) {
				return WATER_BORDER_COST;
			}
		}
		return avoidsDepth && y < DEEP_WATER ? 1 : 0;
	}

	private PathPoint getPoint(int x, int y, int z) {
		if (!canWalk) {
			return openPoint(x, y, z);
		}
		PathPoint point = new PathPoint(x, y, z);
		Node node = nodes.get(point);
		if (node == null) {
			node = new Node(point);
			nodes.put(point, node);
		}
		return node.point;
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
				count = add(getPoint(x, y + offset, z), target, maxDistance, count);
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
			return getPoint(x, y, z);
		}
		if (!canWalk) {
			return null;
		}
		if (space == Space.BLOCKED) {
			if (canStepUp && (getSpace(x, y + 1, z, size) == Space.OPEN || getSpace(x, y + 1, z, size) == Space.AIR && canStandOn(x, y, z, size))) {
				return getPoint(x, y + 1, z);
			}
			return null;
		}
		for (int fall = 0; fall <= MAX_FALL && y - fall > minY; fall++) {
			if (canStandOn(x, y - fall - 1, z, size)) {
				return getPoint(x, y - fall, z);
			}
			space = getSpace(x, y - fall - 1, z, size);
			if (space != Space.AIR) {
				return space == Space.OPEN ? getPoint(x, y - fall - 1, z) : null;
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
		if (!canWalk) {
			return findSpace(x, y, z, size);
		}
		long key = (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
		Space space = spaces.get(key);
		if (space == null) {
			space = findSpace(x, y, z, size);
			spaces.put(key, space);
		}
		return space;
	}

	private Space findSpace(int x, int y, int z, PathPoint size) {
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

	private static class Node {

		private final PathPoint point;
		private Node previous;
		private float cost = -1;
		private float distance;
		private float guess;

		private Node(PathPoint point) {
			this.point = point;
		}

		private PathPoint[] getWay() {
			int length = 0;
			for (Node node = this; node != null; node = node.previous) {
				length++;
			}
			PathPoint[] way = new PathPoint[length];
			for (Node node = this; node != null; node = node.previous) {
				way[--length] = node.point;
			}
			return way;
		}
	}

	/**
	 * A node can be in the queue several times. Only the first one counts.
	 */
	private static class Entry implements Comparable<Entry> {

		private final Node node;
		private final float total;

		private Entry(Node node, float total) {
			this.node = node;
			this.total = total;
		}

		@Override
		public int compareTo(Entry other) {
			return Float.compare(total, other.total);
		}
	}
}
