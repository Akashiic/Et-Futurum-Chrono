package ganymedes01.etfuturum.entities.ai.walking;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.entities.EntityParrot;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.PriorityQueue;

/**
 * The way for mobs that fly. They can go in every direction, but rather not right above the ground.
 */
public class FlyingPathFinder extends PathFinder {

	private static final int NORMAL_VISITED_POINTS = 768;
	private static final float GUESS_WEIGHT = 1.5F;
	private static final int REACH = 1;
	/** 3x3x3 with the node itself in the middle. */
	private static final int NEIGHBORS = 27;
	private static final int CENTER = 13;

	private final World world;
	private final int minY;
	private final float[] costs = new float[GroundType.VALUES.length];
	private final Long2ObjectOpenHashMap<GroundType> blocks = new Long2ObjectOpenHashMap<>();
	private final Long2ObjectOpenHashMap<Node> nodes = new Long2ObjectOpenHashMap<>();
	private final Node[] neighbors = new Node[NEIGHBORS];
	private int maxVisitedPoints = NORMAL_VISITED_POINTS;
	private int width;
	private int height;
	private int homeX;
	private int homeY;
	private int homeZ;

	public FlyingPathFinder(World world, Entity mob) {
		super(world, false, false, false, false);
		this.world = world;
		minY = CompatBelowCore.getMinY(world);
		for (GroundType type : GroundType.VALUES) {
			costs[type.ordinal()] = type.cost;
		}
		if (mob instanceof EntityBee) {
			costs[GroundType.FIRE.ordinal()] = -1;
			costs[GroundType.WATER.ordinal()] = -1;
			costs[GroundType.WATER_BORDER.ordinal()] = 16;
		} else if (mob instanceof EntityParrot) {
			costs[GroundType.FIRE.ordinal()] = -1;
			costs[GroundType.FIRE_IN_NEIGHBOR.ordinal()] = -1;
		}
	}

	public void setMaxVisitedPoints(int points) {
		maxVisitedPoints = points;
	}

	@Override
	public PathEntity createEntityPathTo(Entity entity, double x, double y, double z, float maxDistance) {
		width = MathHelper.floor_float(entity.width + 1);
		height = MathHelper.floor_float(entity.height + 1);
		homeX = MathHelper.floor_double(entity.posX);
		homeY = MathHelper.floor_double(entity.boundingBox.minY);
		homeZ = MathHelper.floor_double(entity.posZ);
		try {
			return search(getStart(entity), MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), maxDistance);
		} finally {
			blocks.clear();
			nodes.clear();
		}
	}

	private Node getStart(Entity entity) {
		int y = MathHelper.floor_double(entity.boundingBox.minY + 0.5D);
		if (entity.isInWater()) {
			y = homeY;
			while (getBlockType(homeX, y, homeZ) == GroundType.WATER) {
				y++;
			}
		}
		Node start = getNode(homeX, y, homeZ);
		if (start.baseCost < 0) {
			// It touches a wall, but one of its corners doesn't
			for (int i = 0; i < 4; i++) {
				Node corner = getNode(MathHelper.floor_double((i & 1) == 0 ? entity.boundingBox.minX : entity.boundingBox.maxX), homeY,
						MathHelper.floor_double((i & 2) == 0 ? entity.boundingBox.minZ : entity.boundingBox.maxZ));
				if (corner.baseCost >= 0) {
					return corner;
				}
			}
		}
		return start;
	}

	private PathEntity search(Node start, int x, int y, int z, float maxDistance) {
		PriorityQueue<Entry> open = new PriorityQueue<>();
		Node best = start;
		start.guess = getDistance(start, x, y, z);
		open.add(new Entry(start, start.guess));
		int visited = 0;
		while (!open.isEmpty() && ++visited < maxVisitedPoints) {
			Node node = open.poll().node;
			if (node.isClosed) {
				// It was added again with a shorter way
				visited--;
				continue;
			}
			node.isClosed = true;
			if (Math.abs(node.x - x) + Math.abs(node.y - y) + Math.abs(node.z - z) <= REACH) {
				best = node;
				break;
			}
			if (getDistance(node, start.x, start.y, start.z) >= maxDistance) {
				continue;
			}
			findNeighbors(node);
			for (int i = 0; i < NEIGHBORS; i++) {
				Node next = neighbors[i];
				if (next == null || next.isClosed || !canGoTo(i)) {
					continue;
				}
				float step = getDistance(node, next.x, next.y, next.z);
				float length = node.length + step;
				float cost = node.cost + step + next.penalty;
				if (length < maxDistance && (next.previous == null && next != start || cost < next.cost)) {
					next.previous = node;
					next.length = length;
					next.cost = cost;
					next.guess = getDistance(next, x, y, z);
					if (next.guess < best.guess) {
						best = next;
					}
					open.add(new Entry(next, cost + next.guess * GUESS_WEIGHT));
				}
			}
		}
		return best == start ? null : best.getPath();
	}

	private void findNeighbors(Node node) {
		for (int i = 0; i < NEIGHBORS; i++) {
			neighbors[i] = null;
			if (i == CENTER) {
				continue;
			}
			Node next = getNode(node.x + i % 3 - 1, node.y + i / 9 - 1, node.z + i / 3 % 3 - 1);
			if (next.baseCost >= 0) {
				next.penalty = Math.max(next.penalty, next.baseCost);
				if (next.type == GroundType.WALKABLE) {
					next.penalty++;
				}
				neighbors[i] = next;
			}
		}
	}

	/**
	 * It can only go diagonally if there is nothing at the sides.
	 */
	private boolean canGoTo(int index) {
		int x = index % 3 - 1;
		int y = index / 9 - 1;
		int z = index / 3 % 3 - 1;
		for (int part = 1; part < 7; part++) {
			int side = CENTER + (part & 1) * x + (part >> 1 & 1) * y * 9 + (part >> 2 & 1) * z * 3;
			if (side != CENTER && neighbors[side] == null) {
				return false;
			}
		}
		return true;
	}

	private static float getDistance(Node node, int x, int y, int z) {
		float i = node.x - x;
		float j = node.y - y;
		float k = node.z - z;
		return MathHelper.sqrt_float(i * i + j * j + k * k);
	}

	private static long getKey(int x, int y, int z) {
		return (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
	}

	private Node getNode(int x, int y, int z) {
		long key = getKey(x, y, z);
		Node node = nodes.get(key);
		if (node == null) {
			GroundType type = getTypeOfMob(x, y, z);
			node = new Node(x, y, z, type, costs[type.ordinal()]);
			nodes.put(key, node);
		}
		return node;
	}

	/**
	 * @return The worst of what the mob would be in
	 */
	private GroundType getTypeOfMob(int x, int y, int z) {
		GroundType worst = null;
		float highest = -1;
		GroundType first = getType(x, y, z);
		for (int i = x; i < x + width; i++) {
			for (int j = y; j < y + height; j++) {
				for (int k = z; k < z + width; k++) {
					GroundType type = getType(i, j, k);
					float cost = costs[type.ordinal()];
					if (cost < 0) {
						return type;
					}
					if (cost > highest || cost == highest && type.compareTo(worst) > 0) {
						highest = cost;
						worst = type;
					}
				}
			}
		}
		if (width > 1) {
			return costs[first.ordinal()] < highest && costs[GroundType.BIG_MOBS_CLOSE_TO_DANGER.ordinal()] < highest ? GroundType.BIG_MOBS_CLOSE_TO_DANGER : worst;
		}
		return first == GroundType.OPEN && highest == 0 ? GroundType.OPEN : worst;
	}

	private GroundType getType(int x, int y, int z) {
		GroundType type = getBlockType(x, y, z);
		if (type != GroundType.OPEN || y <= minY) {
			return type;
		}
		GroundType below = getBlockType(x, y - 1, z);
		if (below == GroundType.FIRE || below == GroundType.LAVA) {
			return GroundType.FIRE;
		} else if (below == GroundType.DAMAGING) {
			return GroundType.DAMAGING;
		} else if (below == GroundType.FENCE) {
			return x == homeX && y - 1 == homeY && z == homeZ ? GroundType.OPEN : GroundType.FENCE;
		}
		for (int i = x - 1; i <= x + 1; i++) {
			for (int j = y - 1; j <= y + 1; j++) {
				for (int k = z - 1; k <= z + 1; k++) {
					if (i == x && k == z) {
						continue;
					}
					GroundType neighbor = getBlockType(i, j, k);
					if (neighbor == GroundType.DAMAGING) {
						return GroundType.DAMAGING_IN_NEIGHBOR;
					} else if (neighbor == GroundType.FIRE || neighbor == GroundType.LAVA) {
						return GroundType.FIRE_IN_NEIGHBOR;
					} else if (neighbor == GroundType.WATER) {
						return GroundType.WATER_BORDER;
					} else if (neighbor == GroundType.DAMAGE_CAUTIOUS) {
						return GroundType.DAMAGE_CAUTIOUS;
					}
				}
			}
		}
		return below == GroundType.OPEN || below == GroundType.WATER ? GroundType.OPEN : GroundType.WALKABLE;
	}

	private GroundType getBlockType(int x, int y, int z) {
		long key = getKey(x, y, z);
		GroundType type = blocks.get(key);
		if (type == null) {
			type = world.blockExists(x, y, z) ? GroundTypes.get(world, world.getBlock(x, y, z), x, y, z) : GroundType.BLOCKED;
			blocks.put(key, type);
		}
		return type;
	}

	private static final class Node {

		private final int x;
		private final int y;
		private final int z;
		private final GroundType type;
		/** Below 0 if it can't be there. */
		private final float baseCost;
		private Node previous;
		private float penalty;
		private float length;
		private float cost;
		private float guess;
		private boolean isClosed;

		private Node(int x, int y, int z, GroundType type, float baseCost) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.type = type;
			this.baseCost = baseCost;
		}

		private PathEntity getPath() {
			int count = 0;
			for (Node node = this; node != null; node = node.previous) {
				count++;
			}
			PathPoint[] points = new PathPoint[count];
			for (Node node = this; node != null; node = node.previous) {
				points[--count] = new PathPoint(node.x, node.y, node.z);
			}
			return new PathEntity(points);
		}
	}

	/**
	 * A node can be in the queue several times. Only the first one counts.
	 */
	private static final class Entry implements Comparable<Entry> {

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
