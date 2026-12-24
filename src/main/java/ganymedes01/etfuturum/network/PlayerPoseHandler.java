package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class PlayerPoseHandler implements IMessageHandler<PlayerPoseMessage, IMessage> {

	@Override
	public IMessage onMessage(PlayerPoseMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(PlayerPoseMessage message) {
		Minecraft.getMinecraft().func_152344_a(new PoseTask(message));
	}

	@SideOnly(Side.CLIENT)
	private static final class PoseTask implements Runnable {

		private final PlayerPoseMessage message;

		private PoseTask(PlayerPoseMessage message) {
			this.message = message;
		}

		@Override
		public void run() {
			World world = Minecraft.getMinecraft().theWorld;
			//The settings of the server can differ from those of the client
			if (world != null && ConfigFunctions.arePlayerPosesEnabled() && world.getEntityByID(message.playerId) instanceof EntityPlayer player && player != Minecraft.getMinecraft().thePlayer) {
				PlayerPoses.setPose(player, message.pose);
			}
		}
	}
}
