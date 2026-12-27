package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.DragonFightStatus;

public class DragonFightHandler implements IMessageHandler<DragonFightMessage, IMessage> {

	@Override
	public IMessage onMessage(DragonFightMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(DragonFightMessage message) {
		DragonFightStatus.INSTANCE.update(message.isFighting, message.health, message.name);
	}
}
