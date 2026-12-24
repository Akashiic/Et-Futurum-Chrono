package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.entities.EntityCamel;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Every desert village has one camel, which appears when a player comes to it for the first time.
 */
public class CamelSpawner {

	public static final CamelSpawner INSTANCE = new CamelSpawner();

	private static final int OVERWORLD = 0;
	private static final int INTERVAL = 200;
	private static final int VILLAGE_DISTANCE = 32;
	private static final int LOADED_RADIUS = 16;
	private static final int RADIUS = 12;
	private static final int ATTEMPTS = 10;

	private int timeToSpawn;

	private CamelSpawner() {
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
	 * @return The camel of the village around that player, or null if there is none to spawn
	 */
	public EntityCamel spawn(World world, EntityPlayer player) {
		if (player instanceof FakePlayer || world.villageCollectionObj == null) {
			return null;
		}
		Village village = world.villageCollectionObj.findNearestVillage(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ), VILLAGE_DISTANCE);
		if (village == null) {
			return null;
		}
		ChunkCoordinates center = village.getCenter();
		int centerX = center.posX;
		int centerZ = center.posZ;
		if (!world.checkChunksExist(centerX - LOADED_RADIUS, 0, centerZ - LOADED_RADIUS, centerX + LOADED_RADIUS, 0, centerZ + LOADED_RADIUS)
				|| !isDesert(world.getBiomeGenForCoords(centerX, centerZ)) || DesertVillageData.get(world).hasCamel(center)) {
			return null;
		}
		for (int i = 0; i < ATTEMPTS; i++) {
			int x = centerX + world.rand.nextInt(RADIUS * 2 + 1) - RADIUS;
			int z = centerZ + world.rand.nextInt(RADIUS * 2 + 1) - RADIUS;
			int y = CatSpawner.findGround(world, x, center.posY, z);
			if (y > 0 && world.canBlockSeeTheSky(x, y, z)) {
				EntityCamel camel = spawnAt(world, x, y, z);
				if (camel != null) {
					DesertVillageData.get(world).add(center);
					return camel;
				}
			}
		}
		return null;
	}

	private static EntityCamel spawnAt(World world, int x, int y, int z) {
		EntityCamel camel = new EntityCamel(world);
		camel.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
		if (!camel.hasSpace() || ForgeEventFactory.canEntitySpawn(camel, world, x, y, z) == Event.Result.DENY || ForgeEventFactory.doSpecialSpawn(camel, world, x, y, z)) {
			return null;
		}
		camel.onSpawnWithEgg(null);
		return world.spawnEntityInWorld(camel) ? camel : null;
	}

	/**
	 * Only deserts, not the other sandy biomes.
	 */
	public static boolean isDesert(BiomeGenBase biome) {
		return biome != null && BiomeDictionary.isBiomeOfType(biome, Type.HOT) && BiomeDictionary.isBiomeOfType(biome, Type.DRY) && BiomeDictionary.isBiomeOfType(biome, Type.SANDY)
				&& !BiomeDictionary.isBiomeOfType(biome, Type.MESA) && !BiomeDictionary.isBiomeOfType(biome, Type.SAVANNA) && !BiomeDictionary.isBiomeOfType(biome, Type.NETHER);
	}
}
