package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.inventory.GuiModernMerchant;
import net.minecraft.client.Minecraft;

public class MerchantOffersHandler implements IMessageHandler<MerchantOffersMessage, IMessage> {

	@Override
	public IMessage onMessage(MerchantOffersMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(MerchantOffersMessage message) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null) {
			return;
		}
		if (message.isNew) {
			mc.displayGuiScreen(new GuiModernMerchant(mc.thePlayer, message));
			mc.thePlayer.openContainer.windowId = message.windowId;
		} else if (mc.currentScreen instanceof GuiModernMerchant screen && mc.thePlayer.openContainer.windowId == message.windowId) {
			screen.update(message);
		}
	}
}
