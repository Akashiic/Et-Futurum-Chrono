package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * The player does not have the ingredients of the recipe, so the screen only shows where they would go.
 */
public class GhostRecipeMessage implements IMessage {

	public int windowId;
	public long recipe;

	public GhostRecipeMessage() {
	}

	public GhostRecipeMessage(int windowId, long recipe) {
		this.windowId = windowId;
		this.recipe = recipe;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		windowId = buf.readInt();
		recipe = buf.readLong();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(windowId);
		buf.writeLong(recipe);
	}
}
