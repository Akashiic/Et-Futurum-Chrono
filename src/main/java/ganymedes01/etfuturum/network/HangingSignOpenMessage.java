package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.tileentities.SignContents;
import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;

/**
 * Opens the GUI to edit a sign. It has everything the GUI shows because it can arrive before the sign itself.
 */
public class HangingSignOpenMessage implements IMessage {

	/** Stands in for the wood of the other signs. */
	public static final int NOT_HANGING = -1;

	public int x;
	public int y;
	public int z;
	public int side;
	public int wood;
	public int color;
	public boolean glowing;
	public final String[] lines = new String[SignContents.LINES];

	public HangingSignOpenMessage() {
	}

	public HangingSignOpenMessage(TileEntity tile, SignContents sign, int side) {
		x = tile.xCoord;
		y = tile.yCoord;
		z = tile.zCoord;
		this.side = side;
		wood = tile.getBlockType() instanceof BlockHangingSign block ? block.getWood().ordinal() : NOT_HANGING;
		color = sign.getColor(side);
		glowing = sign.isGlowing(side);
		System.arraycopy(sign.getText(side), 0, lines, 0, lines.length);
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		side = buf.readByte();
		wood = buf.readByte();
		color = buf.readByte();
		glowing = buf.readBoolean();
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
		buf.writeByte(wood);
		buf.writeByte(color);
		buf.writeBoolean(glowing);
		for (String line : lines) {
			ByteBufUtils.writeUTF8String(buf, line);
		}
	}
}
