package ganymedes01.etfuturum.mixins.early.offhand;

import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import xonin.backhand.api.core.IBackhandPlayer;

/**
 * Mods cast players to this interface, which comes from BackhandShim.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_Backhand implements IBackhandPlayer {

	@Override
	public void swingOffItem() {
		EntityPlayer player = (EntityPlayer) (Object) this;
		Offhand.run(player, player::swingItem);
	}

	@Override
	public float getOffSwingProgress(float partialTicks) {
		EntityPlayer player = (EntityPlayer) (Object) this;
		if (!Offhand.getState(player).isSwinging()) {
			return 0;
		}
		float progress = player.swingProgress - player.prevSwingProgress;
		return player.prevSwingProgress + (progress < 0 ? progress + 1 : progress) * partialTicks;
	}

	@Override
	public void setOffhandItemInUse(boolean usingOffhand) {
		Offhand.getState((EntityPlayer) (Object) this).setUsing(usingOffhand);
	}

	@Override
	public boolean isOffhandItemInUse() {
		return Offhand.isUsing((EntityPlayer) (Object) this);
	}

	@Override
	public boolean isUsingOffhand() {
		return Offhand.isSwapped((EntityPlayer) (Object) this) || isOffhandItemInUse();
	}

	/**
	 * There is nothing to remember, the selected slot stays that of the main hand.
	 */
	@Override
	public void setMainhandSlot(int slot) {
	}

	@Override
	public ItemStack getMainhandItem() {
		EntityPlayer player = (EntityPlayer) (Object) this;
		return Offhand.isSwapped(player) ? Offhand.getOther(player) : player.inventory.getCurrentItem();
	}
}
