package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells the client that a player starts to spin with a trident, or stops if there are no ticks left.
 */
public class SpinAttackMessage implements IMessage {

	public int entityId;
	public int ticks;
	public boolean hit;

	public SpinAttackMessage() {
	}

	public SpinAttackMessage(int entityId, int ticks, boolean hit) {
		this.entityId = entityId;
		this.ticks = ticks;
		this.hit = hit;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityId = buf.readInt();
		ticks = buf.readByte();
		hit = buf.readBoolean();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityId);
		buf.writeByte(ticks);
		buf.writeBoolean(hit);
	}
}
