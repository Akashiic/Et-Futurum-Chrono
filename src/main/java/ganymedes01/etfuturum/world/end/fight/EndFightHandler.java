package ganymedes01.etfuturum.world.end.fight;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.world.WorldServer;

public final class EndFightHandler {

	public static final EndFightHandler INSTANCE = new EndFightHandler();

	private EndFightHandler() {
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.world instanceof WorldServer world) {
			EndDragonFight fight = EndDragonFight.get(world);
			if (fight != null) {
				fight.tick(world);
			}
		}
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			EndCredits.tick();
		}
	}
}
