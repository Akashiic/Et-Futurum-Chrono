package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.entities.EntityZombieVillager;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class VillagerLookHandler implements IMessageHandler<VillagerLookMessage, IMessage> {

	@Override
	public IMessage onMessage(VillagerLookMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(VillagerLookMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		Entity entity = world == null ? null : world.getEntityByID(message.entityId);
		if (entity instanceof EntityZombieVillager zombie) {
			zombie.setLook(message.job, message.level, message.biome);
			return;
		}
		VillagerData data = VillagerData.get(entity);
		if (data != null) {
			data.setLook(message.job, message.level, message.biome, message.isUnhappy);
		}
	}
}
