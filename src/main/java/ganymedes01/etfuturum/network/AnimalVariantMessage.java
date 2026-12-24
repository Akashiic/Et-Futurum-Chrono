package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells a client which look an animal has.
 */
public class AnimalVariantMessage implements IMessage {

	public int entityId;
	public String variant;

	public AnimalVariantMessage() {
	}

	public AnimalVariantMessage(int entityId, String variant) {
		this.entityId = entityId;
		this.variant = variant;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityId = buf.readInt();
		variant = ByteBufUtils.readUTF8String(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityId);
		ByteBufUtils.writeUTF8String(buf, variant);
	}
}
