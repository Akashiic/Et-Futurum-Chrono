package ganymedes01.etfuturum.compat.backhand.shim.api.core;

import net.minecraft.item.ItemStack;

/**
 * Every EntityPlayer is one, see MixinEntityPlayer_Backhand.
 */
public interface IBackhandPlayer {

	void swingOffItem();

	float getOffSwingProgress(float partialTicks);

	void setOffhandItemInUse(boolean usingOffhand);

	boolean isOffhandItemInUse();

	boolean isUsingOffhand();

	void setMainhandSlot(int slot);

	ItemStack getMainhandItem();
}
