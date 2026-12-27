package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells a client in the End if the player fights the dragon, and how much health it has left.
 */
public class DragonFightMessage implements IMessage {

	boolean isFighting;
	float health;
	String name = "";

	public DragonFightMessage() {
	}

	/**
	 * @param health From 0 to 1
	 * @param name   Empty if the dragon has no name of its own
	 */
	public DragonFightMessage(boolean isFighting, float health, String name) {
		this.isFighting = isFighting;
		if (isFighting) {
			this.health = health;
			this.name = name;
		}
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		isFighting = buf.readBoolean();
		if (isFighting) {
			health = buf.readFloat();
			name = ByteBufUtils.readUTF8String(buf);
		}
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeBoolean(isFighting);
		if (isFighting) {
			buf.writeFloat(health);
			ByteBufUtils.writeUTF8String(buf, name);
		}
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof DragonFightMessage message && message.isFighting == isFighting && message.health == health && message.name.equals(name);
	}

	@Override
	public int hashCode() {
		return Float.hashCode(health) * 31 + name.hashCode();
	}
}
