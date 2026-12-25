package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.ChunkCoordinates;

/**
 * Where the player last died, for the recovery compass.
 */
public class DeathPositionMessage implements IMessage {

	public ChunkCoordinates position;
	public int dimension;

	public DeathPositionMessage() {
	}

	public DeathPositionMessage(ChunkCoordinates position, int dimension) {
		this.position = position;
		this.dimension = dimension;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		position = new ChunkCoordinates(buf.readInt(), buf.readInt(), buf.readInt());
		dimension = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(position.posX);
		buf.writeInt(position.posY);
		buf.writeInt(position.posZ);
		buf.writeInt(dimension);
	}
}
