package ganymedes01.etfuturum.mixins.early.craftingtable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ContainerWorkbench.class)
public class MixinContainerWorkbench {

	private static final int GRID_START = 1;
	private static final int GRID_END = 10;

	/**
	 * Tries the grid before the other part of the inventory, for the items of the inventory (ordinal 1) and of the hotbar (ordinal 2).
	 */
	@WrapOperation(method = "transferStackInSlot", at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/inventory/ContainerWorkbench;mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z", ordinal = 1),
			@At(value = "INVOKE", target = "Lnet/minecraft/inventory/ContainerWorkbench;mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z", ordinal = 2)
	}, require = 0)
	private boolean moveToGrid(ContainerWorkbench container, ItemStack stack, int start, int end, boolean reverse, Operation<Boolean> original) {
		return original.call(container, stack, GRID_START, GRID_END, false) || original.call(container, stack, start, end, reverse);
	}
}
