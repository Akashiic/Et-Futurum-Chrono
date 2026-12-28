package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.core.utils.helpers.CommandBlocks;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * Opens the GUI of a {@link IEditableTile}.
 */
public class BlockEditorOpenMessage implements IMessage {

	/** The ID of the entity if it is one. */
	public int x;
	public int y;
	public int z;
	public IEditableTile.Editor editor;
	public NBTTagCompound data;

	public BlockEditorOpenMessage() {
	}

	public <T extends TileEntity & IEditableTile> BlockEditorOpenMessage(T tile) {
		x = tile.xCoord;
		y = tile.yCoord;
		z = tile.zCoord;
		editor = tile.getEditor();
		data = tile.getEditorData();
	}

	public BlockEditorOpenMessage(EntityMinecartCommandBlock minecart) {
		x = minecart.getEntityId();
		editor = IEditableTile.Editor.COMMAND_MINECART;
		data = CommandBlocks.getEditorData(minecart.func_145822_e());
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
		editor = IEditableTile.Editor.VALUES[buf.readByte()];
		data = ByteBufUtils.readTag(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
		buf.writeByte(editor.ordinal());
		ByteBufUtils.writeTag(buf, data);
	}
}
