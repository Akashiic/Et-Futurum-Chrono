package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Jumps in a high arc to places that the mob can't walk to. The mob must not be slowed down by the air while {@link Jumper#setLongJumping} is active.
 */
public class EntityAILongJump<T extends EntityCreature & EntityAILongJump.Jumper> extends EntityAIBase {

	private static final double GRAVITY = 0.08D;
	private static final double MAX_VELOCITY = 1.5D;
	private static final double MOMENTUM = 0.95D;
	private static final int[] ANGLES = {65, 70, 75, 80};
	private static final int TRIES = 20;
	private static final int PREPARE_TICKS = 40;
	private static final int MAX_AIR_TICKS = 100;

	private final T entity;
	private final int minCooldown;
	private final int maxCooldown;
	private final int width;
	private final int height;
	private int nextJump;
	private int ticks;
	private boolean jumping;
	private BlockPos target;
	private Vec3 velocity;

	public EntityAILongJump(T entity, int minCooldown, int maxCooldown, int width, int height) {
		this.entity = entity;
		this.minCooldown = minCooldown;
		this.maxCooldown = maxCooldown;
		this.width = width;
		this.height = height;
		nextJump = getCooldown();
		setMutexBits(7);
	}

	private int getCooldown() {
		return minCooldown + entity.getRNG().nextInt(maxCooldown - minCooldown + 1);
	}

	@Override
	public boolean shouldExecute() {
		if (entity.ticksExisted < nextJump) {
			return false;
		}
		nextJump = entity.ticksExisted + getCooldown() / 2;
		return entity.onGround && !entity.isInWater() && !entity.isRiding() && chooseJump();
	}

	private boolean chooseJump() {
		Random rand = entity.getRNG();
		boolean onlyPreferred = rand.nextBoolean();
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY);
		int z = MathHelper.floor_double(entity.posZ);
		for (int i = 0; i < TRIES; i++) {
			int offsetX = rand.nextInt(2 * width + 1) - width;
			int offsetZ = rand.nextInt(2 * width + 1) - width;
			if (offsetX == 0 && offsetZ == 0) {
				continue;
			}
			for (int offsetY = height; offsetY >= -height; offsetY--) {
				target = new BlockPos(x + offsetX, y + offsetY, z + offsetZ);
				boolean preferred = entity.prefersToLandOn(entity.worldObj, target.getX(), target.getY(), target.getZ());
				if (preferred || !onlyPreferred && canLandOn(entity.worldObj, target.getX(), target.getY(), target.getZ())) {
					velocity = getVelocity();
					if (velocity != null && !canWalkTo()) {
						return true;
					}
				}
			}
		}
		return false;
	}

	public static boolean canLandOn(World world, int x, int y, int z) {
		return world.isAirBlock(x, y, z) && world.isAirBlock(x, y + 1, z) && world.getBlock(x, y - 1, z).isNormalCube();
	}

	private boolean canWalkTo() {
		PathEntity path = entity.getNavigator().getPathToXYZ(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
		if (path == null) {
			return false;
		}
		PathPoint end = path.getFinalPathPoint();
		return end.xCoord == target.getX() && end.yCoord == target.getY() && end.zCoord == target.getZ();
	}

	private Vec3 getVelocity() {
		int first = entity.getRNG().nextInt(ANGLES.length);
		for (int i = 0; i < ANGLES.length; i++) {
			Vec3 result = getVelocity(entity, target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D, ANGLES[(first + i) % ANGLES.length], MAX_VELOCITY, true);
			if (result != null) {
				return result;
			}
		}
		return null;
	}

	/**
	 * @param angle    How steep the jump is, in degrees
	 * @param needsWay If the mob must not touch a block before it arrives
	 * @return The motion that takes the mob to the position, or null if it can't get there
	 */
	public static Vec3 getVelocity(EntityCreature entity, double targetX, double targetY, double targetZ, int angle, double maxVelocity, boolean needsWay) {
		double x = targetX - entity.posX;
		double y = targetY - entity.boundingBox.minY;
		double z = targetZ - entity.posZ;
		double distance = Math.sqrt(x * x + z * z) - 0.5D;
		if (distance <= 0) {
			return null;
		}
		double directionX = x / (distance + 0.5D);
		double directionZ = z / (distance + 0.5D);
		double radians = Math.toRadians(angle);
		double cos = Math.cos(radians);
		double velocitySquared = distance * distance * GRAVITY / (distance * Math.sin(2 * radians) - 2 * y * cos * cos);
		if (!(velocitySquared >= 0 && velocitySquared <= maxVelocity * maxVelocity)) {
			return null;
		}
		double speed = Math.sqrt(velocitySquared);
		if (needsWay && !isWayFree(entity, directionX, directionZ, distance, speed * cos, speed * Math.sin(radians))) {
			return null;
		}
		return Vec3.createVectorHelper(directionX * speed * cos * MOMENTUM, speed * Math.sin(radians) * MOMENTUM, directionZ * speed * cos * MOMENTUM);
	}

	private static boolean isWayFree(EntityCreature entity, double directionX, double directionZ, double distance, double speed, double speedUp) {
		int steps = MathHelper.ceiling_double_int(distance / speed) * 2;
		for (int i = 1; i < steps; i++) {
			double time = distance / speed * i / steps;
			AxisAlignedBB box = entity.boundingBox.getOffsetBoundingBox(directionX * speed * time, speedUp * time - GRAVITY * time * time / 2, directionZ * speed * time);
			if (!entity.worldObj.func_147461_a/*getCollidingBlockBounds*/(box).isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void startExecuting() {
		ticks = 0;
		jumping = false;
		entity.getNavigator().clearPathEntity();
	}

	@Override
	public boolean continueExecuting() {
		return jumping ? ticks < 2 || !entity.onGround && !entity.isInWater() && ticks < MAX_AIR_TICKS : entity.onGround && !entity.isInWater();
	}

	@Override
	public boolean isInterruptible() {
		return !jumping;
	}

	@Override
	public void updateTask() {
		ticks++;
		entity.getLookHelper().setLookPosition(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D, 45, 90);
		if (!jumping) {
			entity.rotationYaw = entity.renderYawOffset = entity.rotationYawHead;
			if (ticks >= PREPARE_TICKS) {
				jump();
			}
		}
	}

	private void jump() {
		jumping = true;
		ticks = 0;
		entity.setLongJumping(true);
		entity.onGround = false;
		entity.motionX = velocity.xCoord;
		entity.motionY = velocity.yCoord;
		entity.motionZ = velocity.zCoord;
		entity.isAirBorne = true;
	}

	@Override
	public void resetTask() {
		if (jumping) {
			if (entity.onGround) {
				entity.motionX *= 0.1D;
				entity.motionZ *= 0.1D;
			}
			entity.setLongJumping(false);
			jumping = false;
		}
		nextJump = entity.ticksExisted + getCooldown();
	}

	public interface Jumper {

		void setLongJumping(boolean jumping);

		/**
		 * @return If the mob likes to be at that position, above the block it lands on or in it
		 */
		boolean prefersToLandOn(World world, int x, int y, int z);
	}

	/**
	 * Moves a mob in a long jump, call it instead of moveEntityWithHeading.
	 */
	public static void move(EntityCreature entity) {
		entity.moveEntity(entity.motionX, entity.motionY, entity.motionZ);
		entity.motionY -= GRAVITY;
	}
}
