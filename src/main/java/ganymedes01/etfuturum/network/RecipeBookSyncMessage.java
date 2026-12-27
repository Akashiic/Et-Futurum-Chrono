package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells a player which items they know, all of them when they join and only the new ones later.
 */
public class RecipeBookSyncMessage implements IMessage {

	public boolean isFirst;
	public boolean showsEverything;
	public int settings;
	public int[] items;

	public RecipeBookSyncMessage() {
	}

	public RecipeBookSyncMessage(int[] newItems) {
		this.items = newItems;
	}

	public RecipeBookSyncMessage(int[] items, int settings, boolean showsEverything) {
		this.isFirst = true;
		this.items = items;
		this.settings = settings;
		this.showsEverything = showsEverything;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		isFirst = buf.readBoolean();
		if (isFirst) {
			showsEverything = buf.readBoolean();
			settings = buf.readInt();
		}
		items = new int[buf.readableBytes() / Integer.BYTES];
		for (int i = 0; i < items.length; i++) {
			items[i] = buf.readInt();
		}
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeBoolean(isFirst);
		if (isFirst) {
			buf.writeBoolean(showsEverything);
			buf.writeInt(settings);
		}
		for (int item : items) {
			buf.writeInt(item);
		}
	}
}
