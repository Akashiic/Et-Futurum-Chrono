package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The places that belong to a villager: finding them, being around there, and sleeping.
 */
final class PlaceBehaviors {

	private static final int SEARCH_RANGE = 48;
	private static final int MAX_TRIED = 5;
	private static final int SEARCH_INTERVAL = 20;
	private static final int CHECK_RANGE = 16;
	private static final int STROLL_INTERVAL = 180;
	private static final int STROLL_TO_INTERVAL = 80;
	private static final int STROLL_TO_FARMLAND_INTERVAL = 100;
	private static final int MAX_STEP_ATTEMPTS = 1000;

	private PlaceBehaviors() {
	}

	/**
	 * Finds something that nobody uses, and that there is a way to.
	 */
	static final class FindPlace extends Behavior {

		private static final int MIN_DELAY = 40;
		private static final int MAX_DELAY = 400;

		private final VillagePlaces.Kind kind;
		private final Predicate<VillagerMind> isNeeded;
		private final Function<VillagerMind, Predicate<ChunkCoordinates>> filter;
		private final Consumer<VillagerMind> onFound;
		private final Map<ChunkCoordinates, Attempt> attempts = new HashMap<>();
		private long nextSearch;
		private ChunkCoordinates found;

		FindPlace(VillagePlaces.Kind kind, Predicate<VillagerMind> isNeeded, Function<VillagerMind, Predicate<ChunkCoordinates>> filter, Consumer<VillagerMind> onFound) {
			this.kind = kind;
			this.isNeeded = isNeeded;
			this.filter = filter;
			this.onFound = onFound;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			return false;
		}

		@Override
		boolean tryStart(VillagerMind mind, long time) {
			if (!isNeeded.test(mind) || mind.isSleeping()) {
				return false;
			} else if (nextSearch == 0) {
				nextSearch = time + 1 + mind.random.nextInt(SEARCH_INTERVAL);
				return false;
			} else if (time < nextSearch) {
				return false;
			}
			nextSearch = time + SEARCH_INTERVAL + mind.random.nextInt(SEARCH_INTERVAL);
			attempts.values().removeIf(attempt -> time - attempt.lastTime >= MAX_DELAY);
			List<ChunkCoordinates> places = findClosest(mind, kind, filter.apply(mind).and(pos -> {
				Attempt attempt = attempts.get(pos);
				return attempt == null || time >= attempt.nextTime;
			}), MAX_TRIED);
			WalkingPathFinder.Result way = VillagerWays.find(mind.villager, places, kind.reach);
			if (way != null && way.isReached()) {
				if (mind.getPlaces().claim(kind, way.target(), mind.villager)) {
					attempts.clear();
					found = way.target();
					onFound.accept(mind);
				}
			} else {
				for (ChunkCoordinates place : places) {
					Attempt attempt = attempts.computeIfAbsent(place, pos -> new Attempt());
					attempt.delay = Math.min(attempt.delay + MIN_DELAY + mind.random.nextInt(MIN_DELAY), MAX_DELAY);
					attempt.lastTime = time;
					attempt.nextTime = time + attempt.delay;
				}
			}
			return true;
		}

		private static final class Attempt {

			private long lastTime;
			private long nextTime;
			private int delay;
		}
	}

	/**
	 * @return Those that somebody else can still use, the closest first
	 */
	static List<ChunkCoordinates> findClosest(VillagerMind mind, VillagePlaces.Kind kind, Predicate<ChunkCoordinates> filter, int count) {
		ChunkCoordinates pos = mind.getBlock();
		VillagePlaces places = mind.getPlaces();
		List<ChunkCoordinates> all = places.find(mind.villager.worldObj, kind, pos.posX, pos.posY, pos.posZ, SEARCH_RANGE);
		all.sort(Comparator.comparingDouble(place -> place.getDistanceSquaredToChunkCoordinates(pos)));
		List<ChunkCoordinates> found = new ArrayList<>(count);
		for (ChunkCoordinates place : all) {
			if (places.hasSpace(kind, place, mind.villager) && filter.test(place)) {
				found.add(place);
				if (found.size() >= count) {
					break;
				}
			}
		}
		return found;
	}

	private static void rejoice(VillagerMind mind) {
		mind.villager.worldObj.setEntityState(mind.villager, (byte) 14);
	}

	static Behavior findHome() {
		FindPlace[] self = new FindPlace[1];
		self[0] = new FindPlace(VillagePlaces.Kind.HOME, mind -> mind.home == null, mind -> pos -> !VillagerMind.isBedOccupied(mind.villager.worldObj, pos), mind -> {
			mind.home = self[0].found;
			rejoice(mind);
		});
		return self[0];
	}

	static Behavior findMeetingPoint() {
		FindPlace[] self = new FindPlace[1];
		self[0] = new FindPlace(VillagePlaces.Kind.MEETING, mind -> mind.meetingPoint == null && !mind.villager.isChild(), mind -> pos -> true, mind -> {
			mind.meetingPoint = self[0].found;
			rejoice(mind);
		});
		return self[0];
	}

	static Behavior findWork() {
		FindPlace[] self = new FindPlace[1];
		self[0] = new FindPlace(VillagePlaces.Kind.WORK, mind -> {
			VillagerData data = mind.futureWorkSite == null ? VillagerData.get(mind.villager) : null;
			return data != null && data.needsWorkSite() && !mind.villager.isTrading();
		}, mind -> {
			VillagerData data = VillagerData.get(mind.villager);
			World world = mind.villager.worldObj;
			return pos -> {
				VillagerJob job = VillagerJob.byBlock(world.getBlock(pos.posX, pos.posY, pos.posZ));
				return job != null && data != null && data.canWorkAs(job);
			};
		}, mind -> mind.futureWorkSite = self[0].found);
		return self[0];
	}

	static final class GoToFutureWorkSite extends Behavior {

		private static final int DURATION = 1200;

		private final double speed;

		GoToFutureWorkSite(double speed) {
			super(DURATION, DURATION);
			this.speed = speed;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			Activity activity = mind.getActivity();
			return mind.futureWorkSite != null && (activity == Activity.IDLE || activity == Activity.WORK || activity == Activity.PLAY);
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return mind.futureWorkSite != null;
		}

		@Override
		void tick(VillagerMind mind, long time) {
			mind.lookTarget = new Target(mind.futureWorkSite);
			mind.walkTarget = new WalkTarget(mind.futureWorkSite, speed, 1);
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.forgetFutureWorkSite();
		}
	}

	/**
	 * It has arrived at its new place to work.
	 */
	static Behavior startWork() {
		return Behavior.once((mind, time) -> {
			ChunkCoordinates site = mind.futureWorkSite;
			if (site == null || !mind.isCloseTo(site, 2)) {
				return false;
			}
			VillagerData data = VillagerData.get(mind.villager);
			VillagerJob job = VillagerJob.byBlock(mind.villager.worldObj.getBlock(site.posX, site.posY, site.posZ));
			if (data != null && job != null && data.canWorkAs(job)) {
				mind.futureWorkSite = null;
				data.startWork(site, job);
			} else {
				mind.forgetFutureWorkSite();
			}
			return true;
		});
	}

	static Behavior checkHome() {
		return Behavior.once((mind, time) -> {
			if (mind.home == null || !mind.isCloseTo(mind.home, CHECK_RANGE)) {
				return false;
			}
			World world = mind.villager.worldObj;
			if (VillagePlaces.getKind(world, mind.home) != VillagePlaces.Kind.HOME || !mind.isSleeping() && VillagerMind.isBedOccupied(world, mind.home)) {
				mind.forgetHome();
			}
			return true;
		});
	}

	static Behavior checkMeetingPoint() {
		return Behavior.once((mind, time) -> {
			if (mind.meetingPoint == null || !mind.isCloseTo(mind.meetingPoint, CHECK_RANGE)) {
				return false;
			}
			if (VillagePlaces.getKind(mind.villager.worldObj, mind.meetingPoint) != VillagePlaces.Kind.MEETING) {
				mind.forgetMeetingPoint();
			}
			return true;
		});
	}

	/**
	 * Goes there, and gives the place up if it can't for too long.
	 */
	static Behavior goTo(Function<VillagerMind, ChunkCoordinates> place, Consumer<VillagerMind> forget, double speed, int closeEnough, int tooFar, int patience) {
		return Behavior.once((mind, time) -> {
			ChunkCoordinates pos = place.apply(mind);
			if (pos == null || mind.walkTarget != null) {
				return false;
			}
			if (mind.unreachableSince != VillagerMind.NEVER && time - mind.unreachableSince > patience) {
				forget.accept(mind);
				mind.unreachableSince = time;
				return true;
			}
			ChunkCoordinates self = mind.getBlock();
			int distance = WalkTarget.getManhattanDistance(pos, self);
			if (distance > tooFar) {
				for (int i = 0; i < MAX_STEP_ATTEMPTS / 10; i++) {
					ChunkCoordinates step = RandomPlaces.findTowards(mind, 15, 7, pos);
					if (step != null && WalkTarget.getManhattanDistance(step, self) <= tooFar) {
						mind.walkTarget = new WalkTarget(step, speed, closeEnough);
						return true;
					}
				}
				forget.accept(mind);
				mind.unreachableSince = time;
			} else if (distance > closeEnough) {
				mind.walkTarget = new WalkTarget(pos, speed, closeEnough);
			}
			return true;
		});
	}

	private static Behavior every(int interval, Behavior.Action condition, Consumer<VillagerMind> action) {
		long[] nextTime = {0};
		return Behavior.once((mind, time) -> {
			if (!condition.run(mind, time)) {
				return false;
			}
			if (time > nextTime[0]) {
				action.accept(mind);
				nextTime[0] = time + interval;
			}
			return true;
		});
	}

	private static Behavior.Action isWithin(Function<VillagerMind, ChunkCoordinates> place, double range) {
		return (mind, time) -> {
			ChunkCoordinates pos = place.apply(mind);
			return pos != null && mind.isCloseTo(pos, range);
		};
	}

	static Behavior strollAround(Function<VillagerMind, ChunkCoordinates> place, double speed, int range) {
		return every(STROLL_INTERVAL, isWithin(place, range), mind -> {
			ChunkCoordinates pos = RandomPlaces.findOnLand(mind, 8, 6);
			mind.walkTarget = pos == null ? null : new WalkTarget(pos, speed, 1);
		});
	}

	static Behavior strollTo(Function<VillagerMind, ChunkCoordinates> place, double speed, int closeEnough, int range) {
		return every(STROLL_TO_INTERVAL, isWithin(place, range), mind -> mind.walkTarget = new WalkTarget(place.apply(mind), speed, closeEnough));
	}

	static Behavior strollToFarmland(double speed, int closeEnough, int range) {
		Behavior.Action isWithin = isWithin(VillagerMind::getWorkSite, range);
		return every(STROLL_TO_FARMLAND_INTERVAL, (mind, time) -> !mind.farmland.isEmpty() && isWithin.run(mind, time),
				mind -> mind.walkTarget = new WalkTarget(mind.farmland.get(mind.random.nextInt(mind.farmland.size())), speed, closeEnough));
	}

	/**
	 * At night, those without a home go to any bed.
	 */
	static Behavior goToAnyHome(double speed) {
		long[] lastTime = {0};
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null || mind.home != null || time - lastTime[0] < SEARCH_INTERVAL) {
				return false;
			}
			ChunkCoordinates pos = mind.getBlock();
			List<ChunkCoordinates> beds = mind.getPlaces().find(mind.villager.worldObj, VillagePlaces.Kind.HOME, pos.posX, pos.posY, pos.posZ, SEARCH_RANGE);
			beds.sort(Comparator.comparingDouble(bed -> bed.getDistanceSquaredToChunkCoordinates(pos)));
			if (beds.isEmpty() || beds.get(0).getDistanceSquaredToChunkCoordinates(pos) <= 4) {
				return false;
			}
			lastTime[0] = time + mind.random.nextInt(SEARCH_INTERVAL);
			WalkingPathFinder.Result way = VillagerWays.find(mind.villager, beds.subList(0, Math.min(beds.size(), MAX_TRIED)), 1);
			if (way != null && way.isReached()) {
				mind.walkTarget = new WalkTarget(way.target(), speed, 1);
			}
			return true;
		});
	}

	static final class Sleep extends Behavior {

		private static final int REST_AFTER_WAKING = 100;
		private static final int REST_AFTER_STOPPING = 40;
		private static final double MIN_HEIGHT = 0.4D;
		private static final double MAX_DISTANCE = 1.14D;

		private long nextTime;

		@Override
		boolean canStart(VillagerMind mind, long time) {
			ChunkCoordinates home = mind.home;
			if (home == null || mind.villager.ridingEntity != null || !mind.isCloseTo(home, 2)) {
				return false;
			}
			long timeAwake = time - mind.getLastWoken();
			World world = mind.villager.worldObj;
			return (timeAwake <= 0 || timeAwake >= REST_AFTER_WAKING) && VillagePlaces.getKind(world, home) == VillagePlaces.Kind.HOME && !VillagerMind.isBedOccupied(world, home);
		}

		@Override
		void start(VillagerMind mind, long time) {
			if (time > nextTime) {
				mind.fallAsleep(mind.home, time);
				mind.walkTarget = null;
				mind.unreachableSince = VillagerMind.NEVER;
			}
		}

		@Override
		boolean hasTimeLimit() {
			return false;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return mind.home != null && mind.getActivity() == Activity.REST && mind.villager.boundingBox.minY > mind.home.posY + MIN_HEIGHT && mind.isCloseTo(mind.home, MAX_DISTANCE);
		}

		@Override
		void stop(VillagerMind mind, long time) {
			if (mind.isSleeping()) {
				mind.wakeUp();
				nextTime = time + REST_AFTER_STOPPING;
			}
		}
	}

	static Behavior wakeUp() {
		return Behavior.once((mind, time) -> {
			if (mind.getActivity() == Activity.REST || !mind.isSleeping()) {
				return false;
			}
			mind.wakeUp();
			return true;
		});
	}
}
