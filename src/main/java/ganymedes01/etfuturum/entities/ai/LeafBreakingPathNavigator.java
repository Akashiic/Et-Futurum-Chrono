package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * For mobs that go through leaves. They have to break them by themselves.
 */
public class LeafBreakingPathNavigator extends PathNavigate {

	private final PathFinder pathFinder;

	public LeafBreakingPathNavigator(EntityLiving entity, World world) {
		super(entity, world);
		pathFinder = new LeafPathFinder(world);
	}

	/**
	 * If it breaks leaves at the moment.
	 */
	protected boolean canBreakLeaves() {
		return true;
	}

	@Override
	public PathEntity getPathToXYZ(double x, double y, double z) {
		if (ConfigEntities.enableModernWalking || !canBreakLeaves()) {
			return super.getPathToXYZ(x, y, z);
		}
		return canNavigate() ? pathFinder.createEntityPathTo(theEntity, MathHelper.floor_double(x), (int) y, MathHelper.floor_double(z), getPathSearchRange()) : null;
	}

	@Override
	public PathEntity getPathToEntityLiving(Entity target) {
		if (ConfigEntities.enableModernWalking || !canBreakLeaves()) {
			return super.getPathToEntityLiving(target);
		}
		return canNavigate() ? pathFinder.createEntityPathTo(theEntity, target, getPathSearchRange()) : null;
	}

	private static class LeafPathFinder extends PathFinder {

		private static final int BLOCKED = 0;
		private static final int CLEAR = 1;
		private static final PathPoint ONE_BLOCK = new PathPoint(1, 1, 1);

		private final World world;

		private LeafPathFinder(World world) {
			super(world, true, false, false, true);
			this.world = world;
		}

		@Override
		public int getVerticalOffset(Entity entity, int x, int y, int z, PathPoint size) {
			int result = CLEAR;
			for (int i = x; i < x + size.xCoord; i++) {
				for (int j = y; j < y + size.yCoord; j++) {
					for (int k = z; k < z + size.zCoord; k++) {
						if (world.getBlock(i, j, k).isLeaves(world, i, j, k)) {
							continue;
						}
						int offset = super.getVerticalOffset(entity, i, j, k, ONE_BLOCK);
						if (offset <= BLOCKED) {
							return offset;
						}
						result = Math.max(result, offset);
					}
				}
			}
			return result;
		}
	}
}
