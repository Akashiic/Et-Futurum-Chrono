package ganymedes01.etfuturum.network;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditHangingSign;

public class HangingSignOpenHandler implements IMessageHandler<HangingSignOpenMessage, IMessage> {

	@SideOnly(Side.CLIENT)
	@Override
	public IMessage onMessage(HangingSignOpenMessage message, MessageContext ctx) {
		FMLClientHandler.instance().getClient().displayGuiScreen(new GuiEditHangingSign(message));
		return null;
	}
}
