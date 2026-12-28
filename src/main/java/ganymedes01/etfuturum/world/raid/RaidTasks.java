package ganymedes01.etfuturum.world.raid;

import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityIllusioner;
import ganymedes01.etfuturum.entities.EntityRaider;
import ganymedes01.etfuturum.entities.OminousBanner;
import ganymedes01.etfuturum.entities.ai.LongWalk;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * What raiders do besides fighting. The tasks only run while there is a raid.
 */
public final class RaidTasks {

	private static final int BANNER_SLOT = 4;

	private RaidTasks() {
	}

	public static void add(EntityCreature entity, RaidMember member) {
		if (entity instanceof EntityRaider raider) {
			entity.tasks.addTask(1, new TakeBanner(raider, member));
		} else if (entity instanceof EntityWitch witch) {
			entity.tasks.addTask(1, new HealRaiders(witch, member));
		}
		entity.tasks.addTask(3, new WalkToVillage(entity, member));
		entity.tasks.addTask(4, new SearchVillage(entity, member));
		entity.tasks.addTask(5, new Celebrate(entity, member));
	}

	private static class WalkToVillage extends EntityAIBase {

		private static final int CHECK_INTERVAL = 20;

		private final EntityCreature entity;
		private final RaidMember member;
		private int nextCheck;

		private WalkToVillage(EntityCreature entity, RaidMember member) {
			this.entity = entity;
			this.member = member;
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return member.getOngoingRaid() != null && entity.getAttackTarget() == null && entity.ridingEntity == null && !member.isInVillage();
		}

		@Override
		public boolean continueExecuting() {
			if (member.getOngoingRaid() == null || entity.getAttackTarget() != null) {
				return false;
			}
			if (entity.ticksExisted < nextCheck) {
				return true;
			}
			nextCheck = entity.ticksExisted + CHECK_INTERVAL;
			return !member.isInVillage();
		}

		@Override
		public void updateTask() {
			if (entity.getNavigator().noPath()) {
				ChunkCoordinates center = member.getRaid().getCenter();
				Vec3 next = RandomPositionGenerator.findRandomTargetBlockTowards(entity, 15, 4, Vec3.createVectorHelper(center.posX + 0.5D, center.posY, center.posZ + 0.5D));
				if (next != null) {
					entity.getNavigator().tryMoveToXYZ(next.xCoord, next.yCoord, next.zCoord, 1);
				}
			}
		}

		@Override
		public void resetTask() {
			entity.getNavigator().clearPathEntity();
		}
	}

	/** Goes from house to house, and to where villagers work. */
	private static class SearchVillage extends EntityAIBase {

		private static final double SPEED = 1.05D;
		private static final int RANGE = 48;
		private static final int MAX_VISITED = 15;
		private static final int MAX_FAILURES = 5;
		private static final int DELAY = 10;

		private final EntityCreature entity;
		private final RaidMember member;
		private final List<ChunkCoordinates> visited = new ArrayList<>();
		private ChunkCoordinates target;
		private int failures;
		private double nearest;

		private SearchVillage(EntityCreature entity, RaidMember member) {
			this.entity = entity;
			this.member = member;
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (member.getOngoingRaid() == null || entity.getAttackTarget() != null || entity.ridingEntity != null || entity.getRNG().nextInt(DELAY) != 0) {
				return false;
			}
			target = findTarget();
			return target != null;
		}

		private ChunkCoordinates findTarget() {
			int x = MathHelper.floor_double(entity.posX);
			int y = MathHelper.floor_double(entity.posY);
			int z = MathHelper.floor_double(entity.posZ);
			List<ChunkCoordinates> places = VillagePlaces.get(entity.worldObj).getUsed(x, y, z, RANGE);
			if (ConfigMechanics.enableVillagerRoutine) {
				List<ChunkCoordinates> beds = VillagePlaces.get(entity.worldObj).find(entity.worldObj, VillagePlaces.Kind.HOME, x, y, z, RANGE);
				beds.removeIf(visited::contains);
				if (!beds.isEmpty()) {
					return beds.get(entity.getRNG().nextInt(beds.size()));
				}
			}
			Village village = entity.worldObj.villageCollectionObj.findNearestVillage(x, y, z, 0);
			if (village != null) {
				for (VillageDoorInfo door : village.getVillageDoorInfoList()) {
					places.add(new ChunkCoordinates(door.posX, door.posY, door.posZ));
				}
			}
			places.removeIf(place -> visited.contains(place) || place.getDistanceSquared(x, y, z) > RANGE * RANGE);
			if (places.isEmpty()) {
				visited.clear();
				return null;
			}
			return places.get(entity.getRNG().nextInt(places.size()));
		}

		@Override
		public void startExecuting() {
			failures = 0;
			nearest = Double.MAX_VALUE;
			walk();
		}

		private void walk() {
			if (!LongWalk.walk(entity, target, SPEED)) {
				failures++;
			}
		}

		@Override
		public boolean continueExecuting() {
			return member.getOngoingRaid() != null && entity.getAttackTarget() == null && failures < MAX_FAILURES && !hasArrived();
		}

		private boolean hasArrived() {
			double distance = entity.width + 2;
			return entity.getDistanceSq(target.posX + 0.5D, target.posY, target.posZ + 0.5D) < distance * distance;
		}

		@Override
		public void updateTask() {
			if (entity.getNavigator().noPath()) {
				double distance = entity.getDistance(target.posX + 0.5D, target.posY, target.posZ + 0.5D);
				if (distance > nearest - 1) {
					failures++;
				}
				nearest = Math.min(nearest, distance);
				walk();
			}
		}

		@Override
		public void resetTask() {
			if (failures >= MAX_FAILURES || hasArrived()) {
				visited.add(target);
				if (visited.size() > MAX_VISITED) {
					visited.remove(0);
				}
			}
			entity.getNavigator().clearPathEntity();
		}
	}

	/** For when there are no villagers left. */
	private static class Celebrate extends EntityAIBase {

		private final EntityCreature entity;
		private final RaidMember member;

		private Celebrate(EntityCreature entity, RaidMember member) {
			this.entity = entity;
			this.member = member;
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return member.getRaid() != null && member.getRaid().getStatus() == Raid.Status.LOSS && entity.getAttackTarget() == null;
		}

		@Override
		public void startExecuting() {
			setCelebrating(true);
		}

		@Override
		public void resetTask() {
			setCelebrating(false);
		}

		private void setCelebrating(boolean celebrating) {
			if (entity instanceof EntityRaider raider) {
				raider.setCelebrating(celebrating);
			}
		}

		@Override
		public void updateTask() {
			if (entity.getRNG().nextInt(100) == 0) {
				String name = EntityList.getEntityString(entity);
				name = name == null || entity instanceof EntityWitch ? "witch" : name.substring(name.lastIndexOf('.') + 1);
				entity.playSound(Reference.MCAssetVer + ":entity." + name + (entity instanceof EntityIllusioner ? ".ambient" : ".celebrate"), 1, 1);
			}
			if (entity.ridingEntity == null && entity.getRNG().nextInt(50) == 0) {
				entity.getJumpHelper().setJumping();
			}
		}
	}

	/** If the leader of a wave is dead, someone else takes its banner. */
	private static class TakeBanner extends EntityAIBase {

		private static final double SPEED = 1.15D;
		private static final int INTERVAL = 20;
		private static final int FAILURE_DELAY = 200;
		private static final double PICKUP_DISTANCE_SQ = 2;

		private final EntityRaider raider;
		private final RaidMember member;
		private EntityItem banner;
		private int nextSearch;

		private TakeBanner(EntityRaider raider, RaidMember member) {
			this.raider = raider;
			this.member = member;
			setMutexBits(1);
		}

		private boolean canTake() {
			Raid raid = member.getOngoingRaid();
			return raid != null && raider.canBeLeader() && raider.ridingEntity == null && !raider.isCaptain() && !raid.hasLeader(member.getWave());
		}

		@Override
		public boolean shouldExecute() {
			if (raider.ticksExisted < nextSearch) {
				return false;
			}
			nextSearch = raider.ticksExisted + INTERVAL;
			if (!raider.onGround || !canTake()) {
				return false;
			}
			double range = raider.getEntityAttribute(SharedMonsterAttributes.followRange).getAttributeValue();
			for (Object entity : raider.worldObj.getEntitiesWithinAABB(EntityItem.class, raider.boundingBox.expand(range, 8, range))) {
				EntityItem item = (EntityItem) entity;
				if (item.delayBeforeCanPickup <= 0 && OminousBanner.isOminous(item.getEntityItem())) {
					banner = item;
					if (raider.getNavigator().tryMoveToEntityLiving(item, SPEED)) {
						return true;
					}
					nextSearch = raider.ticksExisted + FAILURE_DELAY;
				}
			}
			return false;
		}

		@Override
		public boolean continueExecuting() {
			return banner.isEntityAlive() && canTake() && (!raider.getNavigator().noPath() || raider.getDistanceSqToEntity(banner) < PICKUP_DISTANCE_SQ);
		}

		@Override
		public void updateTask() {
			if (raider.getDistanceSqToEntity(banner) < PICKUP_DISTANCE_SQ) {
				raider.takeBanner(banner.getEntityItem().splitStack(1));
				if (banner.getEntityItem().stackSize <= 0) {
					banner.setDead();
				}
			}
		}

		@Override
		public void resetTask() {
			banner = null;
			raider.getNavigator().clearPathEntity();
		}
	}

	/** Witches throw potions at the others to heal them. */
	private static class HealRaiders extends EntityAIBase {

		private static final int COOLDOWN = 200;
		private static final int RANGE = 16;
		private static final double THROW_DISTANCE_SQ = 100;
		private static final int HEALING = 16389;
		private static final int REGENERATION = 16385;
		private static final float LOW_HEALTH = 4;

		private final EntityWitch witch;
		private final RaidMember member;
		private EntityRaider target;
		private int nextTime;

		private HealRaiders(EntityWitch witch, RaidMember member) {
			this.witch = witch;
			this.member = member;
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (witch.ticksExisted < nextTime || member.getOngoingRaid() == null || witch.getAggressive()/*drinks*/) {
				return false;
			}
			nextTime = witch.ticksExisted + 20;
			target = null;
			double closest = Double.MAX_VALUE;
			for (Object entity : witch.worldObj.getEntitiesWithinAABB(EntityRaider.class, witch.boundingBox.expand(RANGE, 4, RANGE))) {
				double distance = witch.getDistanceSqToEntity((Entity) entity);
				if (distance < closest && ((EntityRaider) entity).isRaiding() && witch.getEntitySenses().canSee((Entity) entity)) {
					closest = distance;
					target = (EntityRaider) entity;
				}
			}
			return target != null;
		}

		@Override
		public boolean continueExecuting() {
			return target != null && target.isEntityAlive() && member.getOngoingRaid() != null;
		}

		@Override
		public void updateTask() {
			witch.getLookHelper().setLookPositionWithEntity(target, 30, 30);
			if (witch.getDistanceSqToEntity(target) > THROW_DISTANCE_SQ) {
				if (witch.getNavigator().noPath() && !witch.getNavigator().tryMoveToEntityLiving(target, 1)) {
					target = null;
				}
				return;
			}
			witch.getNavigator().clearPathEntity();
			EntityPotion potion = new EntityPotion(witch.worldObj, witch, target.getHealth() <= LOW_HEALTH ? HEALING : REGENERATION);
			double x = target.posX + target.motionX - witch.posX;
			double y = target.posY + target.getEyeHeight() - 1.1D - witch.posY;
			double z = target.posZ + target.motionZ - witch.posZ;
			double distance = Math.sqrt(x * x + z * z);
			potion.setThrowableHeading(x, y + distance * 0.2D, z, distance <= 2 ? 0.45F : 0.75F, 8);
			witch.worldObj.spawnEntityInWorld(potion);
			target = null;
		}

		@Override
		public void resetTask() {
			target = null;
			nextTime = witch.ticksExisted + COOLDOWN;
		}
	}
}
