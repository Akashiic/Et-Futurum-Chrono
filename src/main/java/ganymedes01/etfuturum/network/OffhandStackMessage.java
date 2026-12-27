package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;

/**
 * What a player has in the off hand.
 */
public class OffhandStackMessage implements IMessage {

	public int entityId;
	public ItemStack stack;

	public OffhandStackMessage() {
	}

	public OffhandStackMessage(int entityId, ItemStack stack) {
		this.entityId = entityId;
		this.stack = ItemStack.copyItemStack(stack);
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityId = buf.readInt();
		stack = ByteBufUtils.readItemStack(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityId);
		ByteBufUtils.writeItemStack(buf, stack);
	}
}
