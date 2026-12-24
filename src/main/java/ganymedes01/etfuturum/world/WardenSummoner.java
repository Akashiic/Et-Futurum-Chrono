package ganymedes01.etfuturum.world;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityWarden;
import ganymedes01.etfuturum.gamerule.DoWardenSpawning;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import ganymedes01.etfuturum.storage.WardenWarnings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.WorldEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Counts the warnings of sculk shriekers for each player, and lets a warden come out of the ground after the last one.
 */
public class WardenSummoner {

	public static final WardenSummoner INSTANCE = new WardenSummoner();

	private static final String[] WARNING_SOUNDS = {"nearby_close", "nearby_closer", "nearby_closest", "listening_angry"};
	private static final double SHARED_RANGE = 16;
	private static final double WARDEN_RANGE = 24;
	private static final double DARKNESS_RANGE = 40;
	private static final int SOUND_RANGE = 10;

	private static final int SPAWN_ATTEMPTS = 20;
	private static final int SPAWN_RANGE = 5;
	private static final int SPAWN_RANGE_Y = 6;

	private WardenSummoner() {
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		DoWardenSpawning.registerGamerule(event.world);
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && !event.player.worldObj.isRemote) {
			EtFuturumPlayer.get(event.player).getWardenWarnings().tick();
		}
	}

	public static boolean isEnabled(World world) {
		return ConfigEntities.enableWardens && ConfigEntities.enableWardenSummoning && world.difficultySetting != EnumDifficulty.PEACEFUL && DoWardenSpawning.isEnabled(world);
	}

	/**
	 * Warns a player and everyone near the shrieker, they all get the highest level among them.
	 *
	 * @return The new level, or 0 if there is a warden already or if one of them was warned a moment ago
	 */
	public static int warn(World world, int x, int y, int z, EntityPlayer player) {
		double centerX = x + 0.5D;
		double centerY = y + 0.5D;
		double centerZ = z + 0.5D;
		if (!world.getEntitiesWithinAABB(EntityWarden.class, AxisAlignedBB.getBoundingBox(centerX, centerY, centerZ, centerX, centerY, centerZ).expand(WARDEN_RANGE, WARDEN_RANGE, WARDEN_RANGE)).isEmpty()) {
			return 0;
		}
		List<WardenWarnings> warnings = new ArrayList<>();
		warnings.add(EtFuturumPlayer.get(player).getWardenWarnings());
		for (Object object : world.playerEntities) {
			EntityPlayer other = (EntityPlayer) object;
			if (other != player && !(other instanceof FakePlayer) && other.isEntityAlive() && !SpectatorMode.isSpectator(other)
					&& other.getDistanceSq(centerX, centerY, centerZ) < SHARED_RANGE * SHARED_RANGE) {
				warnings.add(EtFuturumPlayer.get(other).getWardenWarnings());
			}
		}
		int level = 0;
		for (WardenWarnings warning : warnings) {
			if (warning.isOnCooldown()) {
				return 0;
			}
			level = Math.max(level, warning.getLevel());
		}
		level = Math.min(level + 1, WardenWarnings.MAX_LEVEL);
		for (WardenWarnings warning : warnings) {
			warning.warn(level);
		}
		return level;
	}

	/**
	 * What follows on the shriek: a sound somewhere nearby or a warden, and darkness.
	 */
	public static void respond(World world, int x, int y, int z, int level) {
		if (level < WardenWarnings.MAX_LEVEL || !summon(world, x, y, z)) {
			Random random = world.rand;
			world.playSoundEffect(x + 0.5D + random.nextInt(SOUND_RANGE * 2 + 1) - SOUND_RANGE, y + 0.5D + random.nextInt(SOUND_RANGE * 2 + 1) - SOUND_RANGE,
					z + 0.5D + random.nextInt(SOUND_RANGE * 2 + 1) - SOUND_RANGE, Reference.MCAssetVer + ":entity.warden." + WARNING_SOUNDS[level - 1], 5, 1);
		}
		EntityWarden.spreadDarkness(world, x + 0.5D, y + 0.5D, z + 0.5D, DARKNESS_RANGE, null);
	}

	private static boolean summon(World world, int x, int y, int z) {
		EntityWarden warden = new EntityWarden(world);
		for (int i = 0; i < SPAWN_ATTEMPTS; i++) {
			int spawnX = x + world.rand.nextInt(SPAWN_RANGE * 2 + 1) - SPAWN_RANGE;
			int spawnZ = z + world.rand.nextInt(SPAWN_RANGE * 2 + 1) - SPAWN_RANGE;
			if (!world.blockExists(spawnX, 0, spawnZ)) {
				continue;
			}
			for (int spawnY = y + SPAWN_RANGE_Y; spawnY >= y - SPAWN_RANGE_Y; spawnY--) {
				if (!World.doesBlockHaveSolidTopSurface(world, spawnX, spawnY - 1, spawnZ) || world.getBlock(spawnX, spawnY, spawnZ).getCollisionBoundingBoxFromPool(world, spawnX, spawnY, spawnZ) != null) {
					continue;
				}
				warden.setLocationAndAngles(spawnX + 0.5D, spawnY, spawnZ + 0.5D, world.rand.nextFloat() * 360, 0);
				if (hasRoom(world, warden) && ForgeEventFactory.canEntitySpawn(warden, world, spawnX, spawnY, spawnZ) != Event.Result.DENY) {
					warden.onSpawnWithEgg(null);
					warden.emerge();
					if (world.spawnEntityInWorld(warden)) {
						warden.playSound(Reference.MCAssetVer + ":entity.warden.agitated", 5, 1);
						return true;
					}
					return false;
				}
				break; //Only the highest ground of each column
			}
		}
		return false;
	}

	private static boolean hasRoom(World world, EntityWarden warden) {
		return !world.isAnyLiquid(warden.boundingBox) && world.checkNoEntityCollision(warden.boundingBox) && world.getCollidingBoundingBoxes(warden, warden.boundingBox).isEmpty();
	}
}
