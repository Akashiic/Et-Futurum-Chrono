package ganymedes01.etfuturum.mixins.early.itemuse;

import ganymedes01.etfuturum.ducks.IItemUser;
import ganymedes01.etfuturum.items.IChangesWhileUsed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer implements IItemUser {

	@Shadow
	private ItemStack itemInUse;
	@Shadow
	private int itemInUseCount;

	@Override
	public ItemStack etfuturum$getUsedStack() {
		return itemInUse;
	}

	@Override
	public int etfuturum$getUseTicksLeft() {
		return itemInUseCount;
	}

	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void keepUsingChangedStack(CallbackInfo ci) {
		EntityPlayer player = (EntityPlayer) (Object) this;
		if (itemInUse == null || !player.worldObj.isRemote || !(itemInUse.getItem() instanceof IChangesWhileUsed)) {
			return;
		}
		ItemStack held = player.inventory.getCurrentItem();
		if (held != null && held != itemInUse && held.getItem() == itemInUse.getItem()) {
			itemInUse = held;
		}
	}
}
