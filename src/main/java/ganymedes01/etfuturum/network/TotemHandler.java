package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.TotemAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class TotemHandler implements IMessageHandler<TotemMessage, IMessage> {

	@Override
	public IMessage onMessage(TotemMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(TotemMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		Entity entity = world == null ? null : world.getEntityByID(message.entityId);
		if (entity != null) {
			TotemAnimation.INSTANCE.start(entity);
		}
	}
}
