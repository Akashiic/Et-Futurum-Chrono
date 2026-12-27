package ganymedes01.etfuturum.client.hand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemStack;

/**
 * How the hand goes down and comes back with another item.
 */
@SideOnly(Side.CLIENT)
public final class EquipAnimation {

	/** The most that it moves in a tick. */
	public static final float SPEED = 0.4F;
	/** The item is exchanged when the hand is lower than this. */
	public static final float HIDDEN = 0.1F;

	private EquipAnimation() {
	}

	/**
	 * Newer versions only show it for items that are different, and damage doesn't count.
	 */
	public static boolean isSkipped(ItemStack shown, ItemStack held, boolean sameSlot) {
		if (shown == null || held == null || shown == held && sameSlot || shown.getItem() != held.getItem()) {
			return false;
		}
		if (!held.isItemStackDamageable() && shown.getItemDamage() != held.getItemDamage()) {
			return false;
		}
		//Many mods write into their items all the time
		return sameSlot || shown.stackSize == held.stackSize && ItemStack.areItemStackTagsEqual(shown, held);
	}

	/**
	 * Both hands are at the paddles then.
	 */
	public static boolean isPaddling(EntityPlayerSP player) {
		return player.ridingEntity instanceof EntityNewBoat boat && boat.getControllingPassenger() == player
				&& (player.movementInput.moveForward != 0 || player.movementInput.moveStrafe != 0);
	}
}
