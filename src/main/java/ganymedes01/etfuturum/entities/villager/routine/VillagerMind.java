package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityDrowned;
import ganymedes01.etfuturum.entities.EntityFrostbite;
import ganymedes01.etfuturum.entities.EntityRaider;
import ganymedes01.etfuturum.entities.EntityVex;
import ganymedes01.etfuturum.entities.EntityZoglin;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.entities.villager.VillagerAccess;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.raid.Raid;
import ganymedes01.etfuturum.world.raid.Raids;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/**
 * What a villager knows, wants and does. It decides what to do by the time of the day and by what happens around it.
 * Unlike {@link VillagerData} it also belongs to villagers with professions from other mods, which live like those without a job.
 */
public final class VillagerMind implements IExtendedEntityProperties {

	static final int NEVER = Integer.MIN_VALUE;

	private static final String PROPERTIES_NAME = Reference.MOD_ID + ":villager_mind";
	private static final String TAG = "EtFuturumVillagerRoutine";

	private static final int DAY = 24000;
	private static final int SENSE_INTERVAL = 20;
	private static final int SENSE_RANGE = 16;
	private static final int CLAIM_INTERVAL = 200;
	private static final int PICKUP_INTERVAL = 10;
	private static final int WANTED_ITEM_RANGE = 4;
	private static final int FARMLAND_INTERVAL = 40;
	private static final int FARMLAND_RANGE = 4;
	private static final int FARMLAND_HEIGHT = 2;
	private static final int BED_INTERVAL = 100;
	private static final int BED_RANGE = 48;
	private static final int MAX_BEDS_TRIED = 5;
	private static final int GOLEM_SENSE_INTERVAL = 200;
	private static final int GOLEM_MEMORY = 599;
	private static final int HURT_MEMORY = 40;
	private static final int BELL_RANGE = 32;
	private static final int SWEAT_RARITY = 100;

	private static final int FOOD_TO_BREED = 12;
	private static final int FOOD_TO_SHARE = 24;
	private static final int GOSSIP_INTERVAL = 1200;
	private static final int SCHEDULE_INTERVAL = 20;

	EntityVillager villager;
	Random random;

	/* What is saved */

	final VillagerInventory inventory = new VillagerInventory();
	private int food;
	ChunkCoordinates home;
	ChunkCoordinates meetingPoint;
	private long lastSlept = -DAY;
	private long lastWoken = -DAY;
	private long lastGossip = -DAY;
	private long golemSeenUntil;
	private ChunkCoordinates bed;

	/* What it wants */

	WalkTarget walkTarget;
	Target lookTarget;
	EntityLivingBase interactionTarget;
	EntityVillager breedTarget;
	ChunkCoordinates futureWorkSite;
	ChunkCoordinates hidingPlace;
	/** Since when it finds no way to where it wants to go, or NEVER. */
	long unreachableSince = NEVER;
	long bellHeard = NEVER;

	/* What it sees */

	private List<EntityLivingBase> nearby = new ArrayList<>();
	private final Map<EntityLivingBase, Boolean> visible = new IdentityHashMap<>();
	private List<EntityVillager> visibleBabies = new ArrayList<>();
	private EntityLivingBase hostile;
	private int hostileSenseOffset;
	private EntityLivingBase attacker;
	private long hurtUntil;
	EntityItem wantedItem;
	List<ChunkCoordinates> farmland = new ArrayList<>();
	ChunkCoordinates jumpableBed;

	/* What it does */

	private Activity activity = Activity.IDLE;
	private Activity defaultActivity = Activity.IDLE;
	private long lastSchedule = NEVER;
	private Map<Activity, Behavior[]> behaviors;
	private List<Behavior> allBehaviors;
	private VillagerJob plannedJob;
	private boolean plannedAsChild;
	private boolean isLoaded;

	private VillagerMind() {
	}

	/** Only while the villager is constructed. */
	public static void register(EntityVillager villager) {
		villager.registerExtendedProperties(PROPERTIES_NAME, new VillagerMind());
	}

	/**
	 * @return null if it isn't a villager, or one of a class from another mod, or if they live like in this version
	 */
	public static VillagerMind get(Entity entity) {
		return ConfigMechanics.enableVillagerRoutine && entity instanceof EntityVillager ? (VillagerMind) entity.getExtendedProperties(PROPERTIES_NAME) : null;
	}

	@Override
	public void init(Entity entity, World world) {
		villager = (EntityVillager) entity;
		random = villager.getRNG();
	}

	VillagerJob getJob() {
		VillagerData data = VillagerData.get(villager);
		return data == null ? VillagerJob.NONE : data.getJob();
	}

	ChunkCoordinates getWorkSite() {
		VillagerData data = VillagerData.get(villager);
		return data == null ? null : data.getWorkSite();
	}

	/* Places */

	ChunkCoordinates getBlock() {
		return Target.blockOf(villager);
	}

	/**
	 * @return If the middle of the block is that close to its feet
	 */
	boolean isCloseTo(ChunkCoordinates pos, double distance) {
		return villager.getDistanceSq(pos.posX + 0.5D, pos.posY + 0.5D, pos.posZ + 0.5D) < distance * distance;
	}

	VillagePlaces getPlaces() {
		return VillagePlaces.get(villager.worldObj);
	}

	boolean isInVillage() {
		ChunkCoordinates pos = getBlock();
		return getPlaces().isVillage(pos.posX, pos.posY, pos.posZ);
	}

	Raid getRaid() {
		return Raids.getRaidOf(villager);
	}

	void forgetHome() {
		if (home != null) {
			getPlaces().release(home, villager);
			home = null;
		}
	}

	void forgetMeetingPoint() {
		if (meetingPoint != null) {
			getPlaces().release(meetingPoint, villager);
			meetingPoint = null;
		}
	}

	void forgetFutureWorkSite() {
		if (futureWorkSite != null) {
			getPlaces().release(futureWorkSite, villager);
			futureWorkSite = null;
		}
	}

	void forgetWorkSite() {
		VillagerData data = VillagerData.get(villager);
		if (data != null) {
			data.leaveWorkSite();
		}
	}

	private void renewClaims() {
		if (home != null && !getPlaces().claim(VillagePlaces.Kind.HOME, home, villager)) {
			home = null;
		}
		if (meetingPoint != null && !getPlaces().claim(VillagePlaces.Kind.MEETING, meetingPoint, villager)) {
			meetingPoint = null;
		}
	}

	/* What it sees */

	private void sense(long time) {
		double range = SENSE_RANGE;
		nearby = getEntities(EntityLivingBase.class, villager.boundingBox.expand(range, range, range));
		nearby.removeIf(entity -> entity == villager || !entity.isEntityAlive());
		nearby.sort(Comparator.comparingDouble(villager::getDistanceSqToEntity));
		visible.clear();
		visibleBabies = new ArrayList<>();
		for (EntityLivingBase entity : nearby) {
			if (entity instanceof EntityVillager other && other.isChild() && villager.isChild() && canSee(other)) {
				visibleBabies.add(other);
			}
		}
		if (attacker != null && (!attacker.isEntityAlive() || attacker.worldObj != villager.worldObj)) {
			attacker = null;
		}
		wantedItem = findWantedItem();
	}

	private void findHostile() {
		hostile = null;
		for (EntityLivingBase entity : nearby) {
			float fear = getFearRange(entity);
			if (fear > 0 && villager.getDistanceSqToEntity(entity) <= fear * fear && canSee(entity)) {
				hostile = entity;
				return;
			}
		}
	}

	@SuppressWarnings("unchecked")
	private <T extends Entity> List<T> getEntities(Class<T> type, AxisAlignedBB box) {
		return new ArrayList<>((List<T>) villager.worldObj.getEntitiesWithinAABB(type, box));
	}

	/**
	 * @return From how far away villagers run from it, 0 if they don't
	 */
	private static float getFearRange(EntityLivingBase entity) {
		if (entity instanceof EntityRaider raider) {
			return raider.getFearRange();
		} else if (entity instanceof EntityZoglin) {
			return 10;
		}
		return entity instanceof EntityZombie && !(entity instanceof EntityPigZombie) || entity instanceof EntityVex || entity instanceof EntityDrowned || entity instanceof EntityFrostbite ? 8 : 0;
	}

	/**
	 * What it found out about an entity holds for a second.
	 */
	boolean canSee(EntityLivingBase entity) {
		return !entity.isInvisible() && visible.computeIfAbsent(entity, villager::canEntityBeSeen);
	}

	/**
	 * @return The closest one that it sees, or null
	 */
	EntityLivingBase findVisible(double range, Predicate<EntityLivingBase> filter) {
		for (EntityLivingBase entity : nearby) {
			if (villager.getDistanceSqToEntity(entity) <= range * range && filter.test(entity) && entity.isEntityAlive() && canSee(entity)) {
				return entity;
			}
		}
		return null;
	}

	List<EntityVillager> getVisibleBabies() {
		return visibleBabies;
	}

	EntityLivingBase getHostile() {
		return hostile != null && hostile.isEntityAlive() ? hostile : null;
	}

	EntityLivingBase getAttacker() {
		return attacker != null && attacker.isEntityAlive() ? attacker : null;
	}

	boolean isHurt() {
		return villager.worldObj.getTotalWorldTime() < hurtUntil;
	}

	void calmDown() {
		hurtUntil = 0;
		hostile = null;
		attacker = null;
	}

	/**
	 * After it was hurt.
	 */
	public void onHurt(DamageSource source) {
		wakeUp();
		hurtUntil = villager.worldObj.getTotalWorldTime() + HURT_MEMORY;
		if (source.getEntity() instanceof EntityLivingBase living && living != villager) {
			attacker = living;
		}
	}

	private void findFarmland() {
		List<ChunkCoordinates> found = new ArrayList<>();
		ChunkCoordinates pos = getBlock();
		World world = villager.worldObj;
		for (int i = -FARMLAND_RANGE; i <= FARMLAND_RANGE; i++) {
			for (int k = -FARMLAND_RANGE; k <= FARMLAND_RANGE; k++) {
				for (int j = -FARMLAND_HEIGHT; j <= FARMLAND_HEIGHT; j++) {
					if (world.getBlock(pos.posX + i, pos.posY + j, pos.posZ + k) == Blocks.farmland) {
						found.add(new ChunkCoordinates(pos.posX + i, pos.posY + j, pos.posZ + k));
					}
				}
			}
		}
		farmland = found;
	}

	/**
	 * Only children look for beds to jump on.
	 */
	private void findJumpableBed() {
		if (jumpableBed != null && VillagePlaces.getKind(villager.worldObj, jumpableBed) == VillagePlaces.Kind.HOME) {
			return;
		}
		ChunkCoordinates pos = getBlock();
		List<ChunkCoordinates> beds = getPlaces().find(villager.worldObj, VillagePlaces.Kind.HOME, pos.posX, pos.posY, pos.posZ, BED_RANGE);
		beds.sort(Comparator.comparingDouble(bed -> bed.getDistanceSquaredToChunkCoordinates(pos)));
		WalkingPathFinder.Result way = VillagerWays.find(villager, beds.subList(0, Math.min(beds.size(), MAX_BEDS_TRIED)), 1);
		jumpableBed = way != null && way.isReached() ? way.target() : null;
	}

	/* Food and other items */

	boolean isHungry() {
		return food < FOOD_TO_BREED;
	}

	boolean canBreed() {
		return food + inventory.getFood() >= FOOD_TO_BREED && !isSleeping() && villager.getGrowingAge() == 0;
	}

	boolean hasFoodToShare() {
		return inventory.getFood() >= FOOD_TO_SHARE;
	}

	boolean wantsFood() {
		return inventory.getFood() < FOOD_TO_BREED;
	}

	/**
	 * What it takes to have a child.
	 */
	void eatAndDigest() {
		while (isHungry()) {
			ItemStack eaten = inventory.takeOne(stack -> VillagerInventory.getFoodValue(stack) > 0);
			if (eaten == null) {
				break;
			}
			food += VillagerInventory.getFoodValue(eaten);
		}
		food = Math.max(food - FOOD_TO_BREED, 0);
	}

	private boolean canPickUp(EntityItem item) {
		ItemStack stack = item.isDead ? null : item.getEntityItem();
		return stack != null && stack.stackSize > 0 && VillagerInventory.isWanted(stack, getJob()) && inventory.canAdd(stack);
	}

	private boolean isGriefingAllowed() {
		return villager.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
	}

	private EntityItem findWantedItem() {
		if (!isGriefingAllowed() || isSleeping()) {
			return null;
		}
		EntityItem closest = null;
		for (EntityItem item : getEntities(EntityItem.class, villager.boundingBox.expand(WANTED_ITEM_RANGE, WANTED_ITEM_RANGE, WANTED_ITEM_RANGE))) {
			if ((closest == null || villager.getDistanceSqToEntity(item) < villager.getDistanceSqToEntity(closest)) && villager.getDistanceSqToEntity(item) < WANTED_ITEM_RANGE * WANTED_ITEM_RANGE
					&& canPickUp(item) && villager.canEntityBeSeen(item)) {
				closest = item;
			}
		}
		return closest;
	}

	private void pickUpItems(long time) {
		if (isSleeping() || !isGriefingAllowed()) {
			return;
		}
		if (wantedItem != null && (wantedItem.isDead || !canPickUp(wantedItem))) {
			wantedItem = null;
		}
		//Close to an item it looks more often
		if (wantedItem == null && (time + villager.getEntityId()) % PICKUP_INTERVAL != 0) {
			return;
		}
		for (EntityItem item : getEntities(EntityItem.class, villager.boundingBox.expand(1, 0, 1))) {
			if (item.delayBeforeCanPickup <= 0 && canPickUp(item)) {
				ItemStack stack = item.getEntityItem();
				int count = stack.stackSize;
				inventory.add(stack);
				villager.onItemPickup(item, count - stack.stackSize);
				if (stack.stackSize <= 0) {
					item.setDead();
				}
			}
		}
	}

	/**
	 * Shows an item that isn't really there.
	 */
	void hold(ItemStack stack) {
		villager.setCurrentItemOrArmor(0, stack);
		villager.setEquipmentDropChance(0, 0);
	}

	/* Talking */

	void gossip(VillagerMind other, long time) {
		if (Math.abs(time - lastGossip) < GOSSIP_INTERVAL || Math.abs(time - other.lastGossip) < GOSSIP_INTERVAL) {
			return;
		}
		VillagerData data = VillagerData.get(villager);
		VillagerData otherData = VillagerData.get(other.villager);
		if (data != null && otherData != null) {
			data.exchangeGossips(otherData);
		}
		lastGossip = time;
		other.lastGossip = time;
		VillageGolems.callIfNeeded(this, time, VillageGolems.NEEDED_TO_TALK);
	}

	/**
	 * @return If it slept a short time ago and didn't see a golem since
	 */
	boolean wantsGolem(long time) {
		return time - lastSlept < DAY && time >= golemSeenUntil;
	}

	void rememberGolem(long time) {
		golemSeenUntil = time + GOLEM_MEMORY;
	}

	/**
	 * Somebody rang the bell there.
	 */
	public static void onBellRung(World world, int x, int y, int z) {
		if (!ConfigMechanics.enableVillagerRoutine) {
			return;
		}
		for (Object entity : world.getEntitiesWithinAABB(EntityVillager.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1).expand(BELL_RANGE, BELL_RANGE, BELL_RANGE))) {
			VillagerMind mind = get((Entity) entity);
			if (mind != null && mind.villager.isEntityAlive() && mind.isCloseTo(new ChunkCoordinates(x, y, z), BELL_RANGE)) {
				mind.bellHeard = world.getTotalWorldTime();
			}
		}
	}

	/* Sleep */

	public boolean isSleeping() {
		return bed != null && ((VillagerAccess) villager).etfuturum$isSleeping();
	}

	/**
	 * @return The bed it sleeps in, or null
	 */
	public ChunkCoordinates getBed() {
		return isSleeping() ? bed : null;
	}

	/**
	 * A bed can say that it is used when nobody is there, after a crash for example.
	 */
	static boolean isBedOccupied(World world, ChunkCoordinates pos) {
		if (!BlockBed.func_149976_c/*isOccupied*/(world.getBlockMetadata(pos.posX, pos.posY, pos.posZ))) {
			return false;
		}
		for (Object entity : world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(pos.posX, pos.posY, pos.posZ, pos.posX + 1, pos.posY + 1.5D, pos.posZ + 1))) {
			if (((EntityLivingBase) entity).isPlayerSleeping()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @return The villager that sleeps in the bed with its head there, or null
	 */
	public static VillagerMind findSleeper(World world, int x, int y, int z) {
		for (Object entity : world.getEntitiesWithinAABB(EntityVillager.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1.5D, z + 1))) {
			VillagerMind mind = get((Entity) entity);
			ChunkCoordinates bed = mind == null ? null : mind.getBed();
			if (bed != null && bed.posX == x && bed.posY == y && bed.posZ == z) {
				return mind;
			}
		}
		return null;
	}

	private void setBedOccupied(ChunkCoordinates pos, boolean isOccupied) {
		World world = villager.worldObj;
		if (world.blockExists(pos.posX, pos.posY, pos.posZ) && world.getBlock(pos.posX, pos.posY, pos.posZ) instanceof BlockBed) {
			BlockBed.func_149979_a/*setBedOccupied*/(world, pos.posX, pos.posY, pos.posZ, isOccupied);
		}
	}

	void fallAsleep(ChunkCoordinates pos, long time) {
		if (villager.ridingEntity != null) {
			villager.mountEntity(null);
		}
		bed = pos;
		setBedOccupied(pos, true);
		((VillagerAccess) villager).etfuturum$setSleeping(true);
		villager.setLocationAndAngles(pos.posX + 0.5D, pos.posY + 0.6875D, pos.posZ + 0.5D, villager.rotationYaw, 0);
		villager.motionX = 0;
		villager.motionY = 0;
		villager.motionZ = 0;
		villager.getNavigator().clearPathEntity();
		lastSlept = time;
	}

	/**
	 * Does nothing if it is awake.
	 */
	public void wakeUp() {
		if (bed == null) {
			return;
		}
		ChunkCoordinates pos = bed;
		boolean wasSleeping = isSleeping();
		bed = null;
		setBedOccupied(pos, false);
		((VillagerAccess) villager).etfuturum$setSleeping(false);
		if (wasSleeping && villager.isEntityAlive()) {
			World world = villager.worldObj;
			boolean isBed = world.getBlock(pos.posX, pos.posY, pos.posZ) instanceof BlockBed;
			ChunkCoordinates place = isBed ? BlockBed.func_149977_a/*findPlaceNextTo*/(world, pos.posX, pos.posY, pos.posZ, 0) : null;
			double x = pos.posX + 0.5D;
			double y = place == null ? pos.posY + 1.1D : place.posY + 0.1D;
			double z = pos.posZ + 0.5D;
			if (place != null) {
				x = place.posX + 0.5D;
				z = place.posZ + 0.5D;
			}
			float yaw = place == null ? villager.rotationYaw : (float) MathHelper.wrapAngleTo180_double(Math.toDegrees(Math.atan2(pos.posZ + 0.5D - z, pos.posX + 0.5D - x)) - 90);
			villager.setPositionAndUpdate(x, y, z);
			villager.rotationYaw = yaw;
			villager.rotationYawHead = yaw;
			villager.renderYawOffset = yaw;
			lastWoken = world.getTotalWorldTime();
		}
	}

	long getLastWoken() {
		return lastWoken;
	}

	/**
	 * Before it is gone for good.
	 */
	public void onDeath() {
		wakeUp();
		forgetHome();
		forgetMeetingPoint();
		forgetFutureWorkSite();
	}

	/* What it does */

	public Activity getActivity() {
		return activity;
	}

	/**
	 * @return If it has the time to give a present
	 */
	public boolean canGiveGift() {
		return !isSleeping() && (activity == Activity.IDLE || activity == Activity.WORK || activity == Activity.MEET);
	}

	void setActivity(Activity newActivity) {
		boolean isPossible = (newActivity != Activity.WORK || getWorkSite() != null) && (newActivity != Activity.MEET || meetingPoint != null);
		activity = isPossible ? newActivity : defaultActivity;
	}

	/**
	 * Also what it does when it has nothing to do.
	 */
	void setDefaultActivity(Activity newActivity) {
		defaultActivity = newActivity;
	}

	void followSchedule(long time) {
		if (Math.abs(time - lastSchedule) > SCHEDULE_INTERVAL) {
			lastSchedule = time;
			Activity scheduled = Activity.bySchedule(villager.worldObj.getWorldTime(), villager.isChild());
			if (activity != scheduled) {
				setActivity(scheduled);
			}
		}
	}

	private void plan() {
		if (allBehaviors != null) {
			stopAll();
		}
		plannedJob = getJob();
		plannedAsChild = villager.isChild();
		behaviors = new EnumMap<>(Activity.class);
		allBehaviors = new ArrayList<>();
		VillagerRoutine.plan(plannedJob, plannedAsChild, behaviors, allBehaviors);
	}

	void stopAll() {
		if (allBehaviors != null) {
			long time = villager.worldObj.getTotalWorldTime();
			for (Behavior behavior : allBehaviors) {
				behavior.doStop(this, time);
			}
		}
		walkTarget = null;
		lookTarget = null;
	}

	/**
	 * Every tick on the server, as long as nothing more important has to be done.
	 */
	void tick() {
		World world = villager.worldObj;
		long time = world.getTotalWorldTime();
		if (!isLoaded) {
			isLoaded = true;
			start(time);
		}
		if (allBehaviors == null || plannedJob != getJob() || plannedAsChild != villager.isChild()) {
			plan();
		}
		long offsetTime = time + villager.getEntityId();
		if (offsetTime % SENSE_INTERVAL == 0) {
			sense(time);
		}
		//Not at the same time as it looks around, so it takes up to two seconds to be scared
		if ((time + hostileSenseOffset) % SENSE_INTERVAL == 0) {
			findHostile();
		}
		if (offsetTime % CLAIM_INTERVAL == 0) {
			renewClaims();
		}
		if (plannedJob == VillagerJob.FARMER && offsetTime % FARMLAND_INTERVAL == 0 && activity == Activity.WORK) {
			findFarmland();
		}
		if (plannedAsChild && offsetTime % BED_INTERVAL == 0 && !isSleeping()) {
			findJumpableBed();
		}
		if (offsetTime % GOLEM_SENSE_INTERVAL == 0 && nearby.stream().anyMatch(entity -> entity instanceof EntityIronGolem && entity.isEntityAlive())) {
			rememberGolem(time);
		}
		if (random.nextInt(SWEAT_RARITY) == 0) {
			Raid raid = getRaid();
			if (raid != null && raid.isOngoing()) {
				world.setEntityState(villager, (byte) 42);
			}
		}
		pickUpItems(time);

		Behavior[] current = behaviors.get(activity);
		for (Behavior behavior : current) {
			if (!behavior.isRunning()) {
				behavior.tryStart(this, time);
				if (behaviors.get(activity) != current) {
					break;
				}
			}
		}
		for (Behavior behavior : allBehaviors) {
			if (behavior.isRunning()) {
				behavior.tickOrStop(this, time);
			}
		}
	}

	private void start(long time) {
		villager.setCurrentItemOrArmor(0, null);
		if (bed != null) {
			//It goes on sleeping, but has to lie down again
			setBedOccupied(bed, false);
			bed = null;
		}
		hostileSenseOffset = random.nextInt(SENSE_INTERVAL);
	}

	/* Saving */

	private static void save(NBTTagCompound nbt, String name, ChunkCoordinates pos) {
		if (pos != null) {
			nbt.setIntArray(name, new int[]{pos.posX, pos.posY, pos.posZ});
		}
	}

	private static ChunkCoordinates load(NBTTagCompound nbt, String name) {
		int[] pos = nbt.getIntArray(name);
		return pos.length == 3 ? new ChunkCoordinates(pos[0], pos[1], pos[2]) : null;
	}

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("Inventory", inventory.writeToNBT());
		nbt.setInteger("Food", food);
		save(nbt, "Home", home);
		save(nbt, "MeetingPoint", meetingPoint);
		save(nbt, "Bed", bed);
		nbt.setLong("LastSlept", lastSlept);
		nbt.setLong("LastWoken", lastWoken);
		nbt.setLong("LastGossip", lastGossip);
		nbt.setLong("GolemSeenUntil", golemSeenUntil);
		compound.setTag(TAG, nbt);
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		if (!compound.hasKey(TAG, Constants.NBT.TAG_COMPOUND)) {
			return;
		}
		NBTTagCompound nbt = compound.getCompoundTag(TAG);
		inventory.readFromNBT(nbt, "Inventory");
		food = nbt.getInteger("Food");
		home = load(nbt, "Home");
		meetingPoint = load(nbt, "MeetingPoint");
		bed = load(nbt, "Bed");
		lastSlept = nbt.getLong("LastSlept");
		lastWoken = nbt.getLong("LastWoken");
		lastGossip = nbt.getLong("LastGossip");
		golemSeenUntil = nbt.getLong("GolemSeenUntil");
	}

	/**
	 * @return If the block is what villagers ring and meet at
	 */
	static boolean isBell(Block block) {
		return ModBlocks.BELL.isEnabled() && block == ModBlocks.BELL.get();
	}
}
