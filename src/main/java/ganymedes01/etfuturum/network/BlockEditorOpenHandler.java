package ganymedes01.etfuturum.network;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.editor.GuiBlockEditor;

public class BlockEditorOpenHandler implements IMessageHandler<BlockEditorOpenMessage, IMessage> {

	@SideOnly(Side.CLIENT)
	@Override
	public IMessage onMessage(BlockEditorOpenMessage message, MessageContext ctx) {
		FMLClientHandler.instance().getClient().displayGuiScreen(GuiBlockEditor.create(message));
		return null;
	}
}
