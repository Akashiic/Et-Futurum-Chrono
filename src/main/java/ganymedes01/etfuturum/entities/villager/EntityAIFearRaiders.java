package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.entities.EntityRaider;
import ganymedes01.etfuturum.entities.ai.LongWalk;
import ganymedes01.etfuturum.world.raid.Raids;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Villagers run away from raiders that are close, and run around in their village while they are farther away.
 */
public class EntityAIFearRaiders extends EntityAIBase {

	private static final double SPEED = 0.6D;
	private static final double MAX_FEAR_RANGE = 15;
	private static final double FLEE_DISTANCE_SQ = 36;
	private static final int CHECK_INTERVAL = 10;
	private static final int FLEE_RANGE = 16;
	private static final int STROLL_RANGE = 10;
	private static final int HEIGHT = 7;
	private static final int ATTEMPTS = 10;

	private final EntityVillager villager;
	private EntityRaider raider;
	private int nextCheck;
	private boolean isFleeing;

	public EntityAIFearRaiders(EntityVillager villager) {
		this.villager = villager;
		setMutexBits(1);
	}

	private void findRaider() {
		nextCheck = villager.ticksExisted + CHECK_INTERVAL;
		raider = null;
		double nearest = Double.MAX_VALUE;
		for (Object entity : villager.worldObj.getEntitiesWithinAABB(EntityRaider.class, villager.boundingBox.expand(MAX_FEAR_RANGE, 4, MAX_FEAR_RANGE))) {
			EntityRaider other = (EntityRaider) entity;
			double distance = villager.getDistanceSqToEntity(other);
			float range = other.getFearRange();
			if (distance < nearest && distance < range * range && other.isEntityAlive() && villager.getEntitySenses().canSee(other)) {
				nearest = distance;
				raider = other;
			}
		}
	}

	@Override
	public boolean shouldExecute() {
		if (villager.ticksExisted >= nextCheck) {
			findRaider();
		}
		return raider != null;
	}

	@Override
	public boolean continueExecuting() {
		return shouldExecute();
	}

	@Override
	public void startExecuting() {
		villager.getNavigator().clearPathEntity();
		isFleeing = false;
	}

	@Override
	public void updateTask() {
		boolean isClose = villager.getDistanceSqToEntity(raider) < FLEE_DISTANCE_SQ;
		if (isClose && !isFleeing) {
			isFleeing = flee();
		} else if (villager.getNavigator().noPath()) {
			isFleeing = isClose && flee();
			if (!isClose) {
				stroll();
			}
		}
	}

	private boolean flee() {
		Vec3 from = Vec3.createVectorHelper(raider.posX, raider.posY, raider.posZ);
		for (int i = 0; i < ATTEMPTS; i++) {
			Vec3 target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(villager, FLEE_RANGE, HEIGHT, from);
			if (target != null && raider.getDistanceSq(target.xCoord, target.yCoord, target.zCoord) > raider.getDistanceSqToEntity(villager)) {
				return villager.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, SPEED);
			}
		}
		return false;
	}

	private void stroll() {
		VillagerData data = VillagerData.get(villager);
		ChunkCoordinates home = data == null ? null : data.getWorkSite();
		if (home != null && !Raids.isVillage(villager.worldObj, MathHelper.floor_double(villager.posX), MathHelper.floor_double(villager.posY), MathHelper.floor_double(villager.posZ))) {
			LongWalk.walk(villager, home, SPEED);
			return;
		}
		Vec3 target = RandomPositionGenerator.findRandomTarget(villager, STROLL_RANGE, HEIGHT);
		if (target != null) {
			villager.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, SPEED);
		}
	}

	@Override
	public void resetTask() {
		raider = null;
		villager.getNavigator().clearPathEntity();
	}
}
