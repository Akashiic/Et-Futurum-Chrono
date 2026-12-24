package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SonicBoomHandler implements IMessageHandler<SonicBoomMessage, IMessage> {

	private static final int STEPS_BEHIND_TARGET = 7;

	@Override
	public IMessage onMessage(SonicBoomMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(SonicBoomMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		if (world == null) {
			return;
		}
		Vec3 start = message.start;
		Vec3 direction = start.subtract(message.end);
		int steps = MathHelper.floor_double(direction.lengthVector()) + STEPS_BEHIND_TARGET;
		direction = direction.normalize();
		for (int i = 1; i < steps; i++) {
			CustomParticles.spawnSonicBoom(world, start.xCoord + direction.xCoord * i, start.yCoord + direction.yCoord * i, start.zCoord + direction.zCoord * i);
		}
	}
}
