package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.entities.EntityPillager;
import ganymedes01.etfuturum.gamerule.DoPatrolSpawning;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.WorldEvent;

import java.util.Random;

/**
 * Every ten minutes of the day there is a small chance that a patrol of pillagers appears near a player.
 */
public class PatrolSpawner {

	public static final PatrolSpawner INSTANCE = new PatrolSpawner();

	private static final int OVERWORLD = 0;
	private static final int INTERVAL = 12000;
	private static final int RANDOM_INTERVAL = 1200;
	private static final int CHANCE = 5;
	/** There are none in the first five days of a world. */
	private static final int FIRST_TIME = 120000;
	private static final int DISTANCE = 24;
	private static final int VILLAGE_DISTANCE = 32;
	private static final int LOADED_RADIUS = 10;
	private static final int MAX_BLOCK_LIGHT = 8;

	private int timeToSpawn;

	private PatrolSpawner() {
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		DoPatrolSpawning.registerGamerule(event.world);
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		World world = event.world;
		if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != OVERWORLD || --timeToSpawn > 0) {
			return;
		}
		timeToSpawn = INTERVAL + world.rand.nextInt(RANDOM_INTERVAL);
		if (world.difficultySetting != EnumDifficulty.PEACEFUL && world.isDaytime() && world.getTotalWorldTime() >= FIRST_TIME && !world.playerEntities.isEmpty()
				&& world.getGameRules().getGameRuleBooleanValue("doMobSpawning") && DoPatrolSpawning.isEnabled(world) && world.rand.nextInt(CHANCE) == 0) {
			spawn(world, (EntityPlayer) world.playerEntities.get(world.rand.nextInt(world.playerEntities.size())));
		}
	}

	/**
	 * Lets a patrol appear near that player, unless a village is close.
	 *
	 * @return how many pillagers it has
	 */
	public int spawn(World world, EntityPlayer player) {
		int x = MathHelper.floor_double(player.posX);
		int y = MathHelper.floor_double(player.boundingBox.minY);
		int z = MathHelper.floor_double(player.posZ);
		if (player instanceof FakePlayer || SpectatorMode.isSpectator(player) || world.villageCollectionObj.findNearestVillage(x, y, z, VILLAGE_DISTANCE) != null) {
			return 0;
		}
		Random random = world.rand;
		x += getOffset(random);
		z += getOffset(random);
		if (!world.checkChunksExist(x - LOADED_RADIUS, 0, z - LOADED_RADIUS, x + LOADED_RADIUS, 0, z + LOADED_RADIUS)
				|| BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), BiomeDictionary.Type.MUSHROOM)) {
			return 0;
		}
		int spawned = 0;
		int count = MathHelper.ceiling_float_int(RegionalDifficulty.get(world, x, z)) + 1;
		for (int i = 0; i < count; i++) {
			if (spawnMember(world, x, world.getTopSolidOrLiquidBlock(x, z), z, i == 0)) {
				spawned++;
			} else if (i == 0) {
				break;
			}
			x += random.nextInt(5) - random.nextInt(5);
			z += random.nextInt(5) - random.nextInt(5);
		}
		return spawned;
	}

	private static int getOffset(Random random) {
		return (DISTANCE + random.nextInt(DISTANCE)) * (random.nextBoolean() ? -1 : 1);
	}

	private static boolean spawnMember(World world, int x, int y, int z, boolean isLeader) {
		Block block = world.getBlock(x, y, z);
		if (y <= 0 || block.isNormalCube() || block.getMaterial().isLiquid() || world.getBlock(x, y + 1, z).isNormalCube() || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
				|| world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > MAX_BLOCK_LIGHT) {
			return false;
		}
		EntityPillager pillager = new EntityPillager(world);
		pillager.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
		if (ForgeEventFactory.canEntitySpawn(pillager, world, x, y, z) == Event.Result.DENY || ForgeEventFactory.doSpecialSpawn(pillager, world, x, y, z)) {
			return false;
		}
		if (isLeader) {
			pillager.setPatrolLeader(true);
			pillager.findPatrolTarget();
		} else {
			pillager.setPatrolling(true);
		}
		pillager.onSpawnWithEgg(null);
		world.spawnEntityInWorld(pillager);
		return true;
	}
}
