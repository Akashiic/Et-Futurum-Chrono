package ganymedes01.etfuturum.entities.ai;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * For mobs that walk on lava. To them it is a solid block, and they avoid water.
 */
public class LavaWalkingPathNavigator extends PathNavigate {

	private final PathFinder pathFinder;

	public LavaWalkingPathNavigator(EntityLiving entity, World world) {
		super(entity, world);
		pathFinder = new LavaPathFinder(world);
		setAvoidsWater(true);
	}

	@Override
	public PathEntity getPathToXYZ(double x, double y, double z) {
		return canNavigate() ? pathFinder.createEntityPathTo(theEntity, MathHelper.floor_double(x), (int) y, MathHelper.floor_double(z), getPathSearchRange()) : null;
	}

	@Override
	public PathEntity getPathToEntityLiving(Entity target) {
		return canNavigate() ? pathFinder.createEntityPathTo(theEntity, target, getPathSearchRange()) : null;
	}

	@Override
	public boolean isSafeToStandAt(int x, int y, int z, int width, int height, int depth, Vec3 position, double directionX, double directionZ) {
		int minX = x - width / 2;
		int minZ = z - depth / 2;
		if (!isPositionClear(minX, y, minZ, width, height, depth, position, directionX, directionZ)) {
			return false;
		}
		for (int i = minX; i < minX + width; i++) {
			for (int j = minZ; j < minZ + depth; j++) {
				if ((i + 0.5D - position.xCoord) * directionX + (j + 0.5D - position.zCoord) * directionZ >= 0) {
					Material ground = worldObj.getBlock(i, y - 1, j).getMaterial();
					if (ground == Material.air || ground == Material.water || worldObj.getBlock(i, y, j).getMaterial().isLiquid()) {
						return false;
					}
				}
			}
		}
		return true;
	}

	private static class LavaPathFinder extends PathFinder {

		private static final int BLOCKED = 0;

		private final World world;

		private LavaPathFinder(World world) {
			super(world, true, false, true, false);
			this.world = world;
		}

		@Override
		public int getVerticalOffset(Entity entity, int x, int y, int z, PathPoint size) {
			for (int i = x; i < x + size.xCoord; i++) {
				for (int j = y; j < y + size.yCoord; j++) {
					for (int k = z; k < z + size.zCoord; k++) {
						Block block = world.getBlock(i, j, k);
						if (block.getMaterial() == Material.lava) {
							return BLOCKED;
						}
					}
				}
			}
			return super.getVerticalOffset(entity, x, y, z, size);
		}
	}
}
