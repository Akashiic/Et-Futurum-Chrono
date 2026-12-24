package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells a client which parrots sit on a player.
 */
public class ShoulderParrotsMessage implements IMessage {

	public int playerId;
	public byte left;
	public byte right;

	public ShoulderParrotsMessage() {
	}

	public ShoulderParrotsMessage(int playerId, int left, int right) {
		this.playerId = playerId;
		this.left = (byte) left;
		this.right = (byte) right;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		playerId = buf.readInt();
		left = buf.readByte();
		right = buf.readByte();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(playerId);
		buf.writeByte(left);
		buf.writeByte(right);
	}
}
