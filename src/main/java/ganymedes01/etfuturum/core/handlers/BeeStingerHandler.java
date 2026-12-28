package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.StuckStingersMessage;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * The stingers that bees leave in players fall off one after another, faster if there are many.
 */
public class BeeStingerHandler {

	public static final BeeStingerHandler INSTANCE = new BeeStingerHandler();

	private static final int MAX_STINGERS = 255;
	private static final int TICKS_PER_STINGER = 20;
	private static final int TIME_FACTOR = 30;

	private BeeStingerHandler() {
	}

	public static void addStinger(EntityPlayerMP player) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		setStingers(player, data, Math.min(data.getStingers() + 1, MAX_STINGERS));
	}

	private static void setStingers(EntityPlayerMP player, EtFuturumPlayer data, int stingers) {
		data.setStingers(stingers);
		StuckStingersMessage message = new StuckStingersMessage(player.getEntityId(), stingers);
		sendTo(message, player);
		for (EntityPlayer watcher : ((WorldServer) player.worldObj).getEntityTracker().getTrackingPlayers(player)) {
			sendTo(message, watcher);
		}
	}

	private static void sendTo(StuckStingersMessage message, EntityPlayer receiver) {
		if (receiver instanceof EntityPlayerMP player && player.playerNetServerHandler != null && !(player instanceof FakePlayer)) {
			EtFuturum.networkWrapper.sendTo(message, player);
		}
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player)) {
			return;
		}
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		int stingers = data.getStingers();
		if (stingers > 0 && data.countStingerTime(TICKS_PER_STINGER * (TIME_FACTOR - stingers))) {
			setStingers(player, data, stingers - 1);
		}
	}

	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.target instanceof EntityPlayer target) {
			int stingers = EtFuturumPlayer.get(target).getStingers();
			if (stingers > 0) {
				sendTo(new StuckStingersMessage(target.getEntityId(), stingers), event.entityPlayer);
			}
		}
	}
}
