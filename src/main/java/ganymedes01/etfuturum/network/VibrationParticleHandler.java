package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

public class VibrationParticleHandler implements IMessageHandler<VibrationParticleMessage, IMessage> {

	@Override
	public IMessage onMessage(VibrationParticleMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(VibrationParticleMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		if (world != null) {
			CustomParticles.spawnVibration(world, message.x, message.y, message.z, message.listenerX + 0.5D, message.listenerY + 0.5D, message.listenerZ + 0.5D, message.travelTime);
		}
	}
}
