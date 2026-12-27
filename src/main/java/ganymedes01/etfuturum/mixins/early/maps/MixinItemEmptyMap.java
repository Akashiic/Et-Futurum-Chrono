package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEmptyMap;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Maps from chests that nobody opened, for example if a hopper emptied them.
 */
@Mixin(ItemEmptyMap.class)
public abstract class MixinItemEmptyMap extends ItemMapBase {

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
		super.onUpdate(stack, world, entity, slot, isHeld);
		if (!world.isRemote && entity instanceof EntityPlayer player && ExplorationMaps.isUnlocated(stack)
				&& slot < player.inventory.getSizeInventory() && player.inventory.getStackInSlot(slot) == stack) {
			player.inventory.setInventorySlotContents(slot, ExplorationMaps.locate(stack, world, player));
		}
	}

	/**
	 * Only in the moment before the game updates the inventory.
	 */
	@Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
	private void keepUnlocated(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		if (ExplorationMaps.isUnlocated(stack)) {
			cir.setReturnValue(stack);
		}
	}
}
