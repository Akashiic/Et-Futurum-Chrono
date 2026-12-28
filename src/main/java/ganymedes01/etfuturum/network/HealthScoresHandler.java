package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.hud.PlayerList;
import net.minecraft.client.Minecraft;

public class HealthScoresHandler implements IMessageHandler<HealthScoresMessage, IMessage> {

	@Override
	public IMessage onMessage(HealthScoresMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(HealthScoresMessage message) {
		Minecraft.getMinecraft().func_152344_a/*addScheduledTask*/(() -> PlayerList.setHealthScores(message.objective, message.isHealth));
	}
}
