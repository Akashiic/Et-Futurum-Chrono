package ganymedes01.etfuturum.mixins.early.furnaces;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.core.utils.FurnaceRules;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnace;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotFurnace.class)
public abstract class MixinSlotFurnace extends Slot {

	@Shadow
	private EntityPlayer thePlayer;

	private MixinSlotFurnace(IInventory inventory, int index, int x, int y) {
		super(inventory, index, x, y);
	}

	/**
	 * The furnace itself knows how much it has cooked.
	 */
	@ModifyExpressionValue(method = "onCrafting(Lnet/minecraft/item/ItemStack;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/crafting/FurnaceRecipes;func_151398_b(Lnet/minecraft/item/ItemStack;)F"))
	private float leaveToFurnace(float experience) {
		return FurnaceRules.storesExperience(inventory) ? 0 : experience;
	}

	@Inject(method = "onCrafting(Lnet/minecraft/item/ItemStack;)V", at = @At("TAIL"))
	private void giveAll(ItemStack stack, CallbackInfo ci) {
		FurnaceRules.dropExperience(thePlayer.worldObj, inventory, thePlayer.posX, thePlayer.posY + 0.5D, thePlayer.posZ + 0.5D);
	}
}
