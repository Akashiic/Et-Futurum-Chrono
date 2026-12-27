package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * What a player does with the off hand.
 */
public class OffhandActionMessage implements IMessage {

	public int entityId;
	public Action action;

	public OffhandActionMessage() {
	}

	public OffhandActionMessage(int entityId, Action action) {
		this.entityId = entityId;
		this.action = action;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityId = buf.readInt();
		action = Action.values()[buf.readUnsignedByte() % Action.values().length];
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityId);
		buf.writeByte(action.ordinal());
	}

	public enum Action {
		SWING,
		/** Is about to use the item in the off hand. */
		USE,
		USE_MAIN_HAND,
		/** To the player who does it: the server has only used the main hand. */
		CANCEL
	}
}
