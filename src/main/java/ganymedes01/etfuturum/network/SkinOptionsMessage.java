package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * What the player has chosen in the menu for the skin.
 */
public class SkinOptionsMessage implements IMessage {

	public int options;

	public SkinOptionsMessage() {
	}

	public SkinOptionsMessage(int options) {
		this.options = options;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		options = buf.readUnsignedByte();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(options);
	}
}
