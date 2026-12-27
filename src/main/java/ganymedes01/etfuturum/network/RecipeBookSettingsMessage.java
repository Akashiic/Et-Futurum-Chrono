package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * The player has opened or closed a recipe book, or changed what it shows.
 */
public class RecipeBookSettingsMessage implements IMessage {

	public int settings;

	public RecipeBookSettingsMessage() {
	}

	public RecipeBookSettingsMessage(int settings) {
		this.settings = settings;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		settings = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(settings);
	}
}
