package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntitySulfurCube;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;

/**
 * What a cube without a block does, see {@link CubeMoveHelper}. Some tasks choose the direction, others let it move.
 */
public final class CubeTasks {

	private static final int DIRECTION = 2;
	private static final int MOVE = 5;

	private CubeTasks() {
	}

	public static void addTo(EntitySulfurCube cube) {
		cube.tasks.addTask(1, new Float(cube));
		cube.tasks.addTask(2, new Tempt(cube));
		cube.tasks.addTask(3, new SearchItems(cube));
		cube.tasks.addTask(4, new RandomDirection(cube));
		cube.tasks.addTask(5, new KeepJumping(cube));
	}

	private abstract static class CubeTask extends EntityAIBase {

		protected final EntitySulfurCube cube;

		CubeTask(EntitySulfurCube cube, int mutex) {
			this.cube = cube;
			setMutexBits(mutex);
		}

		void hurryTo(Entity target) {
			cube.faceEntity(target, 10, 10);
			cube.rotationPitch = 0;
			cube.getCubeMoveHelper().setDirection(cube.rotationYaw, true);
		}
	}

	private static class Float extends CubeTask {

		Float(EntitySulfurCube cube) {
			super(cube, MOVE);
			cube.getNavigator().setCanSwim(true);
		}

		@Override
		public boolean shouldExecute() {
			return cube.isInWater() || cube.handleLavaMovement();
		}

		@Override
		public void updateTask() {
			if (cube.getRNG().nextFloat() < 0.8F) {
				cube.getJumpHelper().setJumping();
			}
			cube.getCubeMoveHelper().setMoving(1.2D);
		}
	}

	/**
	 * Adults like blocks, babies like slime balls.
	 */
	private static class Tempt extends CubeTask {

		private static final double RANGE = 8;
		private static final int COOLDOWN = 100;

		private EntityPlayer player;
		private int nextTime;

		Tempt(EntitySulfurCube cube) {
			super(cube, DIRECTION);
		}

		@Override
		public boolean shouldExecute() {
			if (cube.ticksExisted < nextTime) {
				return false;
			}
			player = cube.worldObj.getClosestPlayerToEntity(cube, RANGE);
			return player != null && isTempting();
		}

		@Override
		public boolean continueExecuting() {
			return player.isEntityAlive() && cube.getDistanceSqToEntity(player) < RANGE * RANGE && isTempting();
		}

		private boolean isTempting() {
			return player.getHeldItem() != null && cube.isTemptedBy(player.getHeldItem());
		}

		@Override
		public void updateTask() {
			if (cube.getDistanceSqToEntity(player) >= 1) {
				hurryTo(player);
			}
		}

		@Override
		public void resetTask() {
			player = null;
			nextTime = cube.ticksExisted + COOLDOWN;
		}
	}

	private static class SearchItems extends CubeTask {

		private static final double RANGE = 8;
		private static final int INTERVAL = 10;

		private EntityItem item;
		private int nextTime;

		SearchItems(EntitySulfurCube cube) {
			super(cube, DIRECTION);
		}

		@Override
		public boolean shouldExecute() {
			if (cube.ticksExisted < nextTime || !cube.canPickUpBlocks()) {
				return false;
			}
			nextTime = cube.ticksExisted + INTERVAL;
			item = null;
			double nearest = Double.MAX_VALUE;
			for (Object entity : cube.worldObj.getEntitiesWithinAABB(EntityItem.class, cube.boundingBox.expand(RANGE, RANGE, RANGE))) {
				double distance = cube.getDistanceSqToEntity((EntityItem) entity);
				if (distance < nearest && EntitySulfurCube.canAbsorb((EntityItem) entity)) {
					nearest = distance;
					item = (EntityItem) entity;
				}
			}
			return item != null;
		}

		@Override
		public boolean continueExecuting() {
			return cube.canPickUpBlocks() && item.isEntityAlive() && cube.getDistanceSqToEntity(item) < 4 * RANGE * RANGE;
		}

		@Override
		public void updateTask() {
			hurryTo(item);
		}

		@Override
		public void resetTask() {
			item = null;
		}
	}

	private static class RandomDirection extends CubeTask {

		private int yaw;
		private int time;

		RandomDirection(EntitySulfurCube cube) {
			super(cube, DIRECTION);
		}

		@Override
		public boolean shouldExecute() {
			return cube.onGround || cube.isInWater() || cube.handleLavaMovement();
		}

		@Override
		public void updateTask() {
			if (--time <= 0) {
				time = 40 + cube.getRNG().nextInt(60);
				yaw = cube.getRNG().nextInt(360);
			}
			cube.getCubeMoveHelper().setDirection(yaw, false);
		}
	}

	private static class KeepJumping extends CubeTask {

		KeepJumping(EntitySulfurCube cube) {
			super(cube, MOVE);
		}

		@Override
		public boolean shouldExecute() {
			return !cube.isRiding();
		}

		@Override
		public void updateTask() {
			if (cube.ticksExisted % 2 == 0) {
				cube.getCubeMoveHelper().setMoving(1);
			}
		}
	}
}
