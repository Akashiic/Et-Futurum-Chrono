package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * Says if the scores of an objective are the health of the players. The game only sends its names.
 */
public class HealthScoresMessage implements IMessage {

	public String objective = "";
	public boolean isHealth;

	public HealthScoresMessage() {
	}

	public HealthScoresMessage(String objective, boolean isHealth) {
		this.objective = objective;
		this.isHealth = isHealth;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		objective = ByteBufUtils.readUTF8String(buf);
		isHealth = buf.readBoolean();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		ByteBufUtils.writeUTF8String(buf, objective);
		buf.writeBoolean(isHealth);
	}
}
