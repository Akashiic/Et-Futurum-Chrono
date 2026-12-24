package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.Vec3;

/**
 * Shows a burst of wind and pushes the player who gets it.
 */
public class WindBurstMessage implements IMessage {

	public double x;
	public double y;
	public double z;
	public boolean large;
	public float pushX;
	public float pushY;
	public float pushZ;

	public WindBurstMessage() {
	}

	public WindBurstMessage(double x, double y, double z, boolean large, Vec3 push) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.large = large;
		pushX = (float) push.xCoord;
		pushY = (float) push.yCoord;
		pushZ = (float) push.zCoord;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readDouble();
		y = buf.readDouble();
		z = buf.readDouble();
		large = buf.readBoolean();
		pushX = buf.readFloat();
		pushY = buf.readFloat();
		pushZ = buf.readFloat();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeBoolean(large);
		buf.writeFloat(pushX);
		buf.writeFloat(pushY);
		buf.writeFloat(pushZ);
	}
}
