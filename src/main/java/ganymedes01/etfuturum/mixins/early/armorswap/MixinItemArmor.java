package ganymedes01.etfuturum.mixins.early.armorswap;

import ganymedes01.etfuturum.items.equipment.ArmorSwap;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemArmor.class)
public class MixinItemArmor {

	@Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
	private void swapArmor(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		int slot = EntityLiving.getArmorPosition(stack) - 1;
		if (slot >= 0 && player.getCurrentArmor(slot) != null) {
			cir.setReturnValue(ArmorSwap.swap(player, stack, slot));
		}
	}
}
