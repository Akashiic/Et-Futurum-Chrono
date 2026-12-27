package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.crafting.RecipesMapExtending;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Exploration maps can't be zoomed out.
 */
@Mixin(RecipesMapExtending.class)
public class MixinRecipesMapExtending {

	@Inject(method = "matches(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Z", at = @At("HEAD"), cancellable = true)
	private void refuseExplorationMaps(InventoryCrafting inventory, World world, CallbackInfoReturnable<Boolean> cir) {
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			if (ExplorationMaps.getMap(inventory.getStackInSlot(slot)) != null) {
				cir.setReturnValue(false);
				return;
			}
		}
	}
}
