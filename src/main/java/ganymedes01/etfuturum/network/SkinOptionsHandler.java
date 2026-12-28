package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.core.utils.SkinOptions;

public class SkinOptionsHandler implements IMessageHandler<SkinOptionsMessage, IMessage> {

	@Override
	public IMessage onMessage(SkinOptionsMessage message, MessageContext ctx) {
		SkinOptions.set(ctx.getServerHandler().playerEntity, message.options);
		return null;
	}
}
