package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import io.netty.buffer.ByteBuf;

/**
 * The text a player wrote on a sign.
 */
public class HangingSignUpdateMessage implements IMessage {

	public int x;
	public int y;
	public int z;
	public int side;
	public final String[] lines = new String[TileEntityHangingSign.LINES];

	public HangingSignUpdateMessage() {
	}

	public HangingSignUpdateMessage(int x, int y, int z, int side, String[] lines) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.side = side;
		System.arraycopy(lines, 0, this.lines, 0, this.lines.length);
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		side = buf.readByte();
		for (int i = 0; i < lines.length; i++) {
			lines[i] = ByteBufUtils.readUTF8String(buf);
		}
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		buf.writeByte(side);
		for (String line : lines) {
			ByteBufUtils.writeUTF8String(buf, line);
		}
	}
}
