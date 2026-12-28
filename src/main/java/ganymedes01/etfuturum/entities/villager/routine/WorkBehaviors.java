package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockComposter;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.material.Material;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.FakePlayerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * What villagers do for their job.
 */
final class WorkBehaviors {

	private static final double SPEED = 0.5D;

	private WorkBehaviors() {
	}

	private static boolean isRipe(World world, int x, int y, int z, Block block) {
		return block instanceof BlockCrops crops && !crops.func_149851_a/*canGrow*/(world, x, y, z, false);
	}

	private static boolean isGrowing(World world, int x, int y, int z, Block block) {
		return block instanceof BlockCrops && !isRipe(world, x, y, z, block);
	}

	private interface PlaceFilter {
		boolean test(World world, int x, int y, int z);
	}

	private static List<ChunkCoordinates> findAround(VillagerMind mind, PlaceFilter filter) {
		List<ChunkCoordinates> places = new ArrayList<>();
		ChunkCoordinates pos = mind.getBlock();
		for (int x = pos.posX - 1; x <= pos.posX + 1; x++) {
			for (int y = pos.posY - 1; y <= pos.posY + 1; y++) {
				for (int z = pos.posZ - 1; z <= pos.posZ + 1; z++) {
					if (filter.test(mind.villager.worldObj, x, y, z)) {
						places.add(new ChunkCoordinates(x, y, z));
					}
				}
			}
		}
		return places;
	}

	private static ChunkCoordinates choose(VillagerMind mind, List<ChunkCoordinates> places) {
		return places.isEmpty() ? null : places.get(mind.random.nextInt(places.size()));
	}

	private static void approach(VillagerMind mind, ChunkCoordinates pos) {
		mind.lookTarget = new Target(pos);
		//Farmland is a whole block here, so one block next to it would be too far away
		mind.walkTarget = new WalkTarget(pos, SPEED, 0);
	}

	/**
	 * Works at its block, where it restocks.
	 */
	static final class WorkAtSite extends Behavior {

		private static final int INTERVAL = 300;
		private static final double DISTANCE = 1.73D;
		private static final int BREAD_LIMIT = 36;
		private static final int MAX_BREAD = 3;
		private static final int WHEAT_PER_BREAD = 3;
		private static final int MAX_COMPOSTED = 20;
		private static final int SEEDS_TO_KEEP = 10;

		private long lastCheck;

		@Override
		boolean canStart(VillagerMind mind, long time) {
			if (time - lastCheck < INTERVAL || mind.random.nextBoolean()) {
				return false;
			}
			lastCheck = time;
			return canContinue(mind, time);
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			ChunkCoordinates site = mind.getWorkSite();
			return site != null && mind.isCloseTo(site, DISTANCE);
		}

		@Override
		void start(VillagerMind mind, long time) {
			ChunkCoordinates site = mind.getWorkSite();
			mind.lookTarget = new Target(site);
			World world = mind.villager.worldObj;
			if (mind.getJob() == VillagerJob.FARMER && ModBlocks.COMPOSTER.isEnabled() && world.getBlock(site.posX, site.posY, site.posZ) == ModBlocks.COMPOSTER.get()) {
				bake(mind);
				compost(mind, site);
			}
			VillagerData.get(mind.villager).work();
		}

		private static void bake(VillagerMind mind) {
			Predicate<ItemStack> isWheat = stack -> stack.getItem() == Items.wheat;
			int count = Math.min(mind.inventory.count(isWheat) / WHEAT_PER_BREAD, MAX_BREAD);
			if (count > 0 && mind.inventory.count(stack -> stack.getItem() == Items.bread) <= BREAD_LIMIT) {
				mind.inventory.remove(isWheat, count * WHEAT_PER_BREAD);
				ItemStack bread = new ItemStack(Items.bread, count);
				mind.inventory.add(bread);
				if (bread.stackSize > 0) {
					mind.villager.entityDropItem(bread, 0.5F);
				}
			}
		}

		private static void compost(VillagerMind mind, ChunkCoordinates site) {
			World world = mind.villager.worldObj;
			BlockComposter.harvest(world, site.posX, site.posY, site.posZ);
			int left = MAX_COMPOSTED;
			boolean hasRisen = false;
			boolean isUsed = false;
			List<Predicate<ItemStack>> seeds = new ArrayList<>();
			seeds.add(VillagerInventory::isBeetrootSeed);
			seeds.add(stack -> stack.getItem() == Items.wheat_seeds);
			for (Predicate<ItemStack> filter : seeds) {
				int count = Math.min(mind.inventory.count(filter) - SEEDS_TO_KEEP, left);
				while (count > 0 && BlockComposter.canFill(world, site.posX, site.posY, site.posZ)) {
					hasRisen |= BlockComposter.fill(world, site.posX, site.posY, site.posZ, mind.inventory.takeOne(filter));
					isUsed = true;
					count--;
					left--;
				}
			}
			if (isUsed) {
				world.playSoundEffect(site.posX + 0.5D, site.posY + 0.5D, site.posZ + 0.5D, Reference.MCAssetVer + (hasRisen ? ":block.composter.fill_success" : ":block.composter.fill"), 1, 1);
				if (world instanceof WorldServer server) {
					server.func_147487_a/*spawnParticle*/("happyVillager", site.posX + 0.5D, site.posY + 0.9D, site.posZ + 0.5D, 10, 0.25D, 0.1D, 0.25D, 0);
				}
			}
		}
	}

	/**
	 * Farmers harvest what is ripe and plant what they carry.
	 */
	static final class Harvest extends Behavior {

		private static final int WORK_TIME = 200;
		private static final int REST = 40;
		private static final int PAUSE = 20;

		private List<ChunkCoordinates> places = new ArrayList<>();
		private ChunkCoordinates current;
		private long nextTime;
		private int timeWorked;

		private static boolean isPlaceToWork(World world, int x, int y, int z) {
			Block block = world.getBlock(x, y, z);
			return isRipe(world, x, y, z, block) || block.getMaterial() == Material.air && world.getBlock(x, y - 1, z) == Blocks.farmland;
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			if (mind.lookTarget != null || mind.walkTarget != null || mind.farmland.isEmpty() || mind.getJob() != VillagerJob.FARMER
					|| !mind.villager.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
				return false;
			}
			places = findAround(mind, Harvest::isPlaceToWork);
			current = choose(mind, places);
			return current != null;
		}

		@Override
		void start(VillagerMind mind, long time) {
			if (time > nextTime) {
				approach(mind, current);
			}
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return timeWorked < WORK_TIME;
		}

		@Override
		void tick(VillagerMind mind, long time) {
			if (current != null && !mind.isCloseTo(current, 1)) {
				return;
			}
			if (current != null && time > nextTime) {
				World world = mind.villager.worldObj;
				int x = current.posX;
				int y = current.posY;
				int z = current.posZ;
				Block block = world.getBlock(x, y, z);
				if (isRipe(world, x, y, z, block)) {
					world.func_147480_a/*breakBlock*/(x, y, z, true);
				} else if (block.getMaterial() == Material.air && world.getBlock(x, y - 1, z) == Blocks.farmland) {
					plant(mind, x, y, z);
				} else if (block instanceof BlockCrops) {
					places.remove(current);
					current = choose(mind, places);
					if (current != null) {
						nextTime = time + PAUSE;
						approach(mind, current);
					}
				}
			}
			timeWorked++;
		}

		private static void plant(VillagerMind mind, int x, int y, int z) {
			ItemStack seed = mind.inventory.takeOne(stack -> VillagerInventory.isSeed(stack) && stack.getItem() instanceof IPlantable);
			if (seed != null) {
				World world = mind.villager.worldObj;
				IPlantable plant = (IPlantable) seed.getItem();
				world.setBlock(x, y, z, plant.getPlant(world, x, y, z), plant.getPlantMetadata(world, x, y, z), 3);
				VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x, y, z, mind.villager, plant.getPlant(world, x, y, z));
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.crop.plant", 1, 1);
			}
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.lookTarget = null;
			mind.walkTarget = null;
			timeWorked = 0;
			nextTime = time + REST;
		}
	}

	static final class UseBoneMeal extends Behavior {

		private static final int CHECK_INTERVAL = 10;
		private static final int REST = 160;
		private static final int WORK_TIME = 80;
		private static final int PAUSE = 40;

		private ChunkCoordinates current;
		private long nextTime;
		private int lastSession;
		private int timeWorked;

		private static ChunkCoordinates choosePlant(VillagerMind mind) {
			return choose(mind, findAround(mind, (world, x, y, z) -> isGrowing(world, x, y, z, world.getBlock(x, y, z))));
		}

		@Override
		boolean canStart(VillagerMind mind, long time) {
			EntityVillager villager = mind.villager;
			if (mind.lookTarget != null || mind.walkTarget != null || villager.ticksExisted % CHECK_INTERVAL != 0 || lastSession != 0 && lastSession + REST > villager.ticksExisted
					|| mind.inventory.count(VillagerInventory::isBoneMeal) <= 0) {
				return false;
			}
			current = choosePlant(mind);
			return current != null;
		}

		@Override
		void start(VillagerMind mind, long time) {
			approach(mind, current);
			mind.hold(new ItemStack(Items.dye, 1, 15));
			nextTime = time;
			timeWorked = 0;
		}

		@Override
		boolean canContinue(VillagerMind mind, long time) {
			return timeWorked < WORK_TIME && current != null;
		}

		@Override
		void tick(VillagerMind mind, long time) {
			if (time < nextTime || !mind.isCloseTo(current, 1)) {
				return;
			}
			World world = mind.villager.worldObj;
			ItemStack boneMeal = mind.inventory.takeOne(VillagerInventory::isBoneMeal);
			if (boneMeal != null) {
				if (ItemDye.applyBonemeal(boneMeal, world, current.posX, current.posY, current.posZ, FakePlayerFactory.getMinecraft((WorldServer) world))) {
					world.playAuxSFX(2005, current.posX, current.posY, current.posZ, 0);
					current = choosePlant(mind);
					if (current != null) {
						approach(mind, current);
					}
					nextTime = time + PAUSE;
				}
				if (boneMeal.stackSize > 0) {
					mind.inventory.add(boneMeal);
				}
			}
			timeWorked++;
		}

		@Override
		void stop(VillagerMind mind, long time) {
			mind.hold(null);
			lastSession = mind.villager.ticksExisted;
		}
	}
}
