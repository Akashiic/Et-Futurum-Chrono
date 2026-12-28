package ganymedes01.etfuturum.mixins.early.blockuse;

import ganymedes01.etfuturum.items.ItemNewBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBoat;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The oak boat is placed like the others: where the player looks at, in the same direction, and only if there is enough space.
 */
@Mixin(ItemBoat.class)
public class MixinItemBoat {

	@Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
	private void placeNewBoat(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		cir.setReturnValue(ItemNewBoat.place(stack, world, player));
	}
}
