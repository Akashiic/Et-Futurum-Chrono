package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.RaidBars;

public class RaidBarHandler implements IMessageHandler<RaidBarMessage, IMessage> {

	@Override
	public IMessage onMessage(RaidBarMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(RaidBarMessage message) {
		RaidBars.INSTANCE.update(message.raidId, message.status, message.progress, message.raiders);
	}
}
