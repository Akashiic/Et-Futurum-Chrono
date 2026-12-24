package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.Vec3;

/**
 * Shows the line between a warden and whom it hits from afar.
 */
public class SonicBoomMessage implements IMessage {

	public Vec3 start;
	public Vec3 end;

	public SonicBoomMessage() {
	}

	public SonicBoomMessage(Vec3 start, Vec3 end) {
		this.start = start;
		this.end = end;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		start = read(buf);
		end = read(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		write(buf, start);
		write(buf, end);
	}

	private static Vec3 read(ByteBuf buf) {
		return Vec3.createVectorHelper(buf.readDouble(), buf.readDouble(), buf.readDouble());
	}

	private static void write(ByteBuf buf, Vec3 pos) {
		buf.writeDouble(pos.xCoord);
		buf.writeDouble(pos.yCoord);
		buf.writeDouble(pos.zCoord);
	}
}
