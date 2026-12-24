package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * The player has selected what to take out of a bundle in the open container.
 */
public class BundleSelectMessage implements IMessage {

	public int windowID;
	public int slot;
	public int index;

	public BundleSelectMessage() {
	}

	public BundleSelectMessage(int windowID, int slot, int index) {
		this.windowID = windowID;
		this.slot = slot;
		this.index = index;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		windowID = buf.readByte();
		slot = buf.readShort();
		index = buf.readByte();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(windowID);
		buf.writeShort(slot);
		buf.writeByte(index);
	}
}
