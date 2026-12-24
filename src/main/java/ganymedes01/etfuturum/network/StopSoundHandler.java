package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.SoundStopper;
import net.minecraft.client.Minecraft;

public class StopSoundHandler implements IMessageHandler<StopSoundMessage, IMessage> {

	@Override
	public IMessage onMessage(StopSoundMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(StopSoundMessage message) {
		Minecraft.getMinecraft().func_152344_a/*addScheduledTask*/(new Task(message));
	}

	/**
	 * It isn't a lambda because its body would stay in this class on a dedicated server.
	 */
	@SideOnly(Side.CLIENT)
	private static class Task implements Runnable {

		private final StopSoundMessage message;

		private Task(StopSoundMessage message) {
			this.message = message;
		}

		@Override
		public void run() {
			SoundStopper.stop(message.category, message.sound);
		}
	}
}
