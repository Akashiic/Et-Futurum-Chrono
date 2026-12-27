package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.Minecraft;

public class GhostRecipeHandler implements IMessageHandler<GhostRecipeMessage, IMessage> {

	@Override
	public IMessage onMessage(GhostRecipeMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(GhostRecipeMessage message) {
		Minecraft.getMinecraft().func_152344_a(new Task(message));
	}

	@SideOnly(Side.CLIENT)
	private static class Task implements Runnable {

		private final GhostRecipeMessage message;

		private Task(GhostRecipeMessage message) {
			this.message = message;
		}

		@Override
		public void run() {
			RecipeBookGui.showGhost(message.windowId, message.recipe);
		}
	}
}
