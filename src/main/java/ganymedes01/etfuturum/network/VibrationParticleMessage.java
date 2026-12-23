package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

public class VibrationParticleMessage implements IMessage {

	public double x, y, z;
	public int listenerX, listenerY, listenerZ;
	public int travelTime;

	public VibrationParticleMessage() {
	}

	public VibrationParticleMessage(double x, double y, double z, int listenerX, int listenerY, int listenerZ, int travelTime) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.listenerX = listenerX;
		this.listenerY = listenerY;
		this.listenerZ = listenerZ;
		this.travelTime = travelTime;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readDouble();
		y = buf.readDouble();
		z = buf.readDouble();
		listenerX = buf.readInt();
		listenerY = buf.readInt();
		listenerZ = buf.readInt();
		travelTime = buf.readUnsignedByte();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeInt(listenerX);
		buf.writeInt(listenerY);
		buf.writeInt(listenerZ);
		buf.writeByte(travelTime);
	}
}
