package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Something a player did in the GUI of a lectern.
 */
public class LecternMessage implements IMessage {

	public static final int TAKE_BOOK = -1;

	public int x;
	public int y;
	public int z;
	/** The page the player has turned to, or {@link #TAKE_BOOK}. */
	public int page;

	public LecternMessage() {
	}

	public LecternMessage(int x, int y, int z, int page) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.page = page;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		page = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		buf.writeInt(page);
	}
}
