package ganymedes01.etfuturum.mixins.early.spear.client;

import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {

	@Shadow
	private ItemStack itemInUse;
	@Shadow
	public InventoryPlayer inventory;

	/**
	 * The server sends a new stack when the spear is damaged, which would end the charge.
	 */
	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void keepCharging(CallbackInfo ci) {
		if (itemInUse == null || !((EntityPlayer) (Object) this).worldObj.isRemote || !ItemSpear.isSpear(itemInUse)) {
			return;
		}
		ItemStack held = inventory.getCurrentItem();
		if (held != null && held != itemInUse && held.getItem() == itemInUse.getItem()) {
			itemInUse = held;
		}
	}
}
