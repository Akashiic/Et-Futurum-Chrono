package ganymedes01.etfuturum.entities.villager;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.ChunkCoordinates;

/**
 * Lets villagers without a place to work go to a free one.
 */
public class EntityAIFindWork extends EntityAIBase {

	private static final double SPEED = 0.6D;
	private static final float PATH_RANGE = 48;
	private static final int MIN_DELAY = 40;
	private static final int MAX_DELAY = 400;
	private static final int MAX_TIME = 1200;
	private static final double ARRIVAL_DISTANCE_SQ = 4;

	private final EntityVillager villager;
	private ChunkCoordinates site;
	private PathEntity path;
	private int cooldown;
	private int delay = MIN_DELAY;
	private int time;

	public EntityAIFindWork(EntityVillager villager) {
		this.villager = villager;
		cooldown = villager.getRNG().nextInt(MIN_DELAY);
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		if (--cooldown > 0) {
			return false;
		}
		cooldown = MIN_DELAY + villager.getRNG().nextInt(MIN_DELAY);
		VillagerData data = VillagerData.get(villager);
		if (data == null || !data.needsWorkSite() || villager.isTrading()) {
			return false;
		}
		site = VillagePlaces.get(villager.worldObj).findFreeWork(villager, data::canWorkAs);
		if (site == null) {
			return false;
		}
		if (hasArrived()) {
			//There is no path if it already stands there
			VillagePlaces.get(villager.worldObj).claim(VillagePlaces.Kind.WORK, site, villager);
			startWork();
			return false;
		}
		path = villager.worldObj.getEntityPathToXYZ(villager, site.posX, site.posY, site.posZ, PATH_RANGE, true, true, true, true);
		if (path == null || !isNextTo(path.getFinalPathPoint())) {
			//Finding no way takes the longest, so this must not happen often
			delay = Math.min(delay + MIN_DELAY + villager.getRNG().nextInt(MIN_DELAY), MAX_DELAY);
			cooldown = delay;
			return false;
		}
		delay = MIN_DELAY;
		return true;
	}

	private boolean isNextTo(PathPoint end) {
		return end != null && Math.abs(end.xCoord - site.posX) + Math.abs(end.zCoord - site.posZ) <= 1 && Math.abs(end.yCoord - site.posY) <= 1;
	}

	@Override
	public void startExecuting() {
		time = 0;
		VillagePlaces.get(villager.worldObj).claim(VillagePlaces.Kind.WORK, site, villager);
		villager.getNavigator().setPath(path, SPEED);
	}

	@Override
	public boolean continueExecuting() {
		return site != null && time < MAX_TIME && !villager.getNavigator().noPath() && VillagerData.get(villager) != null;
	}

	private boolean hasArrived() {
		return villager.getDistanceSq(site.posX + 0.5D, site.posY + 0.5D, site.posZ + 0.5D) < ARRIVAL_DISTANCE_SQ;
	}

	private void startWork() {
		VillagerData data = VillagerData.get(villager);
		VillagerJob job = VillagerJob.byBlock(villager.worldObj.getBlock(site.posX, site.posY, site.posZ));
		if (data != null && job != null && data.canWorkAs(job)) {
			data.startWork(site, job);
			site = null;
		}
	}

	@Override
	public void updateTask() {
		time++;
		if (hasArrived()) {
			startWork();
		}
	}

	@Override
	public void resetTask() {
		if (site != null) {
			VillagePlaces.get(villager.worldObj).release(site, villager);
			site = null;
		}
		path = null;
		villager.getNavigator().clearPathEntity();
	}
}
