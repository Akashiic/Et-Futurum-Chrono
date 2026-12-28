package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

/**
 * Shears take armor, carpets and saddles off animals. Those with other equipment do it by themselves.
 */
public final class EquipmentShearingHandler {

	public static final EquipmentShearingHandler INSTANCE = new EquipmentShearingHandler();

	private static final int SADDLE_SLOT = 0;
	private static final int ARMOR_SLOT = 1;

	private EquipmentShearingHandler() {
	}

	/**
	 * After the one for leads, which are cut first.
	 */
	@SubscribeEvent
	public void onInteract(EntityInteractEvent event) {
		EntityPlayer player = event.entityPlayer;
		ItemStack held = player.getHeldItem();
		if (player.worldObj.isRemote || held == null || !(held.getItem() instanceof ItemShears) || player.isSneaking() || !(event.target instanceof EntityLiving)) {
			return;
		}
		EntityLiving animal = (EntityLiving) event.target;
		if (animal.riddenByEntity == null && animal.isEntityAlive() && ModernMobs.isKnown(animal) && shear(animal)) {
			VibrationManager.emit(animal.worldObj, VibrationEvent.SHEAR, animal.posX, animal.boundingBox.minY, animal.posZ, player, null);
			held.damageItem(1, player);
			if (held.stackSize <= 0) {
				player.destroyCurrentEquippedItem();
			}
			event.setCanceled(true);
		}
	}

	private static boolean shear(EntityLiving animal) {
		if (animal instanceof EntityHorse) {
			IInventory equipment = ((EntityHorse) animal).horseChest;
			return takeOff(animal, equipment, ARMOR_SLOT, "horse_armor") || takeOff(animal, equipment, SADDLE_SLOT, "saddle");
		}
		if (animal instanceof EntityLlama) {
			return takeOff(animal, ((EntityLlama) animal).getInventory(), EntityLlama.CARPET_SLOT, "llama_carpet");
		}
		if (animal instanceof EntityPig && ((EntityPig) animal).getSaddled()) {
			((EntityPig) animal).setSaddled(false);
			drop(animal, new ItemStack(Items.saddle), "saddle");
			return true;
		}
		if (animal instanceof EntityStrider && ((EntityStrider) animal).isSaddled()) {
			((EntityStrider) animal).setSaddled(false);
			drop(animal, new ItemStack(Items.saddle), "saddle");
			return true;
		}
		return false;
	}

	private static boolean takeOff(Entity animal, IInventory equipment, int slot, String sound) {
		ItemStack worn = equipment.getStackInSlot(slot);
		if (worn == null) {
			return false;
		}
		equipment.setInventorySlotContents(slot, null);
		drop(animal, worn, sound);
		return true;
	}

	private static void drop(Entity animal, ItemStack stack, String sound) {
		animal.entityDropItem(stack, (float) animal.getMountedYOffset());
		animal.playSound(Reference.MCAssetVer + ":item." + sound + ".unequip", 1, 1);
	}
}
