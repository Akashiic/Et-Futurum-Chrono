package ganymedes01.etfuturum.mixins.early.tooluse;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * In 1.7.10 pearls can't be thrown in creative mode.
 * After the one of BugTorch, which replaces the whole method.
 */
@Mixin(value = ItemEnderPearl.class, priority = 1100)
public class MixinItemEnderPearl {

	@ModifyExpressionValue(method = "onItemRightClick", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerCapabilities;isCreativeMode:Z"))
	private boolean etfuturum$throwInCreativeMode(boolean isCreativeMode) {
		return false;
	}

	@Inject(method = "onItemRightClick", at = @At("RETURN"))
	private void etfuturum$keepInCreativeMode(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		if (player.capabilities.isCreativeMode) {
			stack.stackSize++;
		}
	}
}
