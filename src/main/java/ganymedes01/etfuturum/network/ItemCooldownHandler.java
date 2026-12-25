package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemCooldownHandler implements IMessageHandler<ItemCooldownMessage, IMessage> {

	@Override
	public IMessage onMessage(ItemCooldownMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(ItemCooldownMessage message) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		Item item = Item.getItemById(message.itemID);
		if (player == null || item == null) {
			return;
		}
		ItemCooldowns.start(player, item, message.ticks);
		ItemStack used = player.getItemInUse();
		if (used != null && used.getItem() == item && item instanceof ItemShield) {
			player.clearItemInUse();
		}
	}
}
