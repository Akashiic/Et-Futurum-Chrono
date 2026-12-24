package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

public class StopSoundMessage implements IMessage {

	/** Empty for all. */
	public String category = "";
	/** Empty for all. */
	public String sound = "";

	public StopSoundMessage() {
	}

	public StopSoundMessage(String category, String sound) {
		this.category = category;
		this.sound = sound;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		category = ByteBufUtils.readUTF8String(buf);
		sound = ByteBufUtils.readUTF8String(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		ByteBufUtils.writeUTF8String(buf, category);
		ByteBufUtils.writeUTF8String(buf, sound);
	}
}
