package ganymedes01.etfuturum.mixins.early.blockuse;

import net.minecraft.block.BlockCake;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockCake.class)
public class MixinBlockCake {

	/**
	 * The item is used instead, for example to place a block next to the cake.
	 */
	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void leaveClickToItem(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if (!player.canEat(false)) {
			cir.setReturnValue(false);
		}
	}

	/**
	 * Hitting a cake doesn't eat it.
	 */
	@Inject(method = "onBlockClicked", at = @At("HEAD"), cancellable = true)
	private void onlyBreak(World world, int x, int y, int z, EntityPlayer player, CallbackInfo ci) {
		ci.cancel();
	}
}
