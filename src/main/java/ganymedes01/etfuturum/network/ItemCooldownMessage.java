package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * The player can't use an item for some time.
 */
public class ItemCooldownMessage implements IMessage {

	public int itemID;
	public int ticks;

	public ItemCooldownMessage() {
	}

	public ItemCooldownMessage(int itemID, int ticks) {
		this.itemID = itemID;
		this.ticks = ticks;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		itemID = buf.readInt();
		ticks = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(itemID);
		buf.writeInt(ticks);
	}
}
