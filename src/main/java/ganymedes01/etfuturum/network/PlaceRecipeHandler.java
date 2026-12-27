package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.recipebook.RecipeBookHandler;

public class PlaceRecipeHandler implements IMessageHandler<PlaceRecipeMessage, IMessage> {

	@Override
	public IMessage onMessage(PlaceRecipeMessage message, MessageContext ctx) {
		RecipeBookHandler.INSTANCE.place(ctx.getServerHandler().playerEntity, message.windowId, message.recipe, message.all);
		return null;
	}
}
