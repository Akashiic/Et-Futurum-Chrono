package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.world.SpawnGroups;
import ganymedes01.etfuturum.world.nether.dimension.DimensionProviderEFRNether;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderHell;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Natural groups of mobs are as big as in newer versions. The new Nether has rules of its own, see NetherSpawnHandler.
 */
public final class SpawnGroupHandler extends SpawnGroups {

	private EntityLiving candidate;

	private SpawnGroupHandler() {
	}

	public static void register() {
		if (ConfigEntities.enableModernSpawnGroups) {
			MinecraftForge.EVENT_BUS.register(new SpawnGroupHandler());
		}
	}

	private static boolean isHandled(World world) {
		return !world.isRemote && !(world.provider instanceof WorldProviderHell && DimensionProviderEFRNether.isEnabled());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onGroupStart(WorldEvent.PotentialSpawns event) {
		if (isHandled(event.world)) {
			startGroup(event);
			candidate = null;
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		int y = MathHelper.floor_double(event.y);
		if (!isHandled(event.world) || !(event.entityLiving instanceof EntityLiving) || !isCurrent(event.world, y)) {
			return;
		}
		EntityLiving mob = (EntityLiving) event.entityLiving;
		candidate = null;
		if (ModernMobs.isKnown(mob) && !(hasRoom(mob) && belongsHere(mob, MathHelper.floor_double(event.x), y, MathHelper.floor_double(event.z)))) {
			event.setResult(Result.DENY);
		}
		if (event.getResult() != Result.DENY) {
			candidate = mob;
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onSpawned(EntityJoinWorldEvent event) {
		if (candidate != null && event.entity == candidate) {
			countSpawned(candidate);
			candidate = null;
		}
	}

	@SubscribeEvent
	public void onWorldUnload(WorldEvent.Unload event) {
		if (forget(event.world)) {
			candidate = null;
		}
	}
}
