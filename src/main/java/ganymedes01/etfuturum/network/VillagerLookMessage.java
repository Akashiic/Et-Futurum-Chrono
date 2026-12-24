package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import io.netty.buffer.ByteBuf;

/**
 * Tells a client what a villager wears.
 */
public class VillagerLookMessage implements IMessage {

	int entityId;
	VillagerJob job;
	int level;
	String biome;
	boolean isUnhappy;

	public VillagerLookMessage() {
	}

	public VillagerLookMessage(int entityId, VillagerJob job, int level, String biome, boolean isUnhappy) {
		this.entityId = entityId;
		this.job = job;
		this.level = level;
		this.biome = biome;
		this.isUnhappy = isUnhappy;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityId = buf.readInt();
		job = VillagerJob.byId(buf.readByte());
		level = buf.readByte();
		biome = ByteBufUtils.readUTF8String(buf);
		isUnhappy = buf.readBoolean();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityId);
		buf.writeByte(job.ordinal());
		buf.writeByte(level);
		ByteBufUtils.writeUTF8String(buf, biome);
		buf.writeBoolean(isUnhappy);
	}
}
