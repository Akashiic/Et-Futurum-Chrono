package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

/**
 * Only mobs that don't burn spawn on magma blocks.
 */
public class MagmaSpawnHandler {

	public static final MagmaSpawnHandler INSTANCE = new MagmaSpawnHandler();

	private MagmaSpawnHandler() {
	}

	@SubscribeEvent
	public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		if (!event.entityLiving.isImmuneToFire() && event.world.getBlock(MathHelper.floor_float(event.x), MathHelper.floor_float(event.y) - 1, MathHelper.floor_float(event.z)) == ModBlocks.MAGMA.get()) {
			event.setResult(Event.Result.DENY);
		}
	}
}
