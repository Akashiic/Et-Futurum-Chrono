package ganymedes01.etfuturum.entities.ai.walking;

import com.github.bsideup.jabel.Desugar;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.entities.EntityWarden;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.FlyMoveHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Finds the ways of mobs that walk like newer versions do: around fire, cactus and other things that hurt if that isn't too far, never into them if they can't stand it,
 * through water only if it is shorter, and diagonally. If there is no way, it returns one to the closest place.
 */
public final class WalkingPathFinder {

	/**
	 * @param target The place it leads to, or the one it comes closest to
	 */
	@Desugar
	public record Result(PathEntity path, ChunkCoordinates target, boolean isReached) {
	}

	private static final int VISITED_PER_BLOCK = 16;
	private static final int MAX_NODES = 1 << 14;
	private static final float HEURISTIC_WEIGHT = 1.5F;
	private static final int POINTS_TO_CHECK = 8;
	private static final double JUMP_HEIGHT = 1.125D;
	private static final float DIAGONAL = MathHelper.sqrt_float(2);

	/** South, west, north and east, so that the next one is always to the right. */
	private static final int[] OFFSETS_X = {0, -1, 0, 1};
	private static final int[] OFFSETS_Z = {1, 0, -1, 0};

	private static final int DOORS_AND_FENCES = GroundType.FENCE.getFlag() | GroundType.DOOR_WOOD_CLOSED.getFlag() | GroundType.DOOR_IRON_CLOSED.getFlag();

	/** Everything happens on the thread of the server, so that one is enough. */
	private static final Map<Block, Double> CUBE_TOPS = new ConcurrentHashMap<>();
	private static final WalkingPathFinder INSTANCE = new WalkingPathFinder();

	private final PositionTable blockTypes = new PositionTable(1 << 16);
	private final PositionTable types = new PositionTable(1 << 15);
	private final PositionTable nodeIndices = new PositionTable(MAX_NODES * 2);
	private final List<Node> nodes = new ArrayList<>();
	private int nodeCount;
	private final Node[] heap = new Node[MAX_NODES];
	private int heapSize;

	private final float[] costs = new float[GroundType.VALUES.length];
	private final Node[] sides = new Node[4];
	private final List<AxisAlignedBB> collisions = new ArrayList<>();

	private EntityLiving mob;
	private World world;
	private Chunk chunk;
	private int minY;
	private int width;
	private int height;
	private int maxFall;
	private boolean canSwim;
	private boolean canPassDoors;
	private boolean canOpenDoors;
	private boolean isOnRail;
	private boolean isFlat;
	private List<ChunkCoordinates> targets;

	private WalkingPathFinder() {
	}

	public static boolean isUsedBy(Entity entity) {
		return entity instanceof EntityLiving && !entity.worldObj.isRemote && ModernMobs.isKnown(entity)
				&& !(((EntityLiving) entity).getMoveHelper() instanceof FlyMoveHelper);
	}

	public static float getMinRange(EntityLiving mob) {
		return WalkingCosts.getMinRange(mob);
	}

	/**
	 * To one place. If it is in the air it leads to the ground below, and if it is a block, on top of it.
	 *
	 * @return null if there is nowhere to go
	 */
	public static Result find(EntityLiving mob, ChunkCoordinates target, float range, boolean canPassDoors, boolean canOpenDoors, boolean canSwim) {
		World world = mob.worldObj;
		if (!world.blockExists(target.posX, 0, target.posZ)) {
			return null;
		}
		ChunkCoordinates surface = new ChunkCoordinates(target.posX, findSurface(world, target.posX, target.posY, target.posZ), target.posZ);
		return find(mob, Collections.singletonList(surface), 0, range, canPassDoors, canOpenDoors, canSwim);
	}

	/**
	 * To the one that is the easiest to get to.
	 *
	 * @param reach How many blocks from the target are close enough, counted along the axes
	 * @return null if there is nowhere to go
	 */
	public static Result find(EntityLiving mob, List<ChunkCoordinates> targets, int reach, float range, boolean canPassDoors, boolean canOpenDoors, boolean canSwim) {
		if (targets.isEmpty()) {
			return null;
		}
		WalkingPathFinder finder = INSTANCE;
		finder.canPassDoors = canPassDoors;
		finder.canOpenDoors = canOpenDoors;
		finder.canSwim = canSwim;
		finder.targets = targets;
		try {
			return finder.search(mob, reach, range);
		} finally {
			finder.targets = null;
			finder.mob = null;
			finder.world = null;
			finder.chunk = null;
			finder.collisions.clear();
			Arrays.fill(finder.sides, null);
			Arrays.fill(finder.heap, 0, finder.heapSize, null);
		}
	}

	/**
	 * @return If every mob can stand there, without anything nearby that it wouldn't like
	 */
	public static boolean isSafeGround(World world, int x, int y, int z) {
		WalkingPathFinder finder = INSTANCE;
		finder.world = world;
		finder.minY = CompatBelowCore.getMinY(world);
		finder.blockTypes.clear();
		try {
			return finder.getPlaceType(x, y, z) == GroundType.WALKABLE;
		} finally {
			finder.world = null;
			finder.chunk = null;
		}
	}

	/**
	 * @return If something that wasn't there when the path was made is in the way soon
	 */
	public static boolean isBlocked(PathEntity path, EntityLiving mob, boolean canOpenDoors) {
		World world = mob.worldObj;
		int width = MathHelper.floor_float(mob.width + 1);
		int height = MathHelper.floor_float(mob.height + 1);
		int first = Math.max(path.getCurrentPathIndex(), 1);
		int last = Math.min(first + POINTS_TO_CHECK, path.getCurrentPathLength());
		for (int i = first; i < last; i++) {
			PathPoint point = path.getPathPointFromIndex(i);
			if (!world.blockExists(point.xCoord, 0, point.zCoord)) {
				return false;
			}
			for (int x = point.xCoord; x < point.xCoord + width; x++) {
				for (int z = point.zCoord; z < point.zCoord + width; z++) {
					for (int y = point.yCoord; y < point.yCoord + height; y++) {
						GroundType type = GroundTypes.get(world, world.getBlock(x, y, z), x, y, z);
						if (type == GroundType.BLOCKED || type == GroundType.FENCE || type == GroundType.DOOR_IRON_CLOSED || type == GroundType.DOOR_WOOD_CLOSED && !canOpenDoors) {
							return true;
						}
					}
				}
			}
		}
		return false;
	}

	/**
	 * @return If the mob wouldn't mind to be there, whatever is around it
	 */
	public static boolean isPleasant(EntityLiving mob, int x, int y, int z) {
		List<BlockPos> places = new ArrayList<>();
		places.add(new BlockPos(x, y, z));
		removeUnpleasant(mob, places);
		return !places.isEmpty();
	}

	/**
	 * @return If there is ground with nothing bad around it, like where mobs may step to the side while they aim
	 */
	public static boolean isWalkable(EntityLiving mob, int x, int y, int z) {
		WalkingPathFinder finder = INSTANCE;
		finder.mob = mob;
		finder.world = mob.worldObj;
		finder.minY = CompatBelowCore.getMinY(mob.worldObj);
		finder.blockTypes.clear();
		boolean isWalkable = finder.getPlaceType(x, y, z) == GroundType.WALKABLE;
		finder.mob = null;
		finder.world = null;
		finder.chunk = null;
		return isWalkable;
	}

	/**
	 * @return If its feet are in the shape of a block, which it has to jump out of
	 */
	public static boolean isInBlock(EntityLiving mob) {
		int x = MathHelper.floor_double(mob.posX);
		int y = MathHelper.floor_double(mob.boundingBox.minY);
		int z = MathHelper.floor_double(mob.posZ);
		Block block = mob.worldObj.getBlock(x, y, z);
		double top = getTop(mob.worldObj, block, x, y, z);
		return top > 0 && mob.boundingBox.minY < y + top && !(block instanceof BlockDoor) && !(block instanceof BlockFence);
	}

	/**
	 * Removes the places where the mob would rather not be, whatever is around them.
	 */
	public static void removeUnpleasant(EntityLiving mob, List<BlockPos> places) {
		WalkingPathFinder finder = INSTANCE;
		finder.mob = mob;
		finder.world = mob.worldObj;
		finder.minY = CompatBelowCore.getMinY(mob.worldObj);
		finder.blockTypes.clear();
		WalkingCosts.fill(finder.costs, mob);
		places.removeIf(place -> finder.getCost(finder.getPlaceType(place.getX(), place.getY(), place.getZ())) != 0);
		finder.mob = null;
		finder.world = null;
		finder.chunk = null;
	}

	private Result search(EntityLiving entity, int reach, float range) {
		mob = entity;
		world = entity.worldObj;
		blockTypes.clear();
		types.clear();
		nodeIndices.clear();
		nodeCount = 0;
		heapSize = 0;
		minY = CompatBelowCore.getMinY(world);
		width = MathHelper.floor_float(entity.width + 1);
		height = MathHelper.floor_float(entity.height + 1);
		maxFall = entity.getMaxSafePointTries();
		isFlat = entity instanceof EntityWarden;
		WalkingCosts.fill(costs, entity);
		int mobX = MathHelper.floor_double(entity.posX);
		int mobY = MathHelper.floor_double(entity.boundingBox.minY);
		int mobZ = MathHelper.floor_double(entity.posZ);
		isOnRail = getBlockType(mobX, mobY, mobZ) == GroundType.RAIL || getBlockType(mobX, mobY - 1, mobZ) == GroundType.RAIL;

		Node start = findStart(mobX, mobY, mobZ);
		if (start == null) {
			return null;
		}
		start.type = getType(start.x, start.y, start.z);
		start.penalty = getCost(start.type);
		start.estimate = getDistanceToTarget(start);
		start.total = start.estimate;
		push(start);
		Node best = start;
		ChunkCoordinates closest = null;
		float bestDistance = Float.MAX_VALUE;
		int visited = 0;
		int maxVisited = (int) (range * VISITED_PER_BLOCK);
		while (heapSize > 0 && ++visited < maxVisited) {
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
			if (node.getDistance(start.x, start.y, start.z) < range) {
				visitNeighbors(node, range);
			}
		}
		return best == start ? null : new Result(createPath(best), closest, false);
	}

	/**
	 * Above the ground if it is in the air, and above the blocks if it is in one.
	 */
	private static int findSurface(World world, int x, int y, int z) {
		int surface = y;
		if (world.getBlock(x, y, z).getMaterial() == Material.air) {
			int minY = CompatBelowCore.getMinY(world);
			while (surface > minY && world.getBlock(x, surface - 1, z).getMaterial() == Material.air) {
				surface--;
			}
			return surface > minY ? surface : y;
		}
		while (surface < world.getHeight() && world.getBlock(x, surface, z).getMaterial().isSolid()) {
			surface++;
		}
		return surface;
	}

	private float getDistanceToTarget(Node node) {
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
			points[--length] = new WalkingPoint(node.x, node.y, node.z, node.type);
		}
		return new PathEntity(points);
	}

	/* Where it can go */

	private Node findStart(int x, int mobY, int z) {
		int y = mobY;
		if (canSwim && mob.isInWater()) {
			while (getBlockType(x, y, z) == GroundType.WATER) {
				y++;
			}
			y = Math.max(mobY, y - 1);
		} else if (mob.onGround) {
			y = MathHelper.floor_double(mob.boundingBox.minY + 0.5D);
		} else {
			y++;
			while (y > minY + 1 && isPassable(getBlockType(x, y - 1, z))) {
				y--;
			}
		}
		if (!canStartAt(x, y, z)) {
			int minX = MathHelper.floor_double(mob.boundingBox.minX);
			int maxX = MathHelper.floor_double(mob.boundingBox.maxX);
			int minZ = MathHelper.floor_double(mob.boundingBox.minZ);
			int maxZ = MathHelper.floor_double(mob.boundingBox.maxZ);
			for (int i = minX; i <= maxX; i += Math.max(1, maxX - minX)) {
				for (int k = minZ; k <= maxZ; k += Math.max(1, maxZ - minZ)) {
					if (canStartAt(i, y, k)) {
						return getNode(i, y, k);
					}
				}
			}
		}
		return getNode(x, y, z);
	}

	private boolean canStartAt(int x, int y, int z) {
		GroundType type = getType(x, y, z);
		return type != GroundType.OPEN && getCost(type) >= 0;
	}

	private static boolean isPassable(GroundType type) {
		return type != GroundType.BLOCKED && type != GroundType.FENCE && type != GroundType.LEAVES && type != GroundType.STICKY
				&& type != GroundType.DOOR_WOOD_CLOSED && type != GroundType.DOOR_IRON_CLOSED;
	}

	private void visitNeighbors(Node node, float range) {
		GroundType type = getType(node.x, node.y, node.z);
		boolean canJump = type != GroundType.STICKY && getCost(getType(node.x, node.y + 1, node.z)) >= 0;
		int jump = canJump ? MathHelper.floor_float(Math.max(1, mob.stepHeight)) : 0;
		double floor = getFloor(node.x, node.y, node.z);
		for (int i = 0; i < 4; i++) {
			sides[i] = findNeighbor(node.x + OFFSETS_X[i], node.y, node.z + OFFSETS_Z[i], jump, floor, i, type);
			if (sides[i] != null && (sides[i].penalty >= 0 || node.penalty < 0)) {
				add(node, sides[i], 1, range);
			}
		}
		for (int i = 0; i < 4; i++) {
			int right = i + 1 & 3;
			if (canPassBetween(node, sides[i], sides[right])) {
				Node diagonal = findNeighbor(node.x + OFFSETS_X[i] + OFFSETS_X[right], node.y, node.z + OFFSETS_Z[i] + OFFSETS_Z[right], jump, floor, i, type);
				if (diagonal != null && diagonal.type != GroundType.WALKABLE_DOOR && diagonal.penalty >= 0) {
					add(node, diagonal, DIAGONAL, range);
				}
			}
		}
	}

	private boolean canPassBetween(Node node, Node first, Node second) {
		if (first == null || second == null || first.y > node.y || second.y > node.y || first.type == GroundType.WALKABLE_DOOR || second.type == GroundType.WALKABLE_DOOR
				|| mob.width > 1 && (first.penalty > 0 || second.penalty > 0)) {
			return false;
		}
		boolean isBetweenPosts = first.type == GroundType.FENCE && second.type == GroundType.FENCE && mob.width < 0.5F;
		return (first.y < node.y || first.penalty >= 0 || isBetweenPosts) && (second.y < node.y || second.penalty >= 0 || isBetweenPosts);
	}

	private void add(Node from, Node node, float distance, float range) {
		if (node.isClosed) {
			return;
		}
		int height = node.y - from.y;
		float step = height == 0 || isFlat ? distance : MathHelper.sqrt_float(distance * distance + height * height);
		float length = from.length + step;
		float cost = from.cost + step + node.penalty;
		if (length < range && (!node.isOpen || cost < node.cost)) {
			node.previous = from;
			node.length = length;
			node.cost = cost;
			node.estimate = getDistanceToTarget(node) * HEURISTIC_WEIGHT;
			node.total = cost + node.estimate;
			if (node.isOpen) {
				moveUp(node.index);
			} else {
				push(node);
			}
		}
	}

	private Node findNeighbor(int x, int y, int z, int jump, double floor, int direction, GroundType currentType) {
		if (getFloor(x, y, z) - floor > Math.max(JUMP_HEIGHT, mob.stepHeight)) {
			return null;
		}
		GroundType type = getType(x, y, z);
		float cost = getCost(type);
		Node node = cost >= 0 ? getNode(x, y, z, type, cost) : null;
		if (node != null && isPartlyBlocked(currentType) && !canReachWithoutCollision(node)) {
			node = null;
		}
		if (type == GroundType.WALKABLE) {
			return node;
		} else if (node == null && jump > 0 && type != GroundType.FENCE && type != GroundType.UNPASSABLE_RAIL && type != GroundType.DROP_DOWN && type != GroundType.POWDER_SNOW) {
			return jumpOn(x, y, z, jump, floor, direction, currentType);
		} else if (type == GroundType.WATER && !canSwim) {
			return findGroundInWater(x, y, z, node);
		} else if (type == GroundType.OPEN) {
			return findGroundBelow(x, y, z);
		} else if (node == null && isPartlyBlocked(type)) {
			node = getNode(x, y, z);
			if (node != null) {
				node.isClosed = true;
				node.type = type;
				node.penalty = type.cost;
			}
		}
		return node;
	}

	private static boolean isPartlyBlocked(GroundType type) {
		return (type.getFlag() & DOORS_AND_FENCES) != 0;
	}

	private Node jumpOn(int x, int y, int z, int jump, double floor, int direction, GroundType currentType) {
		Node above = findNeighbor(x, y + 1, z, jump - 1, floor, direction, currentType);
		if (above == null || mob.width >= 1 || above.type != GroundType.OPEN && above.type != GroundType.WALKABLE) {
			return above;
		}
		double centerX = x - OFFSETS_X[direction] + 0.5D;
		double centerZ = z - OFFSETS_Z[direction] + 0.5D;
		double radius = mob.width / 2;
		double bottom = getFloor(MathHelper.floor_double(centerX), y + 1, MathHelper.floor_double(centerZ)) + 0.001D;
		double top = getFloor(above.x, above.y, above.z) + mob.height - 0.002D;
		return isFree(centerX - radius, bottom, centerZ - radius, centerX + radius, top, centerZ + radius) ? above : null;
	}

	private Node findGroundInWater(int x, int y, int z, Node node) {
		for (int i = y - 1; i > minY; i--) {
			GroundType type = getType(x, i, z);
			if (type != GroundType.WATER) {
				return node;
			}
			node = getNode(x, i, z, type, getCost(type));
		}
		return node;
	}

	private Node findGroundBelow(int x, int y, int z) {
		for (int i = y - 1; i >= minY; i--) {
			if (y - i > maxFall) {
				return getBlockedNode(x, i, z);
			}
			GroundType type = getType(x, i, z);
			if (type != GroundType.OPEN) {
				float cost = getCost(type);
				return cost >= 0 ? getNode(x, i, z, type, cost) : getBlockedNode(x, i, z);
			}
		}
		return getBlockedNode(x, y, z);
	}

	/* Collisions */

	/**
	 * @return How high the ground is that it stands on there
	 */
	private double getFloor(int x, int y, int z) {
		if (canSwim && getBlockType(x, y, z) == GroundType.WATER) {
			return y + 0.5D;
		}
		return y - 1 + getTop(world, getBlock(x, y - 1, z), x, y - 1, z, collisions);
	}

	/**
	 * @return How high something stands on that block, or 0 if it falls through
	 */
	public static double getTop(World world, Block block, int x, int y, int z) {
		return getTop(world, block, x, y, z, new ArrayList<>());
	}

	private static double getTop(World world, Block block, int x, int y, int z, List<AxisAlignedBB> collisions) {
		if (block.getMaterial() == Material.air || block.getMaterial().isLiquid()) {
			return 0;
		} else if (block.isNormalCube()) {
			// Soul sand and mud are lower than their look
			return CUBE_TOPS.computeIfAbsent(block, cube -> findTop(world, cube, x, y, z, collisions));
		}
		return findTop(world, block, x, y, z, collisions);
	}

	private static double findTop(World world, Block block, int x, int y, int z, List<AxisAlignedBB> collisions) {
		collisions.clear();
		block.addCollisionBoxesToList(world, x, y, z, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 2, z + 1), collisions, null);
		double top = 0;
		for (AxisAlignedBB box : collisions) {
			top = Math.max(top, box.maxY - y);
		}
		return top;
	}

	private boolean canReachWithoutCollision(Node node) {
		AxisAlignedBB box = mob.boundingBox;
		double boxWidth = box.maxX - box.minX;
		double boxHeight = box.maxY - box.minY;
		double x = node.x - mob.posX + boxWidth / 2;
		double y = node.y - box.minY + boxHeight / 2;
		double z = node.z - mob.posZ + boxWidth / 2;
		int steps = MathHelper.ceiling_double_int(Math.sqrt(x * x + y * y + z * z) / ((boxWidth * 2 + boxHeight) / 3));
		for (int i = 1; i <= steps; i++) {
			double part = (double) i / steps;
			if (!isFree(box.minX + x * part, box.minY + y * part, box.minZ + z * part, box.maxX + x * part, box.maxY + y * part, box.maxZ + z * part)) {
				return false;
			}
		}
		return true;
	}

	private boolean isFree(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
		collisions.clear();
		for (int x = MathHelper.floor_double(minX); x <= MathHelper.floor_double(maxX); x++) {
			for (int z = MathHelper.floor_double(minZ); z <= MathHelper.floor_double(maxZ); z++) {
				//Fences are higher than their block
				for (int y = MathHelper.floor_double(minY) - 1; y <= MathHelper.floor_double(maxY); y++) {
					Block block = getBlock(x, y, z);
					if (block.getMaterial() != Material.air) {
						block.addCollisionBoxesToList(world, x, y, z, box, collisions, mob);
						if (!collisions.isEmpty()) {
							return false;
						}
					}
				}
			}
		}
		return true;
	}

	/* What places are for this mob */

	private float getCost(GroundType type) {
		return costs[type.ordinal()];
	}

	private GroundType getType(int x, int y, int z) {
		int known = types.get(x, y, z);
		if (known >= 0) {
			return GroundType.VALUES[known];
		}
		GroundType type = findType(x, y, z);
		types.put(x, y, z, type.ordinal());
		return type;
	}

	private GroundType findType(int x, int y, int z) {
		int found = 0;
		for (int i = x; i < x + width; i++) {
			for (int j = y; j < y + height; j++) {
				for (int k = z; k < z + width; k++) {
					found |= getTypeForMob(getPlaceType(i, j, k)).getFlag();
				}
			}
		}
		if ((found & found - 1) == 0) {
			return GroundType.VALUES[Integer.numberOfTrailingZeros(found)];
		} else if ((found & GroundType.FENCE.getFlag()) != 0) {
			return GroundType.FENCE;
		} else if ((found & GroundType.UNPASSABLE_RAIL.getFlag()) != 0) {
			return GroundType.UNPASSABLE_RAIL;
		}
		GroundType worst = GroundType.BLOCKED;
		float worstCost = getCost(worst);
		for (; found != 0; found &= found - 1) {
			GroundType type = GroundType.VALUES[Integer.numberOfTrailingZeros(found)];
			float cost = getCost(type);
			if (cost < 0) {
				return type;
			} else if (cost >= worstCost) {
				worst = type;
				worstCost = cost;
			}
		}
		GroundType current = getPlaceType(x, y, z);
		if (width > 1) {
			return getCost(current) < worstCost && getCost(GroundType.BIG_MOBS_CLOSE_TO_DANGER) < worstCost ? GroundType.BIG_MOBS_CLOSE_TO_DANGER : worst;
		}
		return current == GroundType.OPEN && worstCost == 0 ? GroundType.OPEN : worst;
	}

	private GroundType getTypeForMob(GroundType type) {
		if (type == GroundType.DOOR_WOOD_CLOSED && canOpenDoors && canPassDoors) {
			return GroundType.WALKABLE_DOOR;
		} else if (type == GroundType.DOOR_OPEN && !canPassDoors) {
			return GroundType.BLOCKED;
		}
		return type == GroundType.RAIL && !isOnRail ? GroundType.UNPASSABLE_RAIL : type;
	}

	/* What they are for everyone */

	private GroundType getPlaceType(int x, int y, int z) {
		GroundType type = getBlockType(x, y, z);
		if (type != GroundType.OPEN || y <= minY) {
			return type;
		}
		GroundType ground = getBlockType(x, y - 1, z);
		return switch (ground) {
			case OPEN, WATER, LAVA, WALKABLE -> GroundType.OPEN;
			case FIRE, DAMAGING, STICKY, DAMAGE_CAUTIOUS -> ground;
			case POWDER_SNOW -> GroundType.ON_TOP_OF_POWDER_SNOW;
			case DROP_DOWN -> GroundType.ON_TOP_OF_DROP_DOWN;
			default -> getTypeOfNeighbors(x, y, z);
		};
	}

	private GroundType getTypeOfNeighbors(int x, int y, int z) {
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				for (int k = -1; k <= 1; k++) {
					if (i == 0 && k == 0) {
						continue;
					}
					switch (getBlockType(x + i, y + j, z + k)) {
						case DAMAGING:
							return GroundType.DAMAGING_IN_NEIGHBOR;
						case FIRE:
						case LAVA:
							return GroundType.FIRE_IN_NEIGHBOR;
						case WATER:
							return GroundType.WATER_BORDER;
						case DAMAGE_CAUTIOUS:
							return GroundType.DAMAGE_CAUTIOUS;
						default:
					}
				}
			}
		}
		return GroundType.WALKABLE;
	}

	private GroundType getBlockType(int x, int y, int z) {
		int known = blockTypes.get(x, y, z);
		if (known >= 0) {
			return GroundType.VALUES[known];
		}
		Block block = getBlock(x, y, z);
		//Nobody walks to where nothing is loaded
		GroundType type = chunk == null && y >= 0 ? GroundType.BLOCKED : GroundTypes.get(world, block, x, y, z);
		blockTypes.put(x, y, z, type.ordinal());
		return type;
	}

	private Block getBlock(int x, int y, int z) {
		if (chunk == null || chunk.xPosition != x >> 4 || chunk.zPosition != z >> 4) {
			chunk = world.blockExists(x, 0, z) ? world.getChunkFromChunkCoords(x >> 4, z >> 4) : null;
			if (chunk == null) {
				return Blocks.bedrock;
			}
		}
		//The deep layer of another mod can only be asked for through the world
		return y < 0 || y >= world.getHeight() ? world.getBlock(x, y, z) : chunk.getBlock(x & 15, y, z & 15);
	}

	/* Nodes */

	private Node getNode(int x, int y, int z, GroundType type, float cost) {
		Node node = getNode(x, y, z);
		if (node != null) {
			node.type = type;
			node.penalty = Math.max(node.penalty, cost);
		}
		return node;
	}

	private Node getBlockedNode(int x, int y, int z) {
		Node node = getNode(x, y, z);
		if (node != null) {
			node.type = GroundType.BLOCKED;
			node.penalty = -1;
		}
		return node;
	}

	private Node getNode(int x, int y, int z) {
		int index = nodeIndices.get(x, y, z);
		if (index >= 0) {
			return nodes.get(index);
		} else if (nodeCount >= MAX_NODES) {
			return null;
		}
		if (nodeCount >= nodes.size()) {
			nodes.add(new Node());
		}
		Node node = nodes.get(nodeCount);
		node.reset(x, y, z);
		nodeIndices.put(x, y, z, nodeCount++);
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
		private GroundType type;
		private Node previous;
		private float length;
		private float cost;
		private float estimate;
		private float total;
		private float penalty;
		private boolean isOpen;
		private boolean isClosed;
		private int index;

		private void reset(int x, int y, int z) {
			this.x = x;
			this.y = y;
			this.z = z;
			type = GroundType.BLOCKED;
			previous = null;
			length = 0;
			cost = 0;
			estimate = 0;
			total = 0;
			penalty = 0;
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

	/**
	 * Small numbers for positions, as a hash table that is emptied at once. Forgets what doesn't fit.
	 */
	private static final class PositionTable {

		private final long[] keys;
		private final int[] searches;
		private final short[] values;
		private final int mask;
		private final int limit;
		private int size;
		private int search = 1;

		private PositionTable(int capacity) {
			keys = new long[capacity];
			searches = new int[capacity];
			values = new short[capacity];
			mask = capacity - 1;
			limit = capacity / 4 * 3;
		}

		private void clear() {
			search++;
			size = 0;
		}

		private static long getKey(int x, int y, int z) {
			return (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
		}

		private int getSlot(long key) {
			int slot = (int) (key * 0x9E3779B97F4A7C15L >>> 40) & mask;
			while (searches[slot] == search && keys[slot] != key) {
				slot = slot + 1 & mask;
			}
			return slot;
		}

		/**
		 * @return -1 if it isn't known
		 */
		private int get(int x, int y, int z) {
			int slot = getSlot(getKey(x, y, z));
			return searches[slot] == search ? values[slot] : -1;
		}

		private void put(int x, int y, int z, int value) {
			if (size >= limit) {
				return;
			}
			size++;
			long key = getKey(x, y, z);
			int slot = getSlot(key);
			keys[slot] = key;
			searches[slot] = search;
			values[slot] = (short) value;
		}
	}
}
