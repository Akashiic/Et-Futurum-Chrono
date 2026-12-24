package ganymedes01.etfuturum.mixins.early.curses;

import ganymedes01.etfuturum.enchantment.Curse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class MixinSlot {

	@Shadow
	@Final
	public IInventory inventory;

	@Shadow
	public abstract int getSlotIndex();

	@Shadow
	public abstract ItemStack getStack();

	@Inject(method = "canTakeStack", at = @At("HEAD"), cancellable = true)
	private void keepBoundArmor(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (inventory instanceof InventoryPlayer playerInventory && getSlotIndex() >= playerInventory.mainInventory.length && !player.capabilities.isCreativeMode && Curse.isBound(getStack())) {
			cir.setReturnValue(false);
		}
	}
}
