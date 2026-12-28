package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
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
 * For animals of the mountains. They walk like other animals, but never into powder snow or over it. They avoid water too.
 */
public class PowderSnowAvoidingPathNavigator extends PathNavigate {

	private final PathFinder pathFinder;

	public PowderSnowAvoidingPathNavigator(EntityLiving entity, World world) {
		super(entity, world);
		pathFinder = ConfigEntities.enableModernWalking ? new PathFinder(world, true, false, true, true) : new SnowPathFinder(world);
		setAvoidsWater(true);
	}

	private static boolean isPowderSnow(World world, int x, int y, int z) {
		return ModBlocks.POWDER_SNOW.isEnabled() && world.getBlock(x, y, z) == ModBlocks.POWDER_SNOW.get();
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
		for (int i = minX; i < minX + width; i++) {
			for (int j = minZ; j < minZ + depth; j++) {
				if (isPowderSnow(worldObj, i, y - 1, j) || isPowderSnow(worldObj, i, y, j)) {
					return false;
				}
			}
		}
		return super.isSafeToStandAt(x, y, z, width, height, depth, position, directionX, directionZ);
	}

	private static class SnowPathFinder extends PathFinder {

		/**
		 * What the path finder says for lava, it doesn't let anything stand in it or on it.
		 */
		private static final int DANGEROUS = -2;

		private final World world;

		private SnowPathFinder(World world) {
			super(world, true, false, true, true);
			this.world = world;
		}

		@Override
		public int getVerticalOffset(Entity entity, int x, int y, int z, PathPoint size) {
			for (int i = x; i < x + size.xCoord; i++) {
				for (int j = y; j < y + size.yCoord; j++) {
					for (int k = z; k < z + size.zCoord; k++) {
						if (isPowderSnow(world, i, j, k)) {
							return DANGEROUS;
						}
					}
				}
			}
			return super.getVerticalOffset(entity, x, y, z, size);
		}
	}
}
