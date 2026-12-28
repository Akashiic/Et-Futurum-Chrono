package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import ganymedes01.etfuturum.shapes.WallAttachment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemSign.class)
public class MixinItemSign {

	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void etfuturum$findHolder(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir,
									  @Local(argsOnly = true, ordinal = 0) LocalIntRef holderX, @Local(argsOnly = true, ordinal = 1) LocalIntRef holderY,
									  @Local(argsOnly = true, ordinal = 2) LocalIntRef holderZ, @Local(argsOnly = true, ordinal = 3) LocalIntRef holderSide) {
		int[] holder = WallAttachment.getSignHolder(world, x, y, z, side, player);
		if (holder == null) {
			cir.setReturnValue(false);
		} else {
			holderX.set(holder[0]);
			holderY.set(holder[1]);
			holderZ.set(holder[2]);
			holderSide.set(holder[3]);
		}
	}
}
