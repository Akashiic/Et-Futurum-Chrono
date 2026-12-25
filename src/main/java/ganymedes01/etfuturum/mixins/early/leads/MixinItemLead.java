package ganymedes01.etfuturum.mixins.early.leads;

import ganymedes01.etfuturum.leash.Leashes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemLead;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemLead.class)
public class MixinItemLead {

	@Inject(method = "func_150909_a", at = @At("HEAD"), cancellable = true)
	private static void tieBoatsToo(EntityPlayer player, World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(Leashes.moveToFence(player, world, x, y, z));
	}
}
