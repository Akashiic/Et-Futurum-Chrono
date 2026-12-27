package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.offhand.Offhand;

public class OffhandRulesHandler implements IMessageHandler<OffhandRulesMessage, IMessage> {

	@Override
	public IMessage onMessage(OffhandRulesMessage message, MessageContext ctx) {
		Offhand.setEnabledOnServer(true);
		return null;
	}
}
