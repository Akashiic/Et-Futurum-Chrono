package ganymedes01.etfuturum.mixins.early.jukebox;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.ducks.IModernJukebox;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntityHopper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TileEntityHopper.class)
public class MixinTileEntityHopper {

	/**
	 * A hopper takes things out to try if they fit, which would start the music again and again
	 */
	@WrapMethod(method = "func_145892_a")
	private static boolean etfuturum$needSpaceForRecord(IHopper hopper, IInventory inventory, int slot, int side, Operation<Boolean> original) {
		return (!(inventory instanceof IModernJukebox) || etfuturum$hasFreeSlot(hopper)) && original.call(hopper, inventory, slot, side);
	}

	@Unique
	private static boolean etfuturum$hasFreeSlot(IInventory inventory) {
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			if (inventory.getStackInSlot(i) == null) {
				return true;
			}
		}
		return false;
	}
}
