package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Jumps in a high arc to places that the mob can't walk to. The mob must not be slowed down by the air while {@link Jumper#setLongJumping} is active.
 */
public class EntityAILongJump<T extends EntityCreature & EntityAILongJump.Jumper> extends EntityAIBase {

	private static final double GRAVITY = 0.08D;
	private static final double MAX_VELOCITY = 1.5D;
	private static final double MOMENTUM = 0.95D;
	private static final int[] ANGLES = {65, 70, 75, 80};
	private static final long PREFERRED_WEIGHT = 1L << 32;
	private static final float WALKING_DISTANCE = 8;
	private static final double PUSHED_DISTANCE = 0.05D;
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
	private double startX;
	private double startZ;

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
		if (entity.ticksExisted < nextJump || !entity.getNavigator().noPath()) {
			return false;
		}
		nextJump = entity.ticksExisted + getCooldown() / 2;
		return entity.onGround && !entity.isInWater() && !entity.isRiding() && chooseJump();
	}

	/**
	 * Any place in reach can be chosen, but those far away more often.
	 */
	private boolean chooseJump() {
		List<BlockPos> places = findPlaces();
		Random rand = entity.getRNG();
		long total = 0;
		long[] weights = new long[places.size()];
		boolean onlyPreferred = rand.nextBoolean();
		for (int i = 0; i < weights.length; i++) {
			BlockPos place = places.get(i);
			weights[i] = getWeight(place);
			if (onlyPreferred && entity.prefersToLandOn(entity.worldObj, place.getX(), place.getY() - 1, place.getZ())) {
				//They all come before the others
				weights[i] *= PREFERRED_WEIGHT;
			}
			total += weights[i];
		}
		while (total > 0) {
			long chosen = (long) (rand.nextDouble() * total);
			int index = 0;
			while (chosen >= weights[index]) {
				chosen -= weights[index++];
			}
			total -= weights[index];
			weights[index] = 0;
			target = places.get(index);
			velocity = getVelocity();
			if (velocity != null && !canWalkTo()) {
				return true;
			}
		}
		return false;
	}

	private int getWeight(BlockPos place) {
		int x = place.getX() - MathHelper.floor_double(entity.posX);
		int y = place.getY() - MathHelper.floor_double(entity.boundingBox.minY);
		int z = place.getZ() - MathHelper.floor_double(entity.posZ);
		return x * x + y * y + z * z;
	}

	private List<BlockPos> findPlaces() {
		World world = entity.worldObj;
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY);
		int z = MathHelper.floor_double(entity.posZ);
		List<BlockPos> places = new ArrayList<>();
		List<BlockPos> safePlaces = new ArrayList<>();
		for (int i = x - width; i <= x + width; i++) {
			for (int j = y - height; j <= y + height; j++) {
				for (int k = z - width; k <= z + width; k++) {
					if (i == x && k == z) {
						continue;
					}
					if (entity.canAlwaysLandOn(world, i, j, k)) {
						places.add(new BlockPos(i, j, k));
					} else if (canLandOn(world, i, j, k)) {
						safePlaces.add(new BlockPos(i, j, k));
					}
				}
			}
		}
		if (WalkingPathFinder.isUsedBy(entity)) {
			WalkingPathFinder.removeUnpleasant(entity, safePlaces);
		}
		places.addAll(safePlaces);
		return places;
	}

	private boolean canLandOn(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z).isNormalCube() && world.getBlock(x, y, z).getBlocksMovement(world, x, y, z) && entity.canLandIn(world, x, y, z);
	}

	private boolean canWalkTo() {
		if (WalkingPathFinder.isUsedBy(entity)) {
			WalkingPathFinder.Result way = WalkingPathFinder.find(entity, Collections.singletonList(new ChunkCoordinates(target.getX(), target.getY(), target.getZ())), 0, WALKING_DISTANCE, true, false, true);
			return way != null && way.isReached();
		}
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
		float scale = entity instanceof Jumper jumper ? jumper.getJumpingScale() : 1;
		AxisAlignedBB start = entity.boundingBox.contract(entity.width * (1 - scale) / 2, 0, entity.width * (1 - scale) / 2);
		start.maxY -= entity.height * (1 - scale);
		for (int i = 1; i < steps; i++) {
			double time = distance / speed * i / steps;
			AxisAlignedBB box = start.getOffsetBoundingBox(directionX * speed * time, speedUp * time - GRAVITY * time * time / 2, directionZ * speed * time);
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
		startX = entity.posX;
		startZ = entity.posZ;
		entity.getNavigator().clearPathEntity();
	}

	@Override
	public boolean continueExecuting() {
		if (jumping) {
			return ticks < 2 || !entity.onGround && !entity.isInWater() && ticks < MAX_AIR_TICKS;
		}
		//The jump was meant to begin here
		return entity.onGround && !entity.isInWater() && entity.getDistanceSq(startX, entity.posY, startZ) < PUSHED_DISTANCE * PUSHED_DISTANCE;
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
		PotionEffect boost = entity.getActivePotionEffect(Potion.jump);
		double scale = boost == null ? 1 : 1 + 0.1D * (boost.getAmplifier() + 1) / velocity.lengthVector();
		entity.motionX = velocity.xCoord * scale;
		entity.motionY = velocity.yCoord * scale;
		entity.motionZ = velocity.zCoord * scale;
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
			nextJump = entity.ticksExisted + getCooldown();
		} else {
			nextJump = entity.ticksExisted + getCooldown() / 2;
		}
	}

	public interface Jumper {

		void setLongJumping(boolean jumping);

		/**
		 * @return How large it is while it jumps, compared with how large it is otherwise
		 */
		default float getJumpingScale() {
			return 1;
		}

		/**
		 * @return If it doesn't matter to the mob what is around that place
		 */
		default boolean canAlwaysLandOn(World world, int x, int y, int z) {
			return false;
		}

		default boolean canLandIn(World world, int x, int y, int z) {
			return true;
		}

		/**
		 * @return If the mob likes to be on top of that block
		 */
		default boolean prefersToLandOn(World world, int x, int y, int z) {
			return false;
		}
	}

	/**
	 * Moves a mob in a long jump, call it instead of moveEntityWithHeading.
	 */
	public static void move(EntityCreature entity) {
		entity.moveEntity(entity.motionX, entity.motionY, entity.motionZ);
		entity.motionY -= GRAVITY;
	}
}
