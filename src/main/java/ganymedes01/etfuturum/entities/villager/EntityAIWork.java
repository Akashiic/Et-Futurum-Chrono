package ganymedes01.etfuturum.entities.villager;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ChunkCoordinates;

/**
 * Lets villagers go to the place where they work and stay there for a while. What they do there is in {@link VillagerData}.
 */
public class EntityAIWork extends EntityAIBase {

	private static final double SPEED = 0.5D;
	private static final double WORK_DISTANCE_SQ = 2.9D;
	private static final double FAR_DISTANCE_SQ = 64;
	private static final int CHANCE = 200;
	private static final int FAR_CHANCE = 40;
	private static final int MIN_TIME = 100;
	private static final int TIME_RANGE = 200;
	private static final int PATH_INTERVAL = 40;
	private static final int MAX_WALK_TIME = 600;

	private final EntityVillager villager;
	private ChunkCoordinates site;
	private int workTime;
	private int walkTime;

	public EntityAIWork(EntityVillager villager) {
		this.villager = villager;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		VillagerData data = VillagerData.get(villager);
		site = data == null ? null : data.getWorkSite();
		return site != null && data.isWorkTime() && !villager.isChild() && villager.getRNG().nextInt(getDistanceSq() > FAR_DISTANCE_SQ ? FAR_CHANCE : CHANCE) == 0;
	}

	private double getDistanceSq() {
		return villager.getDistanceSq(site.posX + 0.5D, site.posY + 0.5D, site.posZ + 0.5D);
	}

	@Override
	public void startExecuting() {
		workTime = MIN_TIME + villager.getRNG().nextInt(TIME_RANGE);
		walkTime = 0;
	}

	@Override
	public boolean continueExecuting() {
		VillagerData data = VillagerData.get(villager);
		return workTime > 0 && walkTime < MAX_WALK_TIME && data != null && data.getWorkSite() == site;
	}

	@Override
	public void updateTask() {
		if (getDistanceSq() > WORK_DISTANCE_SQ) {
			if (walkTime++ % PATH_INTERVAL == 0 && !villager.getNavigator().tryMoveToXYZ(site.posX + 0.5D, site.posY, site.posZ + 0.5D, SPEED)) {
				workTime = 0;
			}
		} else {
			workTime--;
			villager.getNavigator().clearPathEntity();
			villager.getLookHelper().setLookPosition(site.posX + 0.5D, site.posY + 0.5D, site.posZ + 0.5D, 10, villager.getVerticalFaceSpeed());
		}
	}

	@Override
	public void resetTask() {
		villager.getNavigator().clearPathEntity();
	}
}
