package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.offhand.OffhandServer;

public class OffhandSwapHandler implements IMessageHandler<OffhandSwapMessage, IMessage> {

	@Override
	public IMessage onMessage(OffhandSwapMessage message, MessageContext ctx) {
		OffhandServer.swapHands(ctx.getServerHandler().playerEntity);
		return null;
	}
}
