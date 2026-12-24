package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntitySchoolingFish;
import net.minecraft.entity.ai.EntityAIBase;

import java.util.ArrayList;
import java.util.List;

/**
 * Gathers fish of the same kind into schools, and follows the fish that leads one.
 */
public class EntityAIFollowSchool extends EntityAIBase {

	private static final double SEARCH_RANGE = 8;
	/** In runs of the tasks, which happen every third tick. */
	private static final int SEARCH_INTERVAL = 67;
	private static final int PATH_INTERVAL = 10;

	private final EntitySchoolingFish fish;
	private int nextSearch;
	private int nextPath;

	public EntityAIFollowSchool(EntitySchoolingFish fish) {
		this.fish = fish;
		setMutexBits(1);
		delaySearch();
	}

	private void delaySearch() {
		nextSearch = SEARCH_INTERVAL + fish.getRNG().nextInt(7);
	}

	@Override
	public boolean shouldExecute() {
		if (fish.hasFollowers()) {
			return false;
		}
		if (fish.isFollower()) {
			return true;
		}
		if (nextSearch > 0) {
			nextSearch--;
			return false;
		}
		delaySearch();
		formSchool();
		return fish.isFollower();
	}

	@SuppressWarnings("unchecked")
	private void formSchool() {
		List<EntitySchoolingFish> found = (List<EntitySchoolingFish>) (List<?>) fish.worldObj.getEntitiesWithinAABB(fish.getClass(),
				fish.boundingBox.expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE));
		EntitySchoolingFish leader = fish;
		List<EntitySchoolingFish> loners = new ArrayList<>();
		for (EntitySchoolingFish other : found) {
			if (other.canBeFollowed()) {
				leader = other;
			} else if (!other.isFollower() && !other.hasFollowers()) {
				loners.add(other);
			}
		}
		for (EntitySchoolingFish loner : loners) {
			if (loner != leader && leader.hasSpaceInSchool()) {
				loner.follow(leader);
			}
		}
	}

	@Override
	public boolean continueExecuting() {
		return fish.isFollower() && fish.isNearLeader();
	}

	@Override
	public void startExecuting() {
		nextPath = 0;
	}

	@Override
	public void resetTask() {
		fish.stopFollowing();
	}

	@Override
	public void updateTask() {
		if (--nextPath <= 0) {
			nextPath = PATH_INTERVAL;
			fish.swimToLeader();
		}
	}
}
