package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.spear.SpearCombat;
import net.minecraft.entity.player.EntityPlayerMP;

public class SpearJabHandler implements IMessageHandler<SpearJabMessage, IMessage> {

	private static final int TOLERANCE = 2;

	@Override
	public IMessage onMessage(SpearJabMessage message, MessageContext ctx) {
		EntityPlayerMP player = ctx.getServerHandler().playerEntity;
		if (SpearCombat.canJab(player, TOLERANCE)) {
			SpearCombat.jab(player);
		}
		return null;
	}
}
