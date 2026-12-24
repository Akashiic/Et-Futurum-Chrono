package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.spear.SpearState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class SpearHitHandler implements IMessageHandler<SpearHitMessage, IMessage> {

	@Override
	public IMessage onMessage(SpearHitMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(SpearHitMessage message) {
		World world = Minecraft.getMinecraft().theWorld;
		if (world == null || !(world.getEntityByID(message.entityID) instanceof EntityLivingBase attacker)) {
			return;
		}
		SpearState.get(attacker).setHit(attacker);
		ItemStack held = attacker.getHeldItem();
		if (ItemSpear.isSpear(held)) {
			world.playSound(attacker.posX, attacker.posY, attacker.posZ, ((ItemSpear) held.getItem()).getSound("hit"), 1, 1, false);
		}
	}
}
