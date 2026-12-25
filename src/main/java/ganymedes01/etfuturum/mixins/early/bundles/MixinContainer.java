package ganymedes01.etfuturum.mixins.early.bundles;

import ganymedes01.etfuturum.items.BundleClicks;
import ganymedes01.etfuturum.items.ItemBundle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

@Mixin(Container.class)
public abstract class MixinContainer {

	private static final int DRAG_MODE = 5;
	private static final int DRAG_ADDED = 1;
	private static final int DRAG_END = 2;

	@Shadow
	public List<Slot> inventorySlots;
	@Shadow
	private int field_94535_f; //The mouse button of a drag
	@Shadow
	private int field_94536_g; //The last event of a drag
	@Shadow
	private Set<Slot> field_94537_h; //The slots of a drag

	@Shadow
	public abstract ItemStack slotClick(int slotId, int button, int mode, EntityPlayer player);

	@Shadow
	protected abstract void func_94533_d(); //Ends a drag

	@Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
	private void clickBundle(int slotId, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		if (mode == DRAG_MODE) {
			//The mouse moves a little in many clicks
			if ((button & 3) == DRAG_END && field_94536_g == DRAG_ADDED && field_94537_h.size() == 1 && ItemBundle.isBundle(player.inventory.getItemStack())) {
				Slot slot = field_94537_h.iterator().next();
				int dragButton = field_94535_f;
				func_94533_d();
				cir.setReturnValue(slotClick(slot.slotNumber, dragButton, 0, player));
			}
			return;
		}
		if (slotId >= 0 && slotId < inventorySlots.size() && inventorySlots.get(slotId) != null && BundleClicks.onClick(inventorySlots.get(slotId), button, mode, player)) {
			cir.setReturnValue(null);
		}
	}
}
