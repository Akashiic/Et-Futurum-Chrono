package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * The player has clicked on a recipe of the book.
 */
public class PlaceRecipeMessage implements IMessage {

	public int windowId;
	public long recipe;
	public boolean all;

	public PlaceRecipeMessage() {
	}

	public PlaceRecipeMessage(int windowId, long recipe, boolean all) {
		this.windowId = windowId;
		this.recipe = recipe;
		this.all = all;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		windowId = buf.readInt();
		recipe = buf.readLong();
		all = buf.readBoolean();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(windowId);
		buf.writeLong(recipe);
		buf.writeBoolean(all);
	}
}
