package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.storage.AnimalVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class AnimalVariantHandler implements IMessageHandler<AnimalVariantMessage, IMessage> {

	@Override
	public IMessage onMessage(AnimalVariantMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(AnimalVariantMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		Entity animal = world == null ? null : world.getEntityByID(message.entityId);
		AnimalVariant variant = animal == null ? null : AnimalVariant.get(animal);
		if (variant != null) {
			variant.setName(message.variant);
		}
	}
}
