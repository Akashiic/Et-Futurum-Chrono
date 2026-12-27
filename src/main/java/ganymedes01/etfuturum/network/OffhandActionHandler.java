package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.offhand.OffhandClient;

public class OffhandActionHandler implements IMessageHandler<OffhandActionMessage, IMessage> {

	@Override
	public IMessage onMessage(OffhandActionMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(OffhandActionMessage message) {
		OffhandClient.act(message.entityId, message.action);
	}
}
