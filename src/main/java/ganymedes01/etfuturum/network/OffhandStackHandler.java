package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.offhand.OffhandClient;

public class OffhandStackHandler implements IMessageHandler<OffhandStackMessage, IMessage> {

	@Override
	public IMessage onMessage(OffhandStackMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(OffhandStackMessage message) {
		OffhandClient.setStack(message.entityId, message.stack);
	}
}
