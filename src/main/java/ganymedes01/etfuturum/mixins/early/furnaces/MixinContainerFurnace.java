package ganymedes01.etfuturum.mixins.early.furnaces;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.inventory.slot.SlotFurnaceFuel;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ContainerFurnace.class)
public class MixinContainerFurnace {

	@WrapOperation(method = "<init>", at = @At(value = "NEW", target = "(Lnet/minecraft/inventory/IInventory;III)Lnet/minecraft/inventory/Slot;", ordinal = 1))
	private Slot onlyTakeFuel(IInventory inventory, int index, int x, int y, Operation<Slot> original) {
		return new SlotFurnaceFuel(inventory, index, x, y);
	}
}
