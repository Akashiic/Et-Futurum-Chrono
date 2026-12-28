package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells a client how many stingers of bees a player has.
 */
public class StuckStingersMessage implements IMessage {

	public int playerId;
	public int stingers;

	public StuckStingersMessage() {
	}

	public StuckStingersMessage(int playerId, int stingers) {
		this.playerId = playerId;
		this.stingers = stingers;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		playerId = buf.readInt();
		stingers = buf.readUnsignedByte();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(playerId);
		buf.writeByte(stingers);
	}
}
