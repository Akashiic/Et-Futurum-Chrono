package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Going to places and looking at things. The others only say where.
 */
final class MovementBehaviors {

	private static final int STROLL_RANGE = 10;
	private static final int STROLL_HEIGHT = 7;
	private static final int SECTION_RADIUS = 2;
	private static final int FLEE_RANGE = 16;
	private static final int FLEE_ATTEMPTS = 10;
	private static final int OUTDOOR_ATTEMPTS = 10;

	private MovementBehaviors() {
	}

	/**
	 * Follows the way to what it wants to go to.
	 */
	static final class MoveToTarget extends Behavior {

		private static final int REST = 40;
		private static final double MOVED_SQ = 4;

		private WalkingPathFinder.Result way;
		private ChunkCoordinates lastTarget;
		private int cooldown;

		MoveToTarget(int minDuration, int maxDuration) {
			super(minDuration, maxDuration);
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			if (mind.walkTarget == null || mind.isSleeping()) {
				return false;
			} else if (cooldown > 0) {
				cooldown--;
				return false;
			}
			boolean isReached = mind.walkTarget.isReached(mind);
			if (!isReached && findWay(mind, time)) {
				return true;
			}
			mind.walkTarget = null;
			if (isReached) {
				mind.unreachableSince = VillagerMind.NEVER;
			}
			return false;
		}

		private boolean findWay(VillagerMind mind, long time) {
			lastTarget = mind.walkTarget.target().getBlock();
			way = VillagerWays.find(mind.villager, lastTarget);
			if (mind.walkTarget.isReached(mind) || way != null && way.isReached()) {
				mind.unreachableSince = VillagerMind.NEVER;
			} else if (mind.unreachableSince == VillagerMind.NEVER) {
				mind.unreachableSince = time;
			}
			if (way == null) {
				ChunkCoordinates place = RandomPlaces.findTowards(mind, STROLL_RANGE, STROLL_HEIGHT, lastTarget);
				way = place == null ? null : VillagerWays.find(mind.villager, place);
			}
			return way != null;
		}

		@Override
		void start(VillagerMind mind, long time) {
			mind.villager.getNavigator().setPath(way.path(), mind.walkTarget.speed());
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return mind.walkTarget != null && !mind.villager.getNavigator().noPath() && !mind.walkTarget.isReached(mind);
		}

		@Override
		void tick(VillagerMind mind, long time) {
			mind.villager.getNavigator().setSpeed(mind.walkTarget.speed());
			if (mind.walkTarget.target().getBlock().getDistanceSquaredToChunkCoordinates(lastTarget) > MOVED_SQ && findWay(mind, time)) {
				start(mind, time);
			}
			if (isInHollowBlock(mind.villager)) {
				mind.villager.getJumpHelper().setJumping();
			}
		}

		/**
		 * Mobs of this version only jump on higher ground, and would never leave a composter or cauldron.
		 */
		private static boolean isInHollowBlock(EntityVillager villager) {
			ChunkCoordinates pos = Target.blockOf(villager);
			World world = villager.worldObj;
			Block block = world.getBlock(pos.posX, pos.posY, pos.posZ);
			if (!villager.onGround || block.getMaterial() == Material.air || block instanceof BlockDoor || block instanceof BlockFence || block instanceof BlockFenceGate || block instanceof BlockWall) {
				return false;
			}
			List<AxisAlignedBB> boxes = new ArrayList<>();
			block.addCollisionBoxesToList(world, pos.posX, pos.posY, pos.posZ, AxisAlignedBB.getBoundingBox(pos.posX, pos.posY, pos.posZ, pos.posX + 1, pos.posY + 1, pos.posZ + 1), boxes, villager);
			return boxes.stream().anyMatch(box -> box.maxY > villager.boundingBox.minY + villager.stepHeight);
		}

		@Override
		void stop(VillagerMind mind, long time) {
			//The navigator drops its path when it is stuck. Those that block each other at a door don't all try again at once.
			if (mind.walkTarget != null && !mind.walkTarget.isReached(mind) && mind.villager.getNavigator().getPath() == null) {
				cooldown = mind.random.nextInt(REST);
			}
			mind.villager.getNavigator().clearPathEntity();
			mind.walkTarget = null;
			way = null;
		}
	}

	static final class LookAtTarget extends Behavior {

		private static final int MIN_DURATION = 45;
		private static final int MAX_DURATION = 90;
		private static final float YAW_SPEED = 10;
		private static final float PITCH_SPEED = 40;

		LookAtTarget() {
			super(MIN_DURATION, MAX_DURATION);
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			return mind.lookTarget != null;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return mind.lookTarget != null && mind.lookTarget.isVisible(mind);
		}

		@Override
		void tick(VillagerMind mind, long time) {
			if (!mind.isSleeping()) {
				mind.villager.getLookHelper().setLookPosition(mind.lookTarget.getX(), mind.lookTarget.getEyeY(), mind.lookTarget.getZ(), YAW_SPEED, PITCH_SPEED);
			}
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.lookTarget = null;
		}
	}

	static Behavior lookAt(double range, Predicate<EntityLivingBase> filter) {
		return Behavior.once((mind, time) -> {
			EntityLivingBase entity = mind.lookTarget == null ? mind.findVisible(range, filter) : null;
			if (entity == null) {
				return false;
			}
			mind.lookTarget = new Target(entity);
			return true;
		});
	}

	static Behavior walkToLookTarget(double speed, int closeEnough) {
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null || mind.lookTarget == null) {
				return false;
			}
			mind.walkTarget = new WalkTarget(mind.lookTarget, speed, closeEnough);
			return true;
		});
	}

	/**
	 * Walks around, but in or towards a village.
	 */
	static Behavior stroll(double speed, int range, int height) {
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null) {
				return false;
			}
			ChunkCoordinates section = mind.isInVillage() ? null : findSectionCloserToVillage(mind);
			walkTo(mind, section == null ? RandomPlaces.findOnLand(mind, range, height) : RandomPlaces.findTowards(mind, range, height, section), speed, 0);
			return true;
		});
	}

	static Behavior stroll(double speed) {
		return stroll(speed, STROLL_RANGE, STROLL_HEIGHT);
	}

	private static ChunkCoordinates findSectionCloserToVillage(VillagerMind mind) {
		ChunkCoordinates pos = mind.getBlock();
		ChunkCoordinates section = mind.getPlaces().findSectionCloserToVillage(pos.posX >> 4, pos.posY >> 4, pos.posZ >> 4, SECTION_RADIUS);
		return section == null ? null : new ChunkCoordinates((section.posX << 4) + 8, (section.posY << 4) + 8, (section.posZ << 4) + 8);
	}

	private static void walkTo(VillagerMind mind, ChunkCoordinates pos, double speed, int closeEnough) {
		if (pos != null) {
			mind.walkTarget = new WalkTarget(pos, speed, closeEnough);
		}
	}

	static Behavior goToVillage(double speed, int closeEnough) {
		return Behavior.once((mind, time) -> {
			if (mind.walkTarget != null || mind.isInVillage()) {
				return false;
			}
			VillagePlaces places = mind.getPlaces();
			ChunkCoordinates pos = mind.getBlock();
			int distance = places.getDistanceToVillage(pos.posX >> 4, pos.posY >> 4, pos.posZ >> 4);
			ChunkCoordinates best = null;
			for (int i = 0; i < 5 * 10; i++) {
				ChunkCoordinates place = RandomPlaces.findOnLand(mind, 15, 7);
				if (place == null) {
					break;
				}
				int newDistance = places.getDistanceToVillage(place.posX >> 4, place.posY >> 4, place.posZ >> 4);
				if (newDistance <= distance && (best == null || newDistance < distance)) {
					best = place;
					if (newDistance < distance) {
						break;
					}
				}
			}
			walkTo(mind, best, speed, closeEnough);
			return true;
		});
	}

	/**
	 * Small steps under a roof.
	 */
	static Behavior walkInside(double speed) {
		return Behavior.once((mind, time) -> {
			World world = mind.villager.worldObj;
			ChunkCoordinates pos = mind.getBlock();
			if (mind.walkTarget != null || world.canBlockSeeTheSky(pos.posX, pos.posY, pos.posZ)) {
				return false;
			}
			List<ChunkCoordinates> places = new ArrayList<>();
			for (int x = pos.posX - 1; x <= pos.posX + 1; x++) {
				for (int y = pos.posY - 1; y <= pos.posY + 1; y++) {
					for (int z = pos.posZ - 1; z <= pos.posZ + 1; z++) {
						Block below = world.getBlock(x, y - 1, z);
						if (below.getMaterial().isSolid() && !world.canBlockSeeTheSky(x, y, z)) {
							places.add(new ChunkCoordinates(x, y, z));
						}
					}
				}
			}
			if (!places.isEmpty()) {
				walkTo(mind, places.get(mind.random.nextInt(places.size())), speed, 0);
			}
			return true;
		});
	}

	static Behavior fleeFrom(Function<VillagerMind, ? extends Entity> danger, double speed, double distance) {
		return Behavior.once((mind, time) -> {
			Entity entity = danger.apply(mind);
			if (entity == null || mind.villager.getDistanceSqToEntity(entity) >= distance * distance) {
				return false;
			}
			if (mind.walkTarget != null && mind.walkTarget.speed() == speed) {
				ChunkCoordinates target = mind.walkTarget.target().getBlock();
				double x = target.posX + 0.5D - mind.villager.posX;
				double z = target.posZ + 0.5D - mind.villager.posZ;
				if (x * (entity.posX - mind.villager.posX) + z * (entity.posZ - mind.villager.posZ) < 0) {
					return false;
				}
			}
			for (int i = 0; i < FLEE_ATTEMPTS; i++) {
				ChunkCoordinates place = RandomPlaces.findAwayFrom(mind, FLEE_RANGE, STROLL_HEIGHT, entity.posX, entity.posZ);
				if (place != null) {
					walkTo(mind, place, speed, 0);
					break;
				}
			}
			return true;
		});
	}

	static Behavior goOutside(double speed) {
		return Behavior.once((mind, time) -> {
			World world = mind.villager.worldObj;
			ChunkCoordinates pos = mind.getBlock();
			if (mind.walkTarget != null || world.canBlockSeeTheSky(pos.posX, pos.posY, pos.posZ)) {
				return false;
			}
			for (int i = 0; i < OUTDOOR_ATTEMPTS; i++) {
				int x = pos.posX + mind.random.nextInt(20) - 10;
				int y = pos.posY + mind.random.nextInt(6) - 3;
				int z = pos.posZ + mind.random.nextInt(20) - 10;
				if (world.blockExists(x, 0, z) && world.canBlockSeeTheSky(x, y, z) && world.getPrecipitationHeight(x, z) <= MathHelper.floor_double(mind.villager.boundingBox.minY + 0.01D)) {
					walkTo(mind, new ChunkCoordinates(x, y, z), speed, 0);
					break;
				}
			}
			return true;
		});
	}

	static Behavior goToWantedItem(double speed) {
		return Behavior.once((mind, time) -> {
			if (mind.wantedItem == null || mind.walkTarget != null || mind.isSleeping()) {
				return false;
			}
			mind.lookTarget = new Target(mind.wantedItem);
			mind.walkTarget = new WalkTarget(mind.lookTarget, speed, 0);
			return true;
		});
	}
}
