package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

/**
 * What a player changed in the GUI of a {@link ganymedes01.etfuturum.tileentities.IEditableTile}, and the button that was pressed.
 */
public class BlockEditorUpdateMessage implements IMessage {

	public boolean isEntity;
	/** The ID of the entity if it is one. */
	public int x;
	public int y;
	public int z;
	public String action;
	public NBTTagCompound data;

	public BlockEditorUpdateMessage() {
	}

	public BlockEditorUpdateMessage(int x, int y, int z, String action, NBTTagCompound data) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.action = action;
		this.data = data;
	}

	public BlockEditorUpdateMessage(int entity, String action, NBTTagCompound data) {
		this(entity, 0, 0, action, data);
		isEntity = true;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		isEntity = buf.readBoolean();
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		action = ByteBufUtils.readUTF8String(buf);
		data = ByteBufUtils.readTag(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeBoolean(isEntity);
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		ByteBufUtils.writeUTF8String(buf, action);
		ByteBufUtils.writeTag(buf, data);
	}
}
