package ganymedes01.etfuturum.offhand;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * What the last uses of a hand have done on the server. The client uses the other hand if it saw nothing happen, but many items only do
 * something on the server. Without this, both hands would act with one click.
 */
public final class HandResults {

	private static final int REMEMBERED = 8;

	/** The last one is the lowest bit. */
	private int results;
	private boolean acted;
	private byte click;
	private boolean secondHandAllowed;

	/**
	 * Something has happened for sure.
	 */
	public void setActed() {
		acted = true;
	}

	/**
	 * Processes a packet with which the player uses a hand.
	 */
	public void record(EntityPlayerMP player, Runnable use) {
		acted = false;
		ItemStack held = player.inventory.getCurrentItem();
		ItemStack heldBefore = ItemStack.copyItemStack(held);
		Container container = player.openContainer;
		World world = player.worldObj;
		int entities = world.loadedEntityList.size();
		Entity vehicle = player.ridingEntity;
		Entity hook = player.fishEntity;
		boolean wasUsing = player.isUsingItem();
		double x = player.posX;
		double y = player.posY;
		double z = player.posZ;
		use.run();
		if (player.openContainer != container || player.worldObj != world || world.loadedEntityList.size() != entities || player.ridingEntity != vehicle
				|| player.fishEntity != hook || player.isUsingItem() != wasUsing || player.posX != x || player.posY != y || player.posZ != z
				|| !ItemStack.areItemStacksEqual(heldBefore, player.inventory.getCurrentItem())) {
			acted = true;
		}
		results = results << 1 | (acted ? 1 : 0);
	}

	/**
	 * @param click      Different for every click
	 * @param firstCount How many packets the first hand has sent with that click
	 * @return If the first hand has done nothing
	 */
	boolean canUseSecondHand(byte click, int firstCount) {
		if (this.click != click) {
			this.click = click;
			int mask = (1 << Math.min(firstCount, REMEMBERED)) - 1;
			secondHandAllowed = (results & mask) == 0;
		}
		return secondHandAllowed;
	}
}
