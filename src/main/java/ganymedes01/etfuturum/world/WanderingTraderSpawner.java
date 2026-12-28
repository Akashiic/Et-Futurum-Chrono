package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.EntityTraderLlama;
import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.gamerule.DoTraderSpawning;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.WorldEvent;

import java.util.List;

/**
 * Once a day there is a chance that a wandering trader comes to a player. It grows until one came.
 */
public class WanderingTraderSpawner {

	public static final WanderingTraderSpawner INSTANCE = new WanderingTraderSpawner();

	static final int SPAWN_DELAY = 24000;
	static final int MIN_CHANCE = 25;
	private static final int MAX_CHANCE = 75;
	private static final int CHANCE_INCREASE = 25;
	private static final int SPAWN_RARITY = 10;

	private static final int OVERWORLD = 0;
	private static final int INTERVAL = 1200;
	private static final int ATTEMPTS = 10;
	private static final int DISTANCE = 48;
	private static final int LLAMA_COUNT = 2;
	private static final int LLAMA_DISTANCE = 4;
	private static final int HOME_RADIUS = 16;
	private static final int STAY_TICKS = 48000;

	private int timeToCheck = INTERVAL;

	private WanderingTraderSpawner() {
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		DoTraderSpawning.registerGamerule(event.world);
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		World world = event.world;
		if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != OVERWORLD || !DoTraderSpawning.isEnabled(world)
				|| !world.getGameRules().getGameRuleBooleanValue("doMobSpawning") || --timeToCheck > 0) {
			return;
		}
		timeToCheck = INTERVAL;
		check(world);
	}

	/**
	 * Has to be called once a minute.
	 *
	 * @return The trader that appeared, or null
	 */
	public EntityWanderingTrader check(World world) {
		WanderingTraderData data = WanderingTraderData.get(world);
		data.setSpawnDelay(data.getSpawnDelay() - INTERVAL);
		if (data.getSpawnDelay() > 0) {
			return null;
		}
		data.setSpawnDelay(SPAWN_DELAY);
		int chance = data.getSpawnChance();
		data.setSpawnChance(MathHelper.clamp_int(chance + CHANCE_INCREASE, MIN_CHANCE, MAX_CHANCE));
		if (world.rand.nextInt(100) > chance) {
			return null;
		}
		if (world.playerEntities.isEmpty()) {
			data.setSpawnChance(MIN_CHANCE);
			return null;
		}
		EntityPlayer player = (EntityPlayer) world.playerEntities.get(world.rand.nextInt(world.playerEntities.size()));
		EntityWanderingTrader trader = world.rand.nextInt(SPAWN_RARITY) == 0 ? spawn(world, player) : null;
		if (trader != null) {
			data.setSpawnChance(MIN_CHANCE);
		}
		return trader;
	}

	/**
	 * Lets a trader with its llamas appear near that player, or near the village around the player.
	 *
	 * @return The trader, or null if there is no place for it
	 */
	public EntityWanderingTrader spawn(World world, EntityPlayer player) {
		if (player instanceof FakePlayer) {
			return null;
		}
		BlockPos center = new BlockPos(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.boundingBox.minY), MathHelper.floor_double(player.posZ));
		Village village = world.villageCollectionObj.findNearestVillage(center.getX(), center.getY(), center.getZ(), DISTANCE);
		ChunkCoordinates bell = findBell(world, center);
		if (bell != null) {
			center = new BlockPos(bell.posX, bell.posY, bell.posZ);
		} else if (village != null) {
			ChunkCoordinates villageCenter = village.getCenter();
			center = new BlockPos(villageCenter.posX, villageCenter.posY, villageCenter.posZ);
		}
		BlockPos place = findPlace(world, center, DISTANCE);
		if (place == null || !hasEnoughSpace(world, place)) {
			return null;
		}
		EntityWanderingTrader trader = new EntityWanderingTrader(world);
		if (!spawnAt(world, trader, place)) {
			return null;
		}
		for (int i = 0; i < LLAMA_COUNT; i++) {
			BlockPos llamaPlace = findPlace(world, place, LLAMA_DISTANCE);
			EntityTraderLlama llama = new EntityTraderLlama(world);
			if (llamaPlace != null && spawnAt(world, llama, llamaPlace)) {
				llama.setLeashedToEntity(trader, true);
			}
		}
		trader.setDespawnDelay(STAY_TICKS);
		trader.setWanderTarget(center);
		trader.setHomeArea(center.getX(), center.getY(), center.getZ(), HOME_RADIUS);
		return trader;
	}

	private static ChunkCoordinates findBell(World world, BlockPos center) {
		if (!ConfigMechanics.enableVillagerRoutine) {
			return null;
		}
		List<ChunkCoordinates> bells = VillagePlaces.get(world).find(world, VillagePlaces.Kind.MEETING, center.getX(), center.getY(), center.getZ(), DISTANCE);
		return bells.isEmpty() ? null : bells.get(0);
	}

	private static boolean spawnAt(World world, EntityLiving mob, BlockPos place) {
		int x = place.getX();
		int y = place.getY();
		int z = place.getZ();
		mob.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
		if (ForgeEventFactory.canEntitySpawn(mob, world, x, y, z) == Event.Result.DENY || ForgeEventFactory.doSpecialSpawn(mob, world, x, y, z)) {
			return false;
		}
		mob.onSpawnWithEgg(null);
		return world.spawnEntityInWorld(mob);
	}

	private static BlockPos findPlace(World world, BlockPos center, int radius) {
		for (int i = 0; i < ATTEMPTS; i++) {
			int x = center.getX() + world.rand.nextInt(radius * 2) - radius;
			int z = center.getZ() + world.rand.nextInt(radius * 2) - radius;
			if (!world.blockExists(x, 0, z)) {
				continue;
			}
			int y = world.getTopSolidOrLiquidBlock(x, z);
			if (y > 0 && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && isFree(world, x, y, z) && isFree(world, x, y + 1, z)) {
				return new BlockPos(x, y, z);
			}
		}
		return null;
	}

	private static boolean isFree(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return !block.isNormalCube() && !block.getMaterial().isLiquid();
	}

	private static boolean hasEnoughSpace(World world, BlockPos place) {
		for (int x = place.getX(); x <= place.getX() + 1; x++) {
			for (int y = place.getY(); y <= place.getY() + 2; y++) {
				for (int z = place.getZ(); z <= place.getZ() + 1; z++) {
					if (!world.blockExists(x, y, z) || world.getBlock(x, y, z).getCollisionBoundingBoxFromPool(world, x, y, z) != null) {
						return false;
					}
				}
			}
		}
		return true;
	}
}
