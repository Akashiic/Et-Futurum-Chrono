package ganymedes01.etfuturum.entities.villager.routine;

import com.github.bsideup.jabel.Desugar;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Finds ways through a village like newer versions do: further than what a mob of this version sees, to the closest of many places, through doors,
 * and around water and fire if it isn't too far. Only for entities that need one block of space and two of height. If there is no way, it returns one to a place close by.
 */
public final class VillagerPathFinder {

	/**
	 * @param target The place it leads to, or the one it comes closest to
	 */
	@Desugar
	public record Result(PathEntity path, ChunkCoordinates target, boolean isReached) {
	}

	private static final int MAX_LENGTH = 48;
	private static final int MAX_VISITED = 768;
	private static final int MAX_NODES = 8192;
	private static final int MAX_FALL = 3;
	private static final float HEURISTIC_WEIGHT = 1.5F;

	private static final byte OPEN = 1;
	private static final byte SOLID = 2;
	/** Too high to jump on it, or not to be stood on. */
	private static final byte BARRIER = 3;
	private static final byte WATER = 4;
	private static final byte LAVA = 5;
	private static final byte FIRE = 6;
	private static final byte DOOR = 7;
	private static final byte RAIL = 8;
	private static final byte CACTUS = 9;

	private static final float NOT_WALKABLE = -1;
	private static final float DANGER = 8;
	private static final float IN_FIRE = 16;

	private static final int[] OFFSETS_X = {0, -1, 1, 0};
	private static final int[] OFFSETS_Z = {1, 0, 0, -1};

	/** Everything happens on the thread of the server, so that one is enough. */
	private static final VillagerPathFinder INSTANCE = new VillagerPathFinder();

	/** What is known about blocks, as a hash table that is valid for one search. */
	private static final int CACHE_SIZE = 1 << 16;
	private static final int CACHE_LIMIT = CACHE_SIZE * 3 / 4;
	private final long[] cacheKeys = new long[CACHE_SIZE];
	private final int[] cacheSearches = new int[CACHE_SIZE];
	private final byte[] cacheTypes = new byte[CACHE_SIZE];
	private int cacheCount;

	private static final int TABLE_SIZE = MAX_NODES * 2;
	private final Node[] table = new Node[TABLE_SIZE];
	private final int[] tableSearches = new int[TABLE_SIZE];
	private int nodeCount;

	private final Node[] heap = new Node[MAX_NODES + 1];
	private int heapSize;

	private int search;
	private World world;
	private Chunk chunk;
	private boolean isOnRail;
	private final Node[] sides = new Node[4];

	private VillagerPathFinder() {
	}

	/**
	 * @param reach How many blocks from the target are close enough, counted along the axes
	 * @return null if there is nowhere to go
	 */
	public static Result find(EntityLiving entity, List<ChunkCoordinates> targets, int reach) {
		if (targets.isEmpty()) {
			return null;
		}
		try {
			return INSTANCE.search(entity, targets, reach);
		} finally {
			INSTANCE.world = null;
			INSTANCE.chunk = null;
			//Only as many as a search needs are kept
			Arrays.fill(INSTANCE.heap, null);
		}
	}

	/**
	 * To one place. If it is in the air it leads to the ground below, and if it is a block, on top of it.
	 */
	public static Result find(EntityLiving entity, ChunkCoordinates target) {
		World world = entity.worldObj;
		if (!world.blockExists(target.posX, 0, target.posZ)) {
			return null;
		}
		int y = target.posY;
		Material material = world.getBlock(target.posX, y, target.posZ).getMaterial();
		if (material == Material.air) {
			int minY = CompatBelowCore.getMinY(world);
			while (y > minY && world.getBlock(target.posX, y - 1, target.posZ).getMaterial() == Material.air) {
				y--;
			}
			if (y == minY) {
				y = target.posY;
			}
		} else if (material.isSolid()) {
			while (y < world.getHeight() && world.getBlock(target.posX, y, target.posZ).getMaterial().isSolid()) {
				y++;
			}
		}
		return find(entity, Collections.singletonList(new ChunkCoordinates(target.posX, y, target.posZ)), 0);
	}

	private Result search(EntityLiving entity, List<ChunkCoordinates> targets, int reach) {
		search++;
		cacheCount = 0;
		nodeCount = 0;
		heapSize = 0;
		world = entity.worldObj;
		Node start = findStart(entity);
		if (start == null) {
			return null;
		}
		isOnRail = getType(start.x, start.y, start.z) == RAIL;
		ChunkCoordinates closest = null;
		Node best = null;
		float bestDistance = Float.MAX_VALUE;

		start.estimate = getDistance(start, targets) * HEURISTIC_WEIGHT;
		start.total = start.estimate;
		push(start);
		int visited = 0;
		while (heapSize > 0 && ++visited < MAX_VISITED) {
			Node node = pop();
			node.isClosed = true;
			for (ChunkCoordinates target : targets) {
				if (Math.abs(target.posX - node.x) + Math.abs(target.posY - node.y) + Math.abs(target.posZ - node.z) <= reach) {
					return new Result(createPath(node), target, true);
				}
				float distance = node.getDistance(target.posX, target.posY, target.posZ);
				if (distance < bestDistance) {
					bestDistance = distance;
					best = node;
					closest = target;
				}
			}
			if (node.getDistance(start.x, start.y, start.z) < MAX_LENGTH) {
				visitNeighbors(node, targets);
			}
		}
		return best == null || best == start ? null : new Result(createPath(best), closest, false);
	}

	private static float getDistance(Node node, List<ChunkCoordinates> targets) {
		float distance = Float.MAX_VALUE;
		for (ChunkCoordinates target : targets) {
			distance = Math.min(distance, node.getDistance(target.posX, target.posY, target.posZ));
		}
		return distance;
	}

	private static PathEntity createPath(Node end) {
		int length = 0;
		for (Node node = end; node != null; node = node.previous) {
			length++;
		}
		PathPoint[] points = new PathPoint[length];
		for (Node node = end; node != null; node = node.previous) {
			points[--length] = new PathPoint(node.x, node.y, node.z);
		}
		return new PathEntity(points);
	}

	/* Where it can go */

	private Node findStart(EntityLiving entity) {
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY + 0.5D);
		int z = MathHelper.floor_double(entity.posZ);
		if (getType(x, y, z) == WATER) {
			while (getType(x, y + 1, z) == WATER) {
				y++;
			}
			return getNode(x, y, z);
		}
		int minY = CompatBelowCore.getMinY(world);
		while (y > minY && isPassable(getType(x, y - 1, z)) && !entity.onGround) {
			y--;
		}
		Node node = findStartAt(x, y, z);
		if (node != null) {
			return node;
		}
		//It stands at the edge of a block, with its middle over another
		int minX = MathHelper.floor_double(entity.boundingBox.minX);
		int maxX = MathHelper.floor_double(entity.boundingBox.maxX);
		int minZ = MathHelper.floor_double(entity.boundingBox.minZ);
		int maxZ = MathHelper.floor_double(entity.boundingBox.maxZ);
		for (int i = minX; i <= maxX; i++) {
			for (int k = minZ; k <= maxZ; k++) {
				node = findStartAt(i, y, k);
				if (node != null) {
					return node;
				}
			}
		}
		return getNode(x, y, z);
	}

	private Node findStartAt(int x, int y, int z) {
		return isPassable(getType(x, y, z)) && isPassable(getType(x, y + 1, z)) && !isPassable(getType(x, y - 1, z)) ? getNode(x, y, z) : null;
	}

	private void visitNeighbors(Node node, List<ChunkCoordinates> targets) {
		boolean canClimb = isPassable(getType(node.x, node.y + 2, node.z));
		for (int i = 0; i < 4; i++) {
			sides[i] = findNeighbor(node, OFFSETS_X[i], OFFSETS_Z[i], canClimb);
			add(node, sides[i], 1, targets);
		}
		boolean isInDoor = getType(node.x, node.y, node.z) == DOOR;
		if (isInDoor) {
			return;
		}
		for (int i = 0; i < 2; i++) {
			//Along z and then along x
			Node first = sides[i * 3];
			for (int j = 1; j <= 2; j++) {
				Node second = sides[j];
				if (first != null && second != null && first.y <= node.y && second.y <= node.y && !isDoor(first) && !isDoor(second)) {
					Node diagonal = findNeighbor(node, OFFSETS_X[j], OFFSETS_Z[i * 3], canClimb);
					if (diagonal != null && !isDoor(diagonal)) {
						add(node, diagonal, 1.4142135F, targets);
					}
				}
			}
		}
	}

	private boolean isDoor(Node node) {
		return getType(node.x, node.y, node.z) == DOOR;
	}

	private void add(Node from, Node node, float distance, List<ChunkCoordinates> targets) {
		if (node == null || node.isClosed) {
			return;
		}
		int height = node.y - from.y;
		float step = height == 0 ? distance : MathHelper.sqrt_float(distance * distance + height * height);
		float length = from.length + step;
		float cost = from.cost + step + node.penalty;
		if (length < MAX_LENGTH && (!node.isOpen || cost < node.cost)) {
			node.previous = from;
			node.length = length;
			node.cost = cost;
			if (!node.isOpen) {
				node.estimate = getDistance(node, targets) * HEURISTIC_WEIGHT;
			}
			node.total = cost + node.estimate;
			if (node.isOpen) {
				moveUp(node.index);
			} else {
				push(node);
			}
		}
	}

	private Node findNeighbor(Node from, int offsetX, int offsetZ, boolean canClimb) {
		int x = from.x + offsetX;
		int z = from.z + offsetZ;
		int y = from.y;
		byte type = getType(x, y, z);
		if (type == BARRIER || type == LAVA || type == CACTUS) {
			return null;
		}
		if (type == SOLID) {
			y++;
			if (!canClimb || !isPassable(getType(x, y, z)) || !isPassable(getType(x, y + 1, z))) {
				return null;
			}
			return getWalkable(x, y, z);
		}
		if (!isPassable(getType(x, y + 1, z))) {
			return null;
		}
		if (type == WATER) {
			return getWalkable(x, y, z);
		}
		for (int fall = 0; fall <= MAX_FALL; fall++) {
			byte ground = getType(x, y - fall - 1, z);
			if (ground == WATER) {
				return getWalkable(x, y - fall - 1, z);
			} else if (!isPassable(ground)) {
				//Nobody can stand well on fences
				return ground == BARRIER || ground == LAVA || ground == CACTUS ? null : getWalkable(x, y - fall, z);
			}
		}
		return null;
	}

	/**
	 * @return null if it would hurt too much
	 */
	private Node getWalkable(int x, int y, int z) {
		Node node = getNode(x, y, z);
		if (node != null && !node.hasPenalty) {
			node.hasPenalty = true;
			node.penalty = getPenalty(x, y, z);
		}
		return node == null || node.penalty < 0 ? null : node;
	}

	private float getPenalty(int x, int y, int z) {
		byte type = getType(x, y, z);
		if (type == RAIL && !isOnRail || type == LAVA || type == CACTUS) {
			return NOT_WALKABLE;
		} else if (type == FIRE) {
			return IN_FIRE;
		} else if (type == WATER) {
			return DANGER;
		}
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				for (int k = -1; k <= 1; k++) {
					byte other = getType(x + i, y + j, z + k);
					if (other == WATER || other == LAVA || other == FIRE || other == CACTUS) {
						return DANGER;
					}
				}
			}
		}
		return 0;
	}

	private static boolean isPassable(byte type) {
		return type == OPEN || type == WATER || type == DOOR || type == FIRE || type == RAIL;
	}

	/* What the blocks are */

	private byte getType(int x, int y, int z) {
		long key = (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
		int slot = hash(key) & CACHE_SIZE - 1;
		while (cacheSearches[slot] == search) {
			if (cacheKeys[slot] == key) {
				return cacheTypes[slot];
			}
			slot = slot + 1 & CACHE_SIZE - 1;
		}
		byte type = findType(x, y, z);
		if (cacheCount < CACHE_LIMIT) {
			cacheCount++;
			cacheSearches[slot] = search;
			cacheKeys[slot] = key;
			cacheTypes[slot] = type;
		}
		return type;
	}

	private static int hash(long key) {
		long mixed = key * 0x9E3779B97F4A7C15L;
		return (int) (mixed >>> 40);
	}

	private byte findType(int x, int y, int z) {
		if (y < world.getHeight() && y >= 0 && (chunk == null || chunk.xPosition != x >> 4 || chunk.zPosition != z >> 4)) {
			if (!world.blockExists(x, y, z)) {
				return BARRIER;
			}
			chunk = world.getChunkFromChunkCoords(x >> 4, z >> 4);
		}
		//The deep layer of another mod can only be asked for through the world
		Block block = y < 0 || y >= world.getHeight() ? world.getBlock(x, y, z) : chunk.getBlock(x & 15, y, z & 15);
		Material material = block.getMaterial();
		if (material == Material.air) {
			return OPEN;
		} else if (material == Material.lava) {
			return LAVA;
		} else if (material == Material.water) {
			return WATER;
		} else if (material == Material.fire) {
			return FIRE;
		} else if (material == Material.cactus) {
			return CACTUS;
		} else if (block instanceof BlockDoor) {
			//Only those of iron stay closed
			return block != Blocks.iron_door || isDoorOpen(x, y, z) ? DOOR : BARRIER;
		} else if (block instanceof BlockFenceGate) {
			return BlockFenceGate.isFenceGateOpen(world.getBlockMetadata(x, y, z)) ? OPEN : BARRIER;
		} else if (block instanceof BlockFence || block instanceof BlockWall || block.getRenderType() == 11 || block.getRenderType() == 32) {
			return BARRIER;
		} else if (block instanceof BlockTrapDoor) {
			int meta = world.getBlockMetadata(x, y, z);
			//A closed one at the top of its block is a floor
			return (meta & 4) == 0 && (meta & 8) != 0 ? SOLID : OPEN;
		} else if (block instanceof BlockRailBase) {
			return RAIL;
		}
		return block.getBlocksMovement(world, x, y, z) ? OPEN : SOLID;
	}

	private boolean isDoorOpen(int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return ((meta & 8) != 0 ? world.getBlockMetadata(x, y - 1, z) & 4 : meta & 4) != 0;
	}

	/* Nodes */

	private Node getNode(int x, int y, int z) {
		long key = (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
		int slot = hash(key) & TABLE_SIZE - 1;
		while (tableSearches[slot] == search) {
			Node node = table[slot];
			if (node.x == x && node.y == y && node.z == z) {
				return node;
			}
			slot = slot + 1 & TABLE_SIZE - 1;
		}
		if (nodeCount >= MAX_NODES) {
			return null;
		}
		nodeCount++;
		Node node = table[slot];
		if (node == null) {
			node = new Node();
			table[slot] = node;
		}
		tableSearches[slot] = search;
		node.reset(x, y, z);
		return node;
	}

	private void push(Node node) {
		node.isOpen = true;
		node.index = heapSize++;
		heap[node.index] = node;
		moveUp(node.index);
	}

	private Node pop() {
		Node first = heap[0];
		Node last = heap[--heapSize];
		heap[heapSize] = null;
		if (heapSize > 0) {
			heap[0] = last;
			last.index = 0;
			moveDown(0);
		}
		first.isOpen = false;
		return first;
	}

	private void moveUp(int index) {
		Node node = heap[index];
		while (index > 0) {
			int parent = index - 1 >> 1;
			if (node.total >= heap[parent].total) {
				break;
			}
			heap[index] = heap[parent];
			heap[index].index = index;
			index = parent;
		}
		heap[index] = node;
		node.index = index;
	}

	private void moveDown(int index) {
		Node node = heap[index];
		while (true) {
			int child = 2 * index + 1;
			if (child >= heapSize) {
				break;
			}
			if (child + 1 < heapSize && heap[child + 1].total < heap[child].total) {
				child++;
			}
			if (heap[child].total >= node.total) {
				break;
			}
			heap[index] = heap[child];
			heap[index].index = index;
			index = child;
		}
		heap[index] = node;
		node.index = index;
	}

	private static final class Node {

		private int x;
		private int y;
		private int z;
		private Node previous;
		private float length;
		private float cost;
		private float estimate;
		private float total;
		private float penalty;
		private boolean hasPenalty;
		private boolean isOpen;
		private boolean isClosed;
		private int index;

		private void reset(int x, int y, int z) {
			this.x = x;
			this.y = y;
			this.z = z;
			previous = null;
			length = 0;
			cost = 0;
			estimate = 0;
			total = 0;
			penalty = 0;
			hasPenalty = false;
			isOpen = false;
			isClosed = false;
		}

		private float getDistance(int otherX, int otherY, int otherZ) {
			float i = otherX - x;
			float j = otherY - y;
			float k = otherZ - z;
			return MathHelper.sqrt_float(i * i + j * j + k * k);
		}
	}
}
