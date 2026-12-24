package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntityRaider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

import java.util.List;

/**
 * Walks to a place far away together with the others of the patrol. The leader decides where to.
 */
public class EntityAIPatrol extends EntityAIBase {

	private static final double SPEED = 0.7D;
	private static final double LEADER_SPEED = 0.595D;
	private static final int STEP = 10;
	private static final int RANDOM_STEP = 8;
	private static final int COMPANION_RANGE = 16;
	private static final int FAILURE_COOLDOWN = 200;
	/** They don't take the direct way, but come closer in a spiral. */
	private static final double DETOUR = 0.4D;
	private static final float DETOUR_ANGLE = 90;

	private final EntityRaider mob;
	private long cooldownUntil;

	public EntityAIPatrol(EntityRaider mob) {
		this.mob = mob;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		return mob.isPatrolling() && mob.getPatrolTarget() != null && mob.getAttackTarget() == null && !(mob.riddenByEntity instanceof EntityLivingBase)
				&& mob.worldObj.getTotalWorldTime() >= cooldownUntil;
	}

	@Override
	public void updateTask() {
		if (!mob.getNavigator().noPath()) {
			return;
		}
		List<EntityRaider> companions = findCompanions();
		ChunkCoordinates target = mob.getPatrolTarget();
		if (companions.isEmpty()) {
			mob.setPatrolling(false);
		} else if (mob.isPatrolLeader() && mob.getDistanceSq(target.posX + 0.5D, mob.posY, target.posZ + 0.5D) < STEP * STEP) {
			mob.findPatrolTarget();
		} else {
			walkTowards(target, companions);
		}
	}

	private void walkTowards(ChunkCoordinates target, List<EntityRaider> companions) {
		double x = (mob.posX - target.posX - 0.5D) * DETOUR;
		double z = (mob.posZ - target.posZ - 0.5D) * DETOUR;
		float sin = MathHelper.sin(DETOUR_ANGLE);
		float cos = MathHelper.cos(DETOUR_ANGLE);
		double motionX = target.posX + 0.5D + x * cos + z * sin - mob.posX;
		double motionZ = target.posZ + 0.5D + z * cos - x * sin - mob.posZ;
		double length = Math.max(Math.sqrt(motionX * motionX + motionZ * motionZ), 1.0E-4D);
		boolean isLeader = mob.isPatrolLeader();
		ChunkCoordinates next = walkTo(mob.posX + motionX / length * STEP, mob.posZ + motionZ / length * STEP, isLeader ? LEADER_SPEED : SPEED);
		if (next == null) {
			walkTo(mob.posX + mob.getRNG().nextInt(RANDOM_STEP * 2) - RANDOM_STEP, mob.posZ + mob.getRNG().nextInt(RANDOM_STEP * 2) - RANDOM_STEP, SPEED);
			cooldownUntil = mob.worldObj.getTotalWorldTime() + FAILURE_COOLDOWN;
		} else if (isLeader) {
			for (EntityRaider companion : companions) {
				companion.setPatrolTarget(next);
			}
		}
	}

	/**
	 * @return Where it goes, or null if it can't
	 */
	private ChunkCoordinates walkTo(double targetX, double targetZ, double speed) {
		int x = MathHelper.floor_double(targetX);
		int z = MathHelper.floor_double(targetZ);
		if (!mob.worldObj.blockExists(x, 0, z)) {
			return null;
		}
		int y = mob.worldObj.getTopSolidOrLiquidBlock(x, z);
		return mob.getNavigator().tryMoveToXYZ(x, y, z, speed) ? new ChunkCoordinates(x, y, z) : null;
	}

	@SuppressWarnings("unchecked")
	private List<EntityRaider> findCompanions() {
		return mob.worldObj.selectEntitiesWithinAABB(EntityRaider.class, mob.boundingBox.expand(COMPANION_RANGE, COMPANION_RANGE, COMPANION_RANGE),
				other -> other != mob && other.isEntityAlive() && ((EntityRaider) other).canJoinPatrol());
	}
}
