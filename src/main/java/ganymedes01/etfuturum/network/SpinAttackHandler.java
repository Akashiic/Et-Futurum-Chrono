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

public class SpinAttackHandler implements IMessageHandler<SpinAttackMessage, IMessage> {

	private static final double BOUNCE = -0.2D;

	@Override
	public IMessage onMessage(SpinAttackMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(SpinAttackMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		if (world == null || !(world.getEntityByID(message.entityId) instanceof EntityPlayer player)) {
			return;
		}
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		boolean self = player == Minecraft.getMinecraft().thePlayer;
		if (message.ticks > 0) {
			//The player itself has already started
			if (!self) {
				data.startSpinAttack(player, message.ticks);
			}
			return;
		}
		data.stopSpinAttack();
		if (self && message.hit) {
			player.motionX *= BOUNCE;
			player.motionY *= BOUNCE;
			player.motionZ *= BOUNCE;
		}
	}
}
