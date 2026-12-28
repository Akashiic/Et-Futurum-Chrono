package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipesMapCloning;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Copies of exploration maps stay exploration maps.
 */
@Mixin(RecipesMapCloning.class)
public class MixinRecipesMapCloning {

	@Inject(method = "getCraftingResult", at = @At("RETURN"))
	private void copyExplorationMap(InventoryCrafting inventory, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		for (int slot = 0; result != null && slot < inventory.getSizeInventory(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack != null && stack.getItem() == Items.filled_map && ExplorationMaps.getMap(stack) != null) {
				result.setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
			}
		}
	}
}
