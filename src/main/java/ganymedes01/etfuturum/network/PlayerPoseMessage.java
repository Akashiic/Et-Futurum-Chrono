package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.pose.PlayerPose;
import io.netty.buffer.ByteBuf;

/**
 * Another player has begun to swim, crawl, sneak or stand.
 */
public class PlayerPoseMessage implements IMessage {

	public int playerId;
	public PlayerPose pose;

	public PlayerPoseMessage() {
	}

	public PlayerPoseMessage(int playerId, PlayerPose pose) {
		this.playerId = playerId;
		this.pose = pose;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		playerId = buf.readInt();
		pose = PlayerPose.byId(buf.readByte());
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(playerId);
		buf.writeByte(pose.ordinal());
	}
}
