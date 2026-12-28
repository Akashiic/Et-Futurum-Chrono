package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.blocks.BlockBell;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.world.raid.Raid;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.List;

/**
 * What villagers do when they are afraid, when the bell rings, and during raids.
 */
final class DangerBehaviors {

	private static final double SAFE_DISTANCE_SQ = 36;
	private static final int RAID_CHECK_RARITY = 20;
	private static final int RING_RARITY = 20;
	private static final double RING_DISTANCE = 3;
	private static final int HIDE_TIME = 300;
	private static final int BELL_MEMORY = 300;

	private DangerBehaviors() {
	}

	static final class Panic extends Behavior {

		private static final int GOLEM_INTERVAL = 100;

		private static boolean isAfraid(VillagerMind mind) {
			return mind.isHurt() || mind.getHostile() != null;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			return isAfraid(mind);
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return isAfraid(mind);
		}

		@Override
		void start(VillagerMind mind, long time) {
			if (mind.getActivity() != Activity.PANIC) {
				mind.villager.getNavigator().clearPathEntity();
				mind.walkTarget = null;
				mind.lookTarget = null;
				mind.breedTarget = null;
				mind.interactionTarget = null;
				mind.setActivity(Activity.PANIC);
			}
		}

		@Override
		void tick(VillagerMind mind, long time) {
			if (time % GOLEM_INTERVAL == 0) {
				VillageGolems.callIfNeeded(mind, time, VillageGolems.NEEDED_IN_PANIC);
			}
		}
	}

	static Behavior calmDown() {
		return Behavior.once((mind, time) -> {
			EntityLivingBase attacker = mind.getAttacker();
			if (!Panic.isAfraid(mind) && (attacker == null || mind.villager.getDistanceSqToEntity(attacker) > SAFE_DISTANCE_SQ)) {
				mind.calmDown();
				mind.followSchedule(time);
			}
			return true;
		});
	}

	static Behavior reactToBell() {
		return Behavior.once((mind, time) -> {
			if (mind.bellHeard == VillagerMind.NEVER) {
				return false;
			}
			if (mind.getRaid() == null) {
				mind.setActivity(Activity.HIDE);
			} else if (time - mind.bellHeard > BELL_MEMORY) {
				mind.bellHeard = VillagerMind.NEVER;
			}
			return true;
		});
	}

	static Behavior startRaid() {
		return Behavior.once((mind, time) -> {
			if (mind.random.nextInt(RAID_CHECK_RARITY) != 0) {
				return false;
			}
			Raid raid = mind.getRaid();
			if (raid != null && !raid.isStopped() && raid.getStatus() != Raid.Status.LOSS) {
				boolean isBetweenWaves = raid.isOngoing() && raid.getRaiderCount() == 0;
				Activity activity = raid.getSpawnedWaves() == 0 || isBetweenWaves ? Activity.PRE_RAID : Activity.RAID;
				mind.setDefaultActivity(activity);
				mind.setActivity(activity);
			}
			return true;
		});
	}

	static Behavior endRaid() {
		return Behavior.once((mind, time) -> {
			if (mind.random.nextInt(RAID_CHECK_RARITY) != 0) {
				return false;
			}
			Raid raid = mind.getRaid();
			if (raid == null || raid.isStopped() || raid.getStatus() == Raid.Status.LOSS) {
				mind.setDefaultActivity(Activity.IDLE);
				mind.followSchedule(time);
			}
			return true;
		});
	}

	static Behavior ringBell() {
		return Behavior.once((mind, time) -> {
			ChunkCoordinates bell = mind.meetingPoint;
			if (bell == null || mind.random.nextInt(RING_RARITY) != 0) {
				return false;
			}
			World world = mind.villager.worldObj;
			Block block = world.getBlock(bell.posX, bell.posY, bell.posZ);
			if (bell.getDistanceSquaredToChunkCoordinates(mind.getBlock()) < RING_DISTANCE * RING_DISTANCE && VillagerMind.isBell(block)) {
				((BlockBell) block).ring(world, bell.posX, bell.posY, bell.posZ);
			}
			return true;
		});
	}

	/**
	 * Goes to a bed, any will do.
	 */
	static Behavior findHidingPlace(int range, double speed, int closeEnough) {
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null) {
				return false;
			}
			ChunkCoordinates self = mind.getBlock();
			ChunkCoordinates place = null;
			List<ChunkCoordinates> beds = mind.getPlaces().find(mind.villager.worldObj, VillagePlaces.Kind.HOME, self.posX, self.posY, self.posZ, range);
			for (ChunkCoordinates bed : beds) {
				if (mind.isCloseTo(bed, closeEnough)) {
					place = bed;
					break;
				}
			}
			if (place == null) {
				place = beds.isEmpty() ? mind.home : beds.get(mind.random.nextInt(beds.size()));
			}
			if (place != null) {
				mind.villager.getNavigator().clearPathEntity();
				mind.lookTarget = null;
				mind.breedTarget = null;
				mind.interactionTarget = null;
				mind.hidingPlace = place;
				if (!mind.isCloseTo(place, closeEnough)) {
					mind.walkTarget = new WalkTarget(place, speed, closeEnough);
				}
			}
			return true;
		});
	}

	static Behavior hide(int closeEnough) {
		int[] timeHidden = {0};
		return Behavior.once((mind, time) -> {
			//Without a place to hide it comes back after a while too
			if (timeHidden[0] <= HIDE_TIME && mind.bellHeard != VillagerMind.NEVER && mind.bellHeard + BELL_MEMORY > time) {
				if (mind.hidingPlace != null && mind.hidingPlace.getDistanceSquaredToChunkCoordinates(mind.getBlock()) < closeEnough * closeEnough) {
					timeHidden[0]++;
				}
				return true;
			}
			mind.bellHeard = VillagerMind.NEVER;
			mind.hidingPlace = null;
			timeHidden[0] = 0;
			mind.followSchedule(time);
			return true;
		});
	}
}
