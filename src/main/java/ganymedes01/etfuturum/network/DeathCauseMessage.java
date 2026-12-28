package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Tells the player who died why it was, for the screen that is shown then.
 */
public class DeathCauseMessage implements IMessage {

	/** As JSON. Empty when the messages of the deaths are off */
	public String cause = "";

	public DeathCauseMessage() {
	}

	public DeathCauseMessage(String cause) {
		this.cause = cause;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		cause = ByteBufUtils.readUTF8String(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		ByteBufUtils.writeUTF8String(buf, cause);
	}
}
