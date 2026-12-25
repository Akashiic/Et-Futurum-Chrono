package ganymedes01.etfuturum.ducks;

import net.minecraft.item.ItemStack;

/**
 * What EntityPlayer only tells on the client.
 */
public interface IItemUser {

	/**
	 * @return The stack that is being used, or null
	 */
	ItemStack etfuturum$getUsedStack();

	int etfuturum$getUseTicksLeft();
}
