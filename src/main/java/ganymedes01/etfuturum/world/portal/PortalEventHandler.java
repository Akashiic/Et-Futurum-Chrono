package ganymedes01.etfuturum.world.portal;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class PortalEventHandler {

	public static final PortalEventHandler INSTANCE = new PortalEventHandler();

	private PortalEventHandler() {
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		if (!event.world.isRemote && !ConfigMechanics.enableModernPortals && NetherPortals.hasPortals(event.world)) {
			PortalIndex.forget(event.world);
		}
	}

	@SubscribeEvent
	public void onWorldUnload(WorldEvent.Unload event) {
		if (!event.world.isRemote && event.world.provider.dimensionId == 0) {
			PortalRide.clear();
		}
	}

	@SubscribeEvent
	public void onChunkLoad(ChunkEvent.Load event) {
		if (!event.world.isRemote && ConfigMechanics.enableModernPortals && NetherPortals.hasPortals(event.world)) {
			PortalIndex.get(event.world).onLoad(event.getChunk());
		}
	}

	/**
	 * The game makes a copy of everything but players on the other side.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onEntityJoin(EntityJoinWorldEvent event) {
		PortalTravel travel = PortalTravel.current;
		Entity entity = event.entity;
		if (travel != null && !event.world.isRemote && entity != travel.entity && entity.getClass() == travel.entity.getClass()
				&& entity.getUniqueID().equals(travel.entity.getUniqueID())) {
			travel.arrived = entity;
		}
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			PortalRide.tickAll();
		}
	}
}
