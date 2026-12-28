package ganymedes01.etfuturum.leash;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

/**
 * Leads between mobs and on boats, and shears that cut them.
 */
public class LeashEventHandler {

	public static final LeashEventHandler INSTANCE = new LeashEventHandler();

	private LeashEventHandler() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onInteract(EntityInteractEvent event) {
		EntityPlayer player = event.entityPlayer;
		if (player.worldObj.isRemote) {
			//The chest of a boat opens on the server, but nobody should get into the boat before that
			if (event.target instanceof EntityNewBoat && isLeashClick(player, event.target)) {
				event.setCanceled(true);
			}
			return;
		}
		if (use(player, event.target)) {
			event.setCanceled(true);
		}
	}

	private static boolean isLeashClick(EntityPlayer player, Entity target) {
		ItemStack stack = player.getHeldItem();
		return Leashes.getHolder(target) == player || stack != null && stack.getItem() == Items.lead;
	}

	private static boolean use(EntityPlayer player, Entity target) {
		ItemStack stack = player.getHeldItem();
		boolean isKnot = target instanceof EntityLeashKnot;
		if (!isKnot && player.isSneaking() && Leashes.isLeashable(target) && !(target instanceof EntityLivingBase living && living.isChild()) && Leashes.move(player, target)) {
			Leashes.playSound(target, "item.lead.tied");
			VibrationManager.emit(target.worldObj, VibrationEvent.ENTITY_ACTION, target.posX, target.boundingBox.minY, target.posZ, player, null);
			return true;
		}
		if (stack != null && stack.getItem() instanceof ItemShears && cut(target)) {
			target.worldObj.playSoundAtEntity(target, Reference.MCAssetVer + ":item.shears.snip", 1, 1);
			stack.damageItem(1, player);
			VibrationManager.emit(target.worldObj, VibrationEvent.SHEAR, target.posX, target.boundingBox.minY, target.posZ, player, null);
			return true;
		}
		if (isKnot) {
			return useKnot(player, target);
		}
		Entity holder = Leashes.getHolder(target);
		boolean isBoat = target instanceof EntityNewBoat;
		if (isBoat && holder == player) {
			Leashes.untie(target, !player.capabilities.isCreativeMode);
			Leashes.playSound(target, "item.lead.untied");
			return true;
		}
		if (stack == null || stack.getItem() != Items.lead || holder instanceof EntityPlayer) {
			return false;
		}
		if (isBoat) {
			Leashes.untie(target, true);
			Leashes.tie(target, player);
			Leashes.playSound(target, "item.lead.tied");
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			return true;
		}
		if (holder != null && !(target instanceof EntityTameable pet && pet.isTamed() && !pet.func_152114_e/*isOwner*/(player))) {
			//The game ties the mob to the player once it is free
			Leashes.untie(target, true);
		}
		return false;
	}

	/**
	 * Drops the lead of the entity and those that are tied to it.
	 */
	public static boolean cut(Entity entity) {
		boolean wasTied = Leashes.getHolder(entity) != null;
		if (wasTied) {
			Leashes.untie(entity, true);
		}
		for (Entity tied : Leashes.getTiedTo(entity)) {
			Leashes.untie(tied, true);
			wasTied = true;
		}
		return wasTied;
	}

	/**
	 * Ties what the player holds to the knot, or gives the player what is tied to it.
	 *
	 * @return False if nothing is tied to it, the game removes it then
	 */
	private static boolean useKnot(EntityPlayer player, Entity knot) {
		if (Leashes.move(player, knot)) {
			Leashes.playSound(knot, "item.lead.tied");
			return true;
		}
		if (player.isSneaking()) {
			return true;
		}
		if (Leashes.move(knot, player)) {
			Leashes.playSound(knot, "item.lead.untied");
			return true;
		}
		return false;
	}

	/**
	 * @return If the lead of a mob may stay although its holder isn't there
	 */
	public static boolean isWaiting(EntityLiving entity) {
		return entity.ticksExisted <= 100;
	}
}
