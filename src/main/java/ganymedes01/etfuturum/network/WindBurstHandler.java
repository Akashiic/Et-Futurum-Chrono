package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class WindBurstHandler implements IMessageHandler<WindBurstMessage, IMessage> {

	@Override
	public IMessage onMessage(WindBurstMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(WindBurstMessage message) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null) {
			return;
		}
		if (message.pushX != 0 || message.pushY != 0 || message.pushZ != 0) {
			Entity moved = player.ridingEntity == null ? player : player.ridingEntity;
			moved.addVelocity(message.pushX, message.pushY, message.pushZ);
		}
		CustomParticles.spawnGustEmitter(player.worldObj, message.x, message.y, message.z, message.large);
	}
}
