package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Someone ran into something with their spear, which pushes it back a little.
 */
public class SpearHitMessage implements IMessage {

	public int entityID;

	public SpearHitMessage() {
	}

	public SpearHitMessage(int entityID) {
		this.entityID = entityID;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityID = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityID);
	}
}
