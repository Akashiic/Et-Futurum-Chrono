package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIFollowSchool;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.world.World;

/**
 * A fish that swims with others of its kind. One of them leads, the others follow it.
 */
public abstract class EntitySchoolingFish extends EntityFish {

	private static final double SCHOOL_RANGE = 8;
	private static final double MAX_LEADER_DISTANCE = 11;

	private EntitySchoolingFish leader;
	private int schoolSize = 1;

	public EntitySchoolingFish(World world) {
		super(world);
		tasks.addTask(5, new EntityAIFollowSchool(this));
	}

	public boolean hasFollowers() {
		return schoolSize > 1;
	}

	public boolean hasSpaceInSchool() {
		return schoolSize < getMaxSpawnedInChunk();
	}

	public boolean canBeFollowed() {
		return hasFollowers() && hasSpaceInSchool();
	}

	public boolean isFollower() {
		// The leader can also be gone because its chunk was unloaded
		return leader != null && leader.isEntityAlive() && worldObj.getEntityByID(leader.getEntityId()) == leader;
	}

	public void follow(EntitySchoolingFish leader) {
		stopFollowing();
		this.leader = leader;
		leader.schoolSize++;
	}

	public void stopFollowing() {
		if (leader != null) {
			leader.schoolSize = Math.max(leader.schoolSize - 1, 1);
			leader = null;
		}
	}

	public boolean isNearLeader() {
		return getDistanceSqToEntity(leader) <= MAX_LEADER_DISTANCE * MAX_LEADER_DISTANCE;
	}

	public void swimToLeader() {
		if (isFollower()) {
			getNavigator().tryMoveToEntityLiving(leader, 1);
		}
	}

	@Override
	protected boolean canSwimAround() {
		return !isFollower();
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (hasFollowers() && rand.nextInt(200) == 0
				&& worldObj.getEntitiesWithinAABB(getClass(), boundingBox.expand(SCHOOL_RANGE, SCHOOL_RANGE, SCHOOL_RANGE)).size() <= 1) {
			schoolSize = 1;
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		super.onSpawnWithEgg(data);
		if (data instanceof SchoolData school) {
			if (school.leader.hasSpaceInSchool()) {
				follow(school.leader);
			}
			return data;
		}
		return new SchoolData(this);
	}

	/**
	 * The fish that spawn together form a school.
	 */
	protected static class SchoolData implements IEntityLivingData {

		private final EntitySchoolingFish leader;

		protected SchoolData(EntitySchoolingFish leader) {
			this.leader = leader;
		}
	}
}
