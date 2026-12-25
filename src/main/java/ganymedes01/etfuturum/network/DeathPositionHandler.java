package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class DeathPositionHandler implements IMessageHandler<DeathPositionMessage, IMessage> {

	@Override
	public IMessage onMessage(DeathPositionMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(DeathPositionMessage message) {
		Minecraft.getMinecraft().func_152344_a/*addScheduledTask*/(new SetPosition(message));
	}

	/**
	 * Runs after the packet that came before the message, which can replace the player.
	 * It isn't a lambda because its body would stay in this class on a dedicated server.
	 */
	@SideOnly(Side.CLIENT)
	private static class SetPosition implements Runnable {

		private final DeathPositionMessage message;

		private SetPosition(DeathPositionMessage message) {
			this.message = message;
		}

		@Override
		public void run() {
			EntityPlayer player = Minecraft.getMinecraft().thePlayer;
			if (player != null) {
				EtFuturumPlayer.get(player).setDeathPosition(message.position, message.dimension);
			}
		}
	}
}
