package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.DeathPositionMessage;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/**
 * Remembers where players die. A client gets a new player each time it respawns or changes the dimension.
 */
public final class RecoveryCompassHandler {

	public static final RecoveryCompassHandler INSTANCE = new RecoveryCompassHandler();

	private RecoveryCompassHandler() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		if (event.entityLiving instanceof EntityPlayerMP player) {
			ChunkCoordinates position = new ChunkCoordinates(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ));
			EtFuturumPlayer.get(player).setDeathPosition(position, player.dimension);
		}
	}

	@SubscribeEvent
	public void onLogin(PlayerLoggedInEvent event) {
		sync(event.player);
	}

	@SubscribeEvent
	public void onRespawn(PlayerRespawnEvent event) {
		sync(event.player);
	}

	@SubscribeEvent
	public void onChangeDimension(PlayerChangedDimensionEvent event) {
		sync(event.player);
	}

	private static void sync(EntityPlayer player) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		if (data.getDeathPosition() != null && player instanceof EntityPlayerMP playerMP) {
			EtFuturum.networkWrapper.sendTo(new DeathPositionMessage(data.getDeathPosition(), data.getDeathDimension()), playerMP);
		}
	}
}
