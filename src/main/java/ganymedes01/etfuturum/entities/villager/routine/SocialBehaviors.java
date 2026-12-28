package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.entities.villager.VillagerAccess;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * What villagers do with each other and with players.
 */
final class SocialBehaviors {

	private static final double SPEED = 0.5D;
	private static final double TALK_DISTANCE_SQ = 5;

	private SocialBehaviors() {
	}

	static boolean isVillager(EntityLivingBase entity) {
		return VillagerMind.get(entity) != null;
	}

	static boolean isPlayer(EntityLivingBase entity) {
		return entity instanceof EntityPlayer;
	}

	private static void lookAndWalkTo(VillagerMind mind, EntityLivingBase entity, double speed, int closeEnough) {
		mind.lookTarget = new Target(entity);
		mind.walkTarget = new WalkTarget(mind.lookTarget, speed, closeEnough);
	}

	private static void approachEachOther(VillagerMind mind, VillagerMind other) {
		lookAndWalkTo(mind, other.villager, SPEED, 2);
		lookAndWalkTo(other, mind.villager, SPEED, 2);
	}

	static Behavior interactWith(double range, Predicate<EntityLivingBase> filter, double speed, int closeEnough) {
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null) {
				return false;
			}
			EntityLivingBase entity = mind.findVisible(range, filter);
			if (entity == null) {
				return false;
			}
			mind.interactionTarget = entity;
			lookAndWalkTo(mind, entity, speed, closeEnough);
			return true;
		});
	}

	static Behavior findPartner(double range, double speed, int closeEnough) {
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null || !mind.canBreed()) {
				return false;
			}
			EntityLivingBase entity = mind.findVisible(range, other -> {
				VillagerMind otherMind = VillagerMind.get(other);
				return otherMind != null && otherMind.canBreed();
			});
			if (entity == null) {
				return false;
			}
			mind.breedTarget = (EntityVillager) entity;
			lookAndWalkTo(mind, entity, speed, closeEnough);
			return true;
		});
	}

	static Behavior lookAtPlayer(double range) {
		return Behavior.once((mind, time) -> {
			EntityLivingBase player = mind.interactionTarget == null ? mind.findVisible(range, SocialBehaviors::isPlayer) : null;
			if (player == null) {
				return false;
			}
			mind.interactionTarget = player;
			mind.lookTarget = new Target(player);
			return true;
		});
	}

	/**
	 * Talks to the other villager that it went to, and shares food and what the other one needs.
	 */
	static final class TalkToVillager extends Behavior {

		private static final double THROW_SPEED = 0.3D;
		private static final int WHEAT_TO_KEEP = 32;

		private static VillagerMind getOther(VillagerMind mind) {
			EntityLivingBase target = mind.interactionTarget;
			return target != null && target.isEntityAlive() && target.worldObj == mind.villager.worldObj && mind.canSee(target) ? VillagerMind.get(target) : null;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			//If there is nobody to talk to it ends at once, which makes it forget who it is interested in
			return true;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return getOther(mind) != null;
		}

		@Override
		void start(VillagerMind mind, long time) {
			VillagerMind other = getOther(mind);
			if (other != null) {
				approachEachOther(mind, other);
			}
		}

		@Override
		void tick(VillagerMind mind, long time) {
			VillagerMind other = getOther(mind);
			if (mind.villager.getDistanceSqToEntity(other.villager) > TALK_DISTANCE_SQ) {
				return;
			}
			approachEachOther(mind, other);
			mind.gossip(other, time);
			boolean isFarmer = mind.getJob() == VillagerJob.FARMER;
			if (mind.hasFoodToShare() && (isFarmer || other.wantsFood())) {
				share(mind, other, stack -> VillagerInventory.getFoodValue(stack) > 0);
			}
			if (isFarmer && mind.inventory.count(stack -> stack.getItem() == Items.wheat) > WHEAT_TO_KEEP) {
				share(mind, other, stack -> stack.getItem() == Items.wheat);
			}
			VillagerJob otherJob = other.getJob();
			if (otherJob != mind.getJob()) {
				share(mind, other, stack -> VillagerInventory.isRequested(stack, otherJob) && !VillagerInventory.isRequested(stack, mind.getJob()));
			}
		}

		private static void share(VillagerMind mind, VillagerMind other, Predicate<ItemStack> filter) {
			ItemStack stack = mind.inventory.takeHalfStack(filter);
			if (stack == null) {
				return;
			}
			EntityVillager from = mind.villager;
			EntityVillager to = other.villager;
			EntityItem item = new EntityItem(from.worldObj, from.posX, from.boundingBox.minY + from.getEyeHeight() - 0.3D, from.posZ, stack);
			double x = to.posX - from.posX;
			double y = to.boundingBox.minY - from.boundingBox.minY;
			double z = to.posZ - from.posZ;
			double length = Math.max(Math.sqrt(x * x + y * y + z * z), 1.0E-4D);
			item.motionX = x / length * THROW_SPEED;
			item.motionY = y / length * THROW_SPEED;
			item.motionZ = z / length * THROW_SPEED;
			item.delayBeforeCanPickup = 10;
			from.worldObj.spawnEntityInWorld(item);
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.interactionTarget = null;
		}
	}

	/**
	 * Two villagers with enough food get a child if there is a free bed for it.
	 */
	static final class Breed extends Behavior {

		private static final int DURATION = 350;
		private static final int MIN_TIME = 275;
		private static final int TIME_RANGE = 50;
		private static final int HEARTS_INTERVAL = 35;
		private static final int PARENT_REST = 6000;
		private static final int CHILDHOOD = -24000;
		private static final int MAX_BEDS = 32;

		private long birthTime;

		Breed() {
			super(DURATION, DURATION);
		}

		private static VillagerMind getPartner(VillagerMind mind) {
			EntityVillager target = mind.breedTarget;
			return target != null && target.isEntityAlive() && target.worldObj == mind.villager.worldObj && mind.canSee(target) ? VillagerMind.get(target) : null;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			VillagerMind partner = getPartner(mind);
			return partner != null && mind.canBreed() && partner.canBreed();
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return time <= birthTime && canStart(mind, time);
		}

		@Override
		void start(VillagerMind mind, long time) {
			VillagerMind partner = getPartner(mind);
			approachEachOther(mind, partner);
			showBoth(mind, partner, (byte) 12);
			birthTime = time + MIN_TIME + mind.random.nextInt(TIME_RANGE);
		}

		private static void showBoth(VillagerMind mind, VillagerMind partner, byte state) {
			mind.villager.worldObj.setEntityState(partner.villager, state);
			mind.villager.worldObj.setEntityState(mind.villager, state);
		}

		@Override
		void tick(VillagerMind mind, long time) {
			VillagerMind partner = getPartner(mind);
			if (mind.villager.getDistanceSqToEntity(partner.villager) > TALK_DISTANCE_SQ) {
				return;
			}
			approachEachOther(mind, partner);
			if (time >= birthTime) {
				mind.eatAndDigest();
				partner.eatAndDigest();
				giveBirth(mind, partner);
			} else if (mind.random.nextInt(HEARTS_INTERVAL) == 0) {
				showBoth(mind, partner, (byte) 12);
			}
		}

		private static void giveBirth(VillagerMind mind, VillagerMind partner) {
			World world = mind.villager.worldObj;
			List<ChunkCoordinates> beds = PlaceBehaviors.findClosest(mind, VillagePlaces.Kind.HOME, pos -> !pos.equals(mind.home) && !VillagerMind.isBedOccupied(world, pos), MAX_BEDS);
			WalkingPathFinder.Result way = VillagerWays.find(mind.villager, beds, 1);
			if (way == null || !way.isReached()) {
				showBoth(mind, partner, (byte) 13);
				return;
			}
			EntityVillager child = mind.villager.createChild(partner.villager);
			VillagerMind childMind = child == null ? null : VillagerMind.get(child);
			if (childMind == null) {
				return;
			}
			mind.villager.setGrowingAge(PARENT_REST);
			partner.villager.setGrowingAge(PARENT_REST);
			child.setGrowingAge(CHILDHOOD);
			child.setLocationAndAngles(mind.villager.posX, mind.villager.posY, mind.villager.posZ, 0, 0);
			VillagerData.inheritBiome(child, mind.villager, partner.villager);
			if (world.spawnEntityInWorld(child)) {
				world.setEntityState(child, (byte) 12);
				if (mind.getPlaces().claim(VillagePlaces.Kind.HOME, way.target(), child)) {
					childMind.home = way.target();
				}
			}
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.breedTarget = null;
		}
	}

	static Behavior socializeAtBell() {
		return Behavior.once((mind, time) -> {
			if (mind.meetingPoint == null || mind.interactionTarget != null || mind.random.nextInt(100) != 0 || !mind.isCloseTo(mind.meetingPoint, 4)) {
				return false;
			}
			if (mind.findVisible(16, SocialBehaviors::isVillager) == null) {
				return false;
			}
			EntityLivingBase other = mind.findVisible(Math.sqrt(32), SocialBehaviors::isVillager);
			if (other != null) {
				mind.interactionTarget = other;
				lookAndWalkTo(mind, other, 0.3D, 1);
			}
			return true;
		});
	}

	/* Players */

	/**
	 * Stays with who trades with it, and ends that when the other one is too far away.
	 */
	static final class FollowCustomer extends Behavior {

		private static final double RANGE_SQ = 16;

		private final double speed;

		FollowCustomer(double speed) {
			this.speed = speed;
		}

		@Override
		boolean hasTimeLimit() {
			return false;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			EntityVillager villager = mind.villager;
			EntityPlayer customer = villager.getCustomer();
			return customer != null && !villager.isInWater() && !villager.velocityChanged && villager.getDistanceSqToEntity(customer) <= RANGE_SQ;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return canStart(mind, time);
		}

		@Override
		void start(VillagerMind mind, long time) {
			tick(mind, time);
		}

		@Override
		void tick(VillagerMind mind, long time) {
			lookAndWalkTo(mind, mind.villager.getCustomer(), speed, 2);
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.walkTarget = null;
			mind.lookTarget = null;
		}
	}

	/**
	 * Closes the trades of who left.
	 */
	static Behavior endTrade() {
		return Behavior.once((mind, time) -> {
			EntityPlayer customer = mind.villager.getCustomer();
			if (customer != null && (!customer.isEntityAlive() || customer.worldObj != mind.villager.worldObj || mind.villager.getDistanceSqToEntity(customer) > 49
					|| !(customer.openContainer instanceof ContainerMerchant))) {
				boolean isOpen = customer.openContainer instanceof ContainerMerchant;
				mind.villager.setCustomer(null);
				if (isOpen && customer instanceof EntityPlayerMP player) {
					//The fake players of other mods don't have a connection
					if (player.playerNetServerHandler != null) {
						player.closeScreen();
					} else {
						player.closeContainer();
					}
				}
				return true;
			}
			return false;
		});
	}

	/**
	 * Holds up what a player can get for what is in the hand.
	 */
	static final class ShowTrades extends Behavior {

		private static final int MIN_DURATION = 400;
		private static final int MAX_DURATION = 1600;
		private static final double RANGE_SQ = 17;
		private static final int TIME_WITHOUT_TRADES = 40;
		private static final int TIME_WITH_TRADES = 900;
		private static final int TIME_PER_ITEM = 40;

		private final List<ItemStack> shown = new ArrayList<>();
		private ItemStack held;
		private int index;
		private int timeShown;
		private int timeLeft;

		ShowTrades() {
			super(MIN_DURATION, MAX_DURATION);
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			EntityLivingBase target = mind.interactionTarget;
			return target instanceof EntityPlayer && target.isEntityAlive() && !mind.villager.isChild() && mind.villager.getDistanceSqToEntity(target) <= RANGE_SQ;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return timeLeft > 0 && canStart(mind, time);
		}

		@Override
		void start(VillagerMind mind, long time) {
			mind.lookTarget = new Target(mind.interactionTarget);
			index = 0;
			timeShown = 0;
			timeLeft = TIME_WITHOUT_TRADES;
		}

		@Override
		void tick(VillagerMind mind, long time) {
			mind.lookTarget = new Target(mind.interactionTarget);
			ItemStack stack = mind.interactionTarget.getHeldItem();
			if (stack == null ? held != null : held == null || !held.isItemEqual(stack)) {
				held = stack == null ? null : stack.copy();
				shown.clear();
				index = 0;
				timeShown = 0;
				if (held != null) {
					collect(mind);
				}
				if (!shown.isEmpty()) {
					timeLeft = TIME_WITH_TRADES;
				}
				mind.hold(shown.isEmpty() ? null : shown.get(0));
			}
			if (shown.isEmpty()) {
				timeLeft = Math.min(timeLeft, TIME_WITHOUT_TRADES);
			} else if (shown.size() > 1 && ++timeShown >= TIME_PER_ITEM) {
				timeShown = 0;
				index = (index + 1) % shown.size();
				mind.hold(shown.get(index));
			}
			timeLeft--;
		}

		private void collect(VillagerMind mind) {
			//Asking the villager itself would give it its first trades
			MerchantRecipeList offers = ((VillagerAccess) mind.villager).etfuturum$getOffers();
			if (offers == null && VillagerData.get(mind.villager) != null) {
				offers = mind.villager.getRecipes((EntityPlayer) mind.interactionTarget);
			}
			if (offers == null) {
				return;
			}
			for (Object offer : offers) {
				MerchantRecipe trade = (MerchantRecipe) offer;
				if (!trade.isRecipeDisabled() && trade.getItemToSell() != null && (isHeld(trade.getItemToBuy()) || isHeld(trade.getSecondItemToBuy()))) {
					shown.add(trade.getItemToSell().copy());
				}
			}
		}

		private boolean isHeld(ItemStack price) {
			return price != null && price.getItem() == held.getItem();
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.interactionTarget = null;
			mind.hold(null);
			held = null;
			shown.clear();
		}
	}

	/* Children */

	/**
	 * One runs, the others run after it.
	 */
	static Behavior playTag() {
		return Behavior.once((mind, time) -> {
			List<EntityVillager> friends = mind.getVisibleBabies();
			if (friends.isEmpty() || mind.walkTarget != null || mind.random.nextInt(10) != 0) {
				return false;
			}
			Map<Entity, Integer> chasers = new IdentityHashMap<>();
			for (EntityVillager friend : friends) {
				VillagerMind other = VillagerMind.get(friend);
				if (other != null && other.interactionTarget != null) {
					if (other.interactionTarget == mind.villager) {
						runAway(mind);
						return true;
					}
					chasers.merge(other.interactionTarget, 1, Integer::sum);
				}
			}
			EntityVillager chased = friends.get(0);
			int fewest = Integer.MAX_VALUE;
			for (Map.Entry<Entity, Integer> entry : chasers.entrySet()) {
				if (entry.getKey() instanceof EntityVillager kid && kid.isEntityAlive() && entry.getValue() <= 5 && entry.getValue() < fewest) {
					fewest = entry.getValue();
					chased = kid;
				}
			}
			mind.interactionTarget = chased;
			lookAndWalkTo(mind, chased, 0.6D, 1);
			return true;
		});
	}

	private static void runAway(VillagerMind mind) {
		for (int i = 0; i < 10; i++) {
			ChunkCoordinates pos = RandomPlaces.findOnLand(mind, 20, 8);
			if (pos != null && mind.getPlaces().isVillage(pos.posX, pos.posY, pos.posZ)) {
				mind.walkTarget = new WalkTarget(pos, 0.6D, 0);
				return;
			}
		}
	}

	static final class JumpOnBed extends Behavior {

		private static final int TIME_TO_REACH = 100;
		private static final int MIN_JUMPS = 3;
		private static final int JUMP_RANGE = 4;
		private static final int PAUSE = 5;

		private final double speed;
		private ChunkCoordinates bed;
		private int timeToReach;
		private int jumps;
		private int pause;

		JumpOnBed(double speed) {
			this.speed = speed;
		}

		private static boolean isBed(World world, ChunkCoordinates pos, int offsetY) {
			return world.getBlock(pos.posX, pos.posY + offsetY, pos.posZ) instanceof BlockBed;
		}

		private static boolean isOverBed(VillagerMind mind) {
			ChunkCoordinates pos = mind.getBlock();
			return isBed(mind.villager.worldObj, pos, 0) || isBed(mind.villager.worldObj, pos, -1);
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			return mind.jumpableBed != null && mind.walkTarget == null && mind.villager.isChild();
		}

		@Override
		void start(VillagerMind mind, long time) {
			bed = mind.jumpableBed;
			timeToReach = TIME_TO_REACH;
			jumps = MIN_JUMPS + mind.random.nextInt(JUMP_RANGE);
			pause = 0;
			mind.walkTarget = new WalkTarget(bed, speed, 0);
		}

		@Override
		boolean hasTimeLimit() {
			return false;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return mind.villager.isChild() && isBed(mind.villager.worldObj, bed, 0) && (isOverBed(mind) ? jumps > 0 : timeToReach > 0);
		}

		@Override
		void tick(VillagerMind mind, long time) {
			if (!isOverBed(mind)) {
				timeToReach--;
			} else if (pause > 0) {
				pause--;
			} else if (isBed(mind.villager.worldObj, mind.getBlock(), 0)) {
				mind.villager.getJumpHelper().setJumping();
				jumps--;
				pause = PAUSE;
			}
		}
	}
}
