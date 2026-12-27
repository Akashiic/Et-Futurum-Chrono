package ganymedes01.etfuturum.client.hand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderEye;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;

/**
 * The arm swings after an item or a mob has been used. This is only seen by the player: the packet for it is the same as for an attack, and
 * plugins would take it for a click with the left button.
 */
@SideOnly(Side.CLIENT)
public final class UseSwing {

	private UseSwing() {
	}

	/**
	 * @param changed If the stack has changed. The game doesn't know more than that, and in creative mode nothing changes.
	 */
	public static void onItemUsed(EntityPlayer player, ItemStack stack, boolean changed) {
		if (player.isUsingItem()) {
			//Eating or drawing a bow, for example
			return;
		}
		boolean thrown = !changed && player.capabilities.isCreativeMode && isThrown(stack);
		if (changed || thrown) {
			swing(player);
		}
		if (thrown) {
			ItemRenderer renderer = Minecraft.getMinecraft().entityRenderer.itemRenderer;
			(ConfigMechanics.enableOffhand ? OffhandRenderer.getRenderer(renderer) : renderer).resetEquippedProgress2();
		}
	}

	private static boolean isThrown(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof ItemSnowball || item instanceof ItemEgg || item instanceof ItemExpBottle || item instanceof ItemEnderEye
				|| item instanceof ItemPotion && ItemPotion.isSplash(stack.getItemDamage());
	}

	public static void swing(EntityPlayer player) {
		//Some mods with an off hand of their own select another slot to use it. That is not the main hand.
		if (player != Minecraft.getMinecraft().thePlayer || player.isSwingInProgress || player.inventory.currentItem >= InventoryPlayer.getHotbarSize()) {
			return;
		}
		player.swingProgressInt = -1;
		player.isSwingInProgress = true;
		if (ConfigMechanics.enableOffhand) {
			Offhand.getState(player).setSwinging(Offhand.isSwapped(player));
		}
	}
}
