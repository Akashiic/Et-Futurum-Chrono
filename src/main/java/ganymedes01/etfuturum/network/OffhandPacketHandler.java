package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.offhand.OffhandServer;

public class OffhandPacketHandler implements IMessageHandler<OffhandPacketMessage, IMessage> {

	/** So that a message in a message in a message can't overflow the stack. Packets are only processed by the server thread. */
	private boolean isProcessing;

	@Override
	public IMessage onMessage(OffhandPacketMessage message, MessageContext ctx) {
		if (isProcessing) {
			return null;
		}
		isProcessing = true;
		try {
			OffhandServer.process(ctx.getServerHandler().playerEntity, message);
		} finally {
			isProcessing = false;
		}
		return null;
	}
}
