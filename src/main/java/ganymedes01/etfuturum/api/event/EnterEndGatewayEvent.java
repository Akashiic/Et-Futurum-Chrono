package ganymedes01.etfuturum.api.event;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * A player has gone through an End gateway, on foot, with a mount or by throwing an Ender pearl. Only on the server.
 */
public class EnterEndGatewayEvent extends Event {

	public final EntityPlayerMP player;

	public EnterEndGatewayEvent(EntityPlayerMP player) {
		this.player = player;
	}
}
