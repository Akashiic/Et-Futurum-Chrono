package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.modern.DeathScreens;

public class DeathCauseHandler implements IMessageHandler<DeathCauseMessage, IMessage> {

	@Override
	public IMessage onMessage(DeathCauseMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(DeathCauseMessage message) {
		DeathScreens.setCause(message.cause);
	}
}
