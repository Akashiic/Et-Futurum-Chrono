package ganymedes01.etfuturum.entities.villager.routine;

import com.github.bsideup.jabel.Desugar;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.world.raid.Raid;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityWaterMob;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Which behaviors belong to which activity, and which of them come first.
 */
final class VillagerRoutine {

	private static final double SPEED = 0.5D;
	private static final double WORK_SPEED = 0.4D;
	private static final double PANIC_SPEED = SPEED * 1.5D;

	/** Lower numbers come first. */
	@Desugar
	private record Entry(int priority, Behavior behavior) {
	}

	private VillagerRoutine() {
	}

	/**
	 * @param byActivity Is filled with what to do, sorted by priority
	 * @param all        Is filled with each of them once
	 */
	static void plan(VillagerJob job, boolean isChild, Map<Activity, Behavior[]> byActivity, List<Behavior> all) {
		List<Entry> core = planCore();
		core.forEach(entry -> all.add(entry.behavior));
		for (Activity activity : Activity.values()) {
			List<Entry> entries = new ArrayList<>(plan(activity, job, isChild));
			entries.forEach(entry -> all.add(entry.behavior));
			entries.addAll(0, core);
			entries.sort((a, b) -> Integer.compare(a.priority, b.priority));
			byActivity.put(activity, entries.stream().map(Entry::behavior).toArray(Behavior[]::new));
		}
	}

	private static List<Entry> planCore() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(0, new MovementBehaviors.LookAtTarget()));
		entries.add(new Entry(0, new DangerBehaviors.Panic()));
		entries.add(new Entry(0, PlaceBehaviors.wakeUp()));
		entries.add(new Entry(0, DangerBehaviors.reactToBell()));
		entries.add(new Entry(0, DangerBehaviors.startRaid()));
		entries.add(new Entry(0, SocialBehaviors.endTrade()));
		entries.add(new Entry(1, new MovementBehaviors.MoveToTarget(150, 250)));
		entries.add(new Entry(3, new SocialBehaviors.FollowCustomer(SPEED)));
		entries.add(new Entry(5, MovementBehaviors.goToWantedItem(SPEED)));
		entries.add(new Entry(6, PlaceBehaviors.findWork()));
		entries.add(new Entry(7, new PlaceBehaviors.GoToFutureWorkSite(SPEED)));
		entries.add(new Entry(10, PlaceBehaviors.findHome()));
		entries.add(new Entry(10, PlaceBehaviors.findMeetingPoint()));
		entries.add(new Entry(10, PlaceBehaviors.startWork()));
		return entries;
	}

	private static List<Entry> plan(Activity activity, VillagerJob job, boolean isChild) {
		return switch (activity) {
			case IDLE -> planIdle();
			case WORK -> planWork(job);
			case PLAY -> planPlay();
			case MEET -> planMeet();
			case REST -> planRest();
			case PANIC -> planPanic();
			case PRE_RAID -> planPreRaid();
			case RAID -> planRaid();
			case HIDE -> planHide();
		};
	}

	private static Entry lookAround() {
		return new Entry(5, new RunOne()
				.add(8, MovementBehaviors.lookAt(8, entity -> entity instanceof EntityOcelot))
				.add(2, MovementBehaviors.lookAt(8, SocialBehaviors::isVillager))
				.add(2, MovementBehaviors.lookAt(8, SocialBehaviors::isPlayer))
				.add(1, MovementBehaviors.lookAt(8, entity -> entity instanceof EntityAnimal && !(entity instanceof EntityAxolotl)))
				.add(1, MovementBehaviors.lookAt(8, entity -> entity instanceof EntityWaterMob))
				.add(1, MovementBehaviors.lookAt(8, entity -> entity instanceof EntityAxolotl))
				.add(1, MovementBehaviors.lookAt(8, entity -> entity instanceof IMob))
				.add(2, Behavior.doNothing(30, 60)));
	}

	private static Entry lookAroundLess() {
		return new Entry(5, new RunOne()
				.add(2, MovementBehaviors.lookAt(8, SocialBehaviors::isVillager))
				.add(2, MovementBehaviors.lookAt(8, SocialBehaviors::isPlayer))
				.add(8, Behavior.doNothing(30, 60)));
	}

	private static Entry followSchedule() {
		return new Entry(99, Behavior.once((mind, time) -> {
			mind.followSchedule(time);
			return true;
		}));
	}

	private static Behavior visitCat() {
		return SocialBehaviors.interactWith(8, entity -> entity instanceof EntityOcelot, SPEED, 2);
	}

	private static Behavior visitVillager() {
		return SocialBehaviors.interactWith(8, SocialBehaviors::isVillager, SPEED, 2);
	}

	private static List<Entry> planIdle() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(2, new RunOne()
				.add(2, visitVillager())
				.add(1, SocialBehaviors.findPartner(8, SPEED, 2))
				.add(1, visitCat())
				.add(1, MovementBehaviors.stroll(SPEED))
				.add(1, MovementBehaviors.walkToLookTarget(SPEED, 2))
				.add(1, new SocialBehaviors.JumpOnBed(SPEED))
				.add(1, Behavior.doNothing(30, 60))));
		entries.add(new Entry(3, SocialBehaviors.lookAtPlayer(4)));
		entries.add(new Entry(3, new SocialBehaviors.ShowTrades()));
		entries.add(new Entry(3, new SocialBehaviors.TalkToVillager()));
		entries.add(new Entry(3, new SocialBehaviors.Breed()));
		entries.add(lookAround());
		entries.add(followSchedule());
		return entries;
	}

	private static List<Entry> planWork(VillagerJob job) {
		boolean isFarmer = job == VillagerJob.FARMER;
		List<Entry> entries = new ArrayList<>();
		entries.add(lookAroundLess());
		entries.add(new Entry(5, new RunOne()
				.add(7, new WorkBehaviors.WorkAtSite())
				.add(2, PlaceBehaviors.strollAround(VillagerMind::getWorkSite, WORK_SPEED, 4))
				.add(5, PlaceBehaviors.strollTo(VillagerMind::getWorkSite, WORK_SPEED, 1, 10))
				.add(5, PlaceBehaviors.strollToFarmland(SPEED, 1, 6))
				.add(isFarmer ? 2 : 5, new WorkBehaviors.Harvest())
				.add(isFarmer ? 4 : 7, new WorkBehaviors.UseBoneMeal())));
		entries.add(new Entry(10, new SocialBehaviors.ShowTrades()));
		entries.add(new Entry(10, SocialBehaviors.lookAtPlayer(4)));
		entries.add(new Entry(2, PlaceBehaviors.goTo(VillagerMind::getWorkSite, VillagerMind::forgetWorkSite, SPEED, 9, 100, 1200)));
		entries.add(followSchedule());
		return entries;
	}

	private static List<Entry> planPlay() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(0, new MovementBehaviors.MoveToTarget(80, 120)));
		entries.add(lookAround());
		entries.add(new Entry(5, SocialBehaviors.playTag()));
		entries.add(new Entry(5, new RunOne(mind -> mind.getVisibleBabies().isEmpty())
				.add(2, visitVillager())
				.add(1, visitCat())
				.add(1, MovementBehaviors.stroll(SPEED))
				.add(1, MovementBehaviors.walkToLookTarget(SPEED, 2))
				.add(2, new SocialBehaviors.JumpOnBed(SPEED))
				.add(2, Behavior.doNothing(20, 40))));
		entries.add(followSchedule());
		return entries;
	}

	private static List<Entry> planMeet() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(2, new RunOne()
				.add(2, PlaceBehaviors.strollAround(mind -> mind.meetingPoint, WORK_SPEED, 40))
				.add(2, SocialBehaviors.socializeAtBell())));
		entries.add(new Entry(10, new SocialBehaviors.ShowTrades()));
		entries.add(new Entry(10, SocialBehaviors.lookAtPlayer(4)));
		entries.add(new Entry(2, PlaceBehaviors.goTo(mind -> mind.meetingPoint, VillagerMind::forgetMeetingPoint, SPEED, 6, 100, 200)));
		entries.add(new Entry(3, PlaceBehaviors.checkMeetingPoint()));
		entries.add(new Entry(3, new SocialBehaviors.TalkToVillager()));
		entries.add(lookAround());
		entries.add(followSchedule());
		return entries;
	}

	private static List<Entry> planRest() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(2, PlaceBehaviors.goTo(mind -> mind.isSleeping() ? null : mind.home, VillagerMind::forgetHome, SPEED, 1, 150, 1200)));
		entries.add(new Entry(3, PlaceBehaviors.checkHome()));
		entries.add(new Entry(3, new PlaceBehaviors.Sleep()));
		entries.add(new Entry(5, new RunOne(mind -> mind.home == null)
				.add(1, PlaceBehaviors.goToAnyHome(SPEED))
				.add(4, MovementBehaviors.walkInside(SPEED))
				.add(2, MovementBehaviors.goToVillage(SPEED, 4))
				.add(2, Behavior.doNothing(20, 40))));
		entries.add(lookAroundLess());
		entries.add(followSchedule());
		return entries;
	}

	private static List<Entry> planPanic() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(0, DangerBehaviors.calmDown()));
		entries.add(new Entry(1, MovementBehaviors.fleeFrom(VillagerMind::getHostile, PANIC_SPEED, 6)));
		entries.add(new Entry(1, MovementBehaviors.fleeFrom(VillagerMind::getAttacker, PANIC_SPEED, 6)));
		entries.add(new Entry(3, MovementBehaviors.stroll(PANIC_SPEED, 2, 2)));
		entries.add(lookAroundLess());
		return entries;
	}

	private static List<Entry> planPreRaid() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(0, DangerBehaviors.ringBell()));
		entries.add(new Entry(0, new RunOne()
				.add(6, PlaceBehaviors.goTo(mind -> mind.meetingPoint, VillagerMind::forgetMeetingPoint, PANIC_SPEED, 2, 150, 200))
				.add(2, MovementBehaviors.stroll(PANIC_SPEED))));
		entries.add(lookAroundLess());
		entries.add(new Entry(99, DangerBehaviors.endRaid()));
		return entries;
	}

	private static boolean isInRaid(VillagerMind mind, Raid.Status status) {
		Raid raid = mind.getRaid();
		return raid != null && raid.getStatus() == status;
	}

	private static List<Entry> planRaid() {
		List<Entry> entries = new ArrayList<>();
		//The fireworks are up to the raid
		entries.add(new Entry(0, new RunOne(mind -> isInRaid(mind, Raid.Status.VICTORY))
				.add(5, MovementBehaviors.goOutside(SPEED))
				.add(2, MovementBehaviors.stroll(SPEED * 1.1D))));
		entries.add(new Entry(2, new RunOne(mind -> isInRaid(mind, Raid.Status.ONGOING))
				.add(1, DangerBehaviors.findHidingPlace(24, SPEED * 1.4D, 1))));
		entries.add(lookAroundLess());
		entries.add(new Entry(99, DangerBehaviors.endRaid()));
		return entries;
	}

	private static List<Entry> planHide() {
		List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(0, DangerBehaviors.hide(3)));
		entries.add(new Entry(1, DangerBehaviors.findHidingPlace(32, SPEED * 1.25D, 2)));
		entries.add(lookAroundLess());
		return entries;
	}
}
