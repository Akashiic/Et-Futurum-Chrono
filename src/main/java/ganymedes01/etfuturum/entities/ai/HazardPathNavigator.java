package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * For mobs that go around something dangerous unless the way around it is too long. Only looks for that way if the short one is dangerous.
 */
public class HazardPathNavigator extends PathNavigate {

	public enum Hazard {
		/** Never walks into fire, and stays away from the blocks next to it. */
		FIRE(16),
		/** For mobs that lava does not hurt. */
		LAVA(8);

		private final int cost;

		Hazard(int cost) {
			this.cost = cost;
		}
	}

	private final Hazard hazard;

	public HazardPathNavigator(EntityLiving entity, World world, Hazard hazard) {
		super(entity, world);
		this.hazard = hazard;
	}

	@Override
	public PathEntity getPathToXYZ(double x, double y, double z) {
		return canNavigate() ? findPath(MathHelper.floor_double(x) + 0.5D, (int) y + 0.5D, MathHelper.floor_double(z) + 0.5D) : null;
	}

	@Override
	public PathEntity getPathToEntityLiving(Entity target) {
		return canNavigate() ? findPath(target.posX, target.boundingBox.minY, target.posZ) : null;
	}

	/**
	 * Vanilla doesn't follow the path while the mob floats, so it would never go on to the next point.
	 */
	@Override
	public void onUpdateNavigation() {
		PathEntity path = getPath();
		if (!ConfigEntities.enableModernWalking && path != null && !path.isFinished() && !theEntity.onGround && (theEntity.isInWater() || theEntity.handleLavaMovement())) {
			PathPoint point = path.getPathPointFromIndex(path.getCurrentPathIndex());
			double reach = theEntity.width > 0.75F ? theEntity.width / 2 : 0.75F - theEntity.width / 2;
			if (Math.abs(point.xCoord + 0.5D - theEntity.posX) < reach && Math.abs(point.zCoord + 0.5D - theEntity.posZ) < reach
					&& Math.abs(point.yCoord - theEntity.boundingBox.minY) < 1) {
				path.incrementPathIndex();
			}
		}
		super.onUpdateNavigation();
	}

	private PathEntity findPath(double x, double y, double z) {
		if (ConfigEntities.enableModernWalking) {
			//Knows these hazards by itself
			return new PathFinder(worldObj, canPassOpenWoodenDoors, getCanBreakDoors(), getAvoidsWater(), canSwim).createEntityPathTo(theEntity, x, y, z, getPathSearchRange());
		}
		PathEntity path = findPath(x, y, z, false);
		int cost = path == null ? 0 : getCost(path);
		if (cost == 0) {
			return path;
		}
		PathEntity detour = findPath(x, y, z, true);
		return detour != null && detour.getCurrentPathLength() <= path.getCurrentPathLength() + cost
				&& getDistanceSqFromEnd(detour, x, y, z) <= getDistanceSqFromEnd(path, x, y, z) ? detour : path;
	}

	private PathEntity findPath(double x, double y, double z, boolean isCareful) {
		return new HazardPathFinder(isCareful).createEntityPathTo(theEntity, x, y, z, getPathSearchRange());
	}

	private int getCost(PathEntity path) {
		int cost = 0;
		for (int i = 1; i < path.getCurrentPathLength(); i++) {
			PathPoint point = path.getPathPointFromIndex(i);
			if (hazard == Hazard.FIRE ? isFireNextTo(point.xCoord, point.yCoord, point.zCoord)
					: isLava(point.xCoord, point.yCoord, point.zCoord) || isLava(point.xCoord, point.yCoord - 1, point.zCoord)) {
				cost += hazard.cost;
			}
		}
		return cost;
	}

	private static double getDistanceSqFromEnd(PathEntity path, double x, double y, double z) {
		PathPoint end = path.getFinalPathPoint();
		if (end == null) {
			return Double.MAX_VALUE;
		}
		x = MathHelper.floor_double(x) - end.xCoord;
		y = MathHelper.floor_double(y) - end.yCoord;
		z = MathHelper.floor_double(z) - end.zCoord;
		return x * x + y * y + z * z;
	}

	private boolean isLava(int x, int y, int z) {
		return worldObj.getBlock(x, y, z).getMaterial() == Material.lava;
	}

	private boolean isFire(int x, int y, int z) {
		Block block = worldObj.getBlock(x, y, z);
		if (block == Blocks.air || block == Blocks.netherrack) {
			return false;
		}
		return block.getMaterial() == Material.fire || block.getMaterial() == Material.lava || ModBlocks.MAGMA.isEnabled() && block == ModBlocks.MAGMA.get()
				|| block instanceof BlockCampfire && BlockCampfire.isLit(worldObj.getBlockMetadata(x, y, z));
	}

	private boolean isFireNextTo(int x, int y, int z) {
		for (int i = x - 1; i <= x + 1; i++) {
			for (int j = y - 1; j <= y + 1; j++) {
				for (int k = z - 1; k <= z + 1; k++) {
					if (isFire(i, j, k)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	@Override
	public boolean isSafeToStandAt(int x, int y, int z, int width, int height, int depth, Vec3 position, double directionX, double directionZ) {
		if (hazard == Hazard.FIRE) {
			int minX = x - width / 2;
			int minZ = z - depth / 2;
			for (int i = minX; i < minX + width; i++) {
				for (int k = minZ; k < minZ + depth; k++) {
					if (isFire(i, y, k) || isFire(i, y - 1, k)) {
						return false;
					}
				}
			}
		}
		return super.isSafeToStandAt(x, y, z, width, height, depth, position, directionX, directionZ);
	}

	private class HazardPathFinder extends PathFinder {

		/** Like water, it stays on top of it. */
		private static final int LIQUID = -1;
		/** What the path finder says for lava, it doesn't let anything stand in it or on it. */
		private static final int DANGEROUS = -2;
		private static final int BLOCKED = 0;
		private static final int FREE = 1;

		/** Newer versions look at this many points for each block of the range. Vanilla has no limit, which is slow if it can't get there. */
		private static final int MAX_POINTS = 16;
		private static final int CHECKS_PER_POINT = 8;

		private final boolean isCareful;
		private int checksLeft = (int) (getPathSearchRange() * MAX_POINTS * CHECKS_PER_POINT);

		private HazardPathFinder(boolean isCareful) {
			super(worldObj, canPassOpenWoodenDoors, getCanBreakDoors(), getAvoidsWater(), canSwim);
			this.isCareful = isCareful;
		}

		@Override
		public int getVerticalOffset(Entity entity, int x, int y, int z, PathPoint size) {
			if (--checksLeft < 0) {
				return BLOCKED;
			}
			int offset = super.getVerticalOffset(entity, x, y, z, size);
			if (hazard == Hazard.LAVA) {
				return offset == DANGEROUS && !isCareful ? LIQUID : offset;
			}
			if (offset < FREE) {
				return offset;
			}
			if (isCareful && isFireNextTo(x, y, z)) {
				return DANGEROUS;
			}
			for (int i = x; i < x + size.xCoord; i++) {
				for (int k = z; k < z + size.zCoord; k++) {
					for (int j = y - 1; j < y + size.yCoord; j++) {
						if (isFire(i, j, k)) {
							return DANGEROUS;
						}
					}
				}
			}
			return offset;
		}
	}
}
