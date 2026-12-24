package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingFallEvent;

/**
 * Players who were thrown into the air by a wind charge or have hit something with a mace are not hurt by falling back to where that
 * happened. Only what they fall below it counts.
 */
public final class FallImpulseHandler {

	public static final FallImpulseHandler INSTANCE = new FallImpulseHandler();

	private static final int GRACE_TICKS = 40;
	/** Who landed in water, for example, does not fall anymore, but there is no event for it. */
	private static final int MAX_FALL_TICKS = 600;

	private FallImpulseHandler() {
	}

	/**
	 * Only for the server.
	 *
	 * @param keepLower If the height of an earlier time stays if it is lower
	 */
	public static void start(EntityPlayer player, boolean keepLower) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		double height = player.boundingBox.minY;
		if (keepLower && data.hasFallImpulse()) {
			height = Math.min(height, data.getImpulseHeight());
		}
		data.setFallImpulse(height, player.worldObj.getTotalWorldTime() + GRACE_TICKS);
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onFall(LivingFallEvent event) {
		if (event.entityLiving.worldObj.isRemote || !(event.entityLiving instanceof EntityPlayer player)) {
			return;
		}
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		if (!data.hasFallImpulse()) {
			return;
		}
		long graceLeft = data.getImpulseGraceEnd() - player.worldObj.getTotalWorldTime();
		if (graceLeft > GRACE_TICKS || graceLeft < -MAX_FALL_TICKS) {
			data.clearFallImpulse();
			return;
		}
		event.distance = (float) Math.min(event.distance, data.getImpulseHeight() - player.boundingBox.minY);
		if (event.distance <= 0 || event.distance > 3 || graceLeft <= 0) {
			data.clearFallImpulse();
		}
	}
}
