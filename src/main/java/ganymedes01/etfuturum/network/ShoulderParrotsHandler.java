package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class ShoulderParrotsHandler implements IMessageHandler<ShoulderParrotsMessage, IMessage> {

	@Override
	public IMessage onMessage(ShoulderParrotsMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(ShoulderParrotsMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		if (world != null && world.getEntityByID(message.playerId) instanceof EntityPlayer player) {
			EtFuturumPlayer data = EtFuturumPlayer.get(player);
			data.setShoulderVariant(EtFuturumPlayer.LEFT_SHOULDER, message.left);
			data.setShoulderVariant(EtFuturumPlayer.RIGHT_SHOULDER, message.right);
		}
	}
}
