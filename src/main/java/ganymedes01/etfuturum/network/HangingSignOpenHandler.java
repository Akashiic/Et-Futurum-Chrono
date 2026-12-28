package ganymedes01.etfuturum.network;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditHangingSign;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditPlacedSign;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditWoodSign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiEditSign;

public class HangingSignOpenHandler implements IMessageHandler<HangingSignOpenMessage, IMessage> {

	@SideOnly(Side.CLIENT)
	@Override
	public IMessage onMessage(HangingSignOpenMessage message, MessageContext ctx) {
		Minecraft mc = FMLClientHandler.instance().getClient();
		if (mc.currentScreen instanceof GuiEditHangingSign screen && screen.isEditing(message.x, message.y, message.z)) {
			//The second of two fast clicks. A new screen would end the editing on the server, which then refuses the text
			return null;
		}
		if (mc.currentScreen instanceof GuiEditSign || mc.currentScreen instanceof GuiEditWoodSign || mc.currentScreen instanceof GuiEditPlacedSign) {
			//The same for a sign that was just placed. These screens don't tell the server that the editing has ended
			return new HangingSignUpdateMessage(message.x, message.y, message.z, message.side, message.lines);
		}
		mc.displayGuiScreen(new GuiEditHangingSign(message));
		return null;
	}
}
