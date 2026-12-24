package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.world.raid.Raid;
import io.netty.buffer.ByteBuf;

/**
 * Tells a client what the bar of a raid looks like. It goes away if the raid has stopped.
 */
public class RaidBarMessage implements IMessage {

	int raidId;
	Raid.Status status;
	float progress;
	int raiders;

	public RaidBarMessage() {
	}

	/**
	 * @param raiders How many are left, or 0 if it doesn't say that
	 */
	public RaidBarMessage(int raidId, Raid.Status status, float progress, int raiders) {
		this.raidId = raidId;
		this.status = status;
		this.progress = progress;
		this.raiders = raiders;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		raidId = buf.readInt();
		status = Raid.Status.byId(buf.readByte());
		progress = buf.readFloat();
		raiders = buf.readByte();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(raidId);
		buf.writeByte(status.ordinal());
		buf.writeFloat(progress);
		buf.writeByte(raiders);
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof RaidBarMessage message && message.raidId == raidId && message.status == status && message.progress == progress && message.raiders == raiders;
	}

	@Override
	public int hashCode() {
		return raidId * 31 + Float.hashCode(progress);
	}
}
