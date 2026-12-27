package ganymedes01.etfuturum.mixins.early.offhand;

import ganymedes01.etfuturum.offhand.Offhand;
import ganymedes01.etfuturum.offhand.OffhandSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Container.class)
public class MixinContainer {

	@Unique
	private static final int ETFUTURUM$SWAP_MODE = 2;

	@Shadow
	public List<Slot> inventorySlots;

	@Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
	private void swapWithOffhand(int slotId, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		if (mode == ETFUTURUM$SWAP_MODE && button == Offhand.SWAP_BUTTON) {
			if (slotId >= 0 && slotId < inventorySlots.size() && Offhand.isAvailable(player) && player.inventory.getItemStack() == null) {
				OffhandSlot.swapWith(inventorySlots.get(slotId), player);
			}
			cir.setReturnValue(null);
		}
	}
}
