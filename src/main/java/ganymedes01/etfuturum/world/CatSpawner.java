package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityCat;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;
import java.util.Random;

/**
 * Once in a minute a cat may appear in the village or witch hut around a player.
 */
public class CatSpawner {

	public static final CatSpawner INSTANCE = new CatSpawner();

	private static final int OVERWORLD = 0;
	private static final int INTERVAL = 1200;
	private static final int MIN_DISTANCE = 8;
	private static final int DISTANCE_RANGE = 24;
	private static final int LOADED_RADIUS = 10;
	private static final int HEIGHT_RANGE = 6;
	private static final int VILLAGE_DISTANCE = 32;
	private static final int MIN_HOUSES = 5;
	private static final int VILLAGE_RADIUS = 48;
	private static final int MAX_CATS = 5;
	private static final int HUT_RADIUS = 16;

	private int timeToSpawn;

	private CatSpawner() {
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		World world = event.world;
		if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != OVERWORLD || --timeToSpawn > 0) {
			return;
		}
		timeToSpawn = INTERVAL;
		if (!world.playerEntities.isEmpty() && world.getGameRules().getGameRuleBooleanValue("doMobSpawning")) {
			spawn(world, (EntityPlayer) world.playerEntities.get(world.rand.nextInt(world.playerEntities.size())));
		}
	}

	/**
	 * Tries it at one random place around that player.
	 *
	 * @return The cat, or null if there is none
	 */
	public EntityCat spawn(World world, EntityPlayer player) {
		if (player instanceof FakePlayer) {
			return null;
		}
		Random random = world.rand;
		int x = MathHelper.floor_double(player.posX) + getOffset(random);
		int z = MathHelper.floor_double(player.posZ) + getOffset(random);
		if (!world.checkChunksExist(x - LOADED_RADIUS, 0, z - LOADED_RADIUS, x + LOADED_RADIUS, 0, z + LOADED_RADIUS)) {
			return null;
		}
		int y = findGround(world, x, MathHelper.floor_double(player.boundingBox.minY), z);
		if (y <= 0) {
			return null;
		}
		if (ConfigMechanics.enableVillagerRoutine && VillagePlaces.get(world).isVillage(x, y, z)) {
			int homes = VillagePlaces.get(world).getUsed(VillagePlaces.Kind.HOME, x, y, z, VILLAGE_RADIUS).size();
			return homes >= MIN_HOUSES && countCats(world, x, y, z, VILLAGE_RADIUS) < MAX_CATS ? spawnAt(world, x, y, z) : null;
		}
		Village village = world.villageCollectionObj.findNearestVillage(x, y, z, VILLAGE_DISTANCE);
		if (village != null) {
			return village.getNumVillageDoors() >= MIN_HOUSES && countCats(world, x, y, z, VILLAGE_RADIUS) < MAX_CATS ? spawnAt(world, x, y, z) : null;
		}
		if (isInWitchHut(world, x, y, z) && countCats(world, x, y, z, HUT_RADIUS) == 0) {
			EntityCat cat = spawnAt(world, x, y, z);
			if (cat != null) {
				cat.func_110163_bv/*enablePersistence*/();
			}
			return cat;
		}
		return null;
	}

	private static int getOffset(Random random) {
		return (MIN_DISTANCE + random.nextInt(DISTANCE_RANGE)) * (random.nextBoolean() ? -1 : 1);
	}

	/**
	 * Goes up and down from the height of the player, because villages are not flat.
	 */
	static int findGround(World world, int x, int y, int z) {
		for (int i = 0; i <= HEIGHT_RANGE * 2; i++) {
			int height = y + (i % 2 == 0 ? i / 2 : -(i + 1) / 2);
			if (height > 0 && World.doesBlockHaveSolidTopSurface(world, x, height - 1, z) && isFree(world, x, height, z) && isFree(world, x, height + 1, z)) {
				return height;
			}
		}
		return -1;
	}

	private static boolean isFree(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return !block.isNormalCube() && !block.getMaterial().isLiquid() && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
	}

	private static int countCats(World world, int x, int y, int z, int radius) {
		return world.getEntitiesWithinAABB(EntityCat.class, AxisAlignedBB.getBoundingBox(x - radius, y - 8, z - radius, x + 1 + radius, y + 9, z + 1 + radius)).size();
	}

	private static EntityCat spawnAt(World world, int x, int y, int z) {
		EntityCat cat = new EntityCat(world);
		cat.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
		if (ForgeEventFactory.canEntitySpawn(cat, world, x, y, z) == Event.Result.DENY || ForgeEventFactory.doSpecialSpawn(cat, world, x, y, z)) {
			return null;
		}
		cat.onSpawnWithEgg(null);
		return world.spawnEntityInWorld(cat) ? cat : null;
	}

	/**
	 * Nobody can ask for the structures of a world, but inside of a witch hut there are no other monsters than witches.
	 */
	public static boolean isInWitchHut(World world, int x, int y, int z) {
		if (!(world instanceof WorldServer server) || world.provider.dimensionId != OVERWORLD || !world.blockExists(x, y, z)) {
			return false;
		}
		List<?> monsters = server.theChunkProviderServer.getPossibleCreatures(EnumCreatureType.monster, x, y, z);
		return monsters != null && monsters.size() == 1 && ((SpawnListEntry) monsters.get(0)).entityClass == EntityWitch.class;
	}
}
