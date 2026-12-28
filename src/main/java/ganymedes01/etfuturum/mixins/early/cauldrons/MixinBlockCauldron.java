package ganymedes01.etfuturum.mixins.early.cauldrons;

import ganymedes01.etfuturum.core.utils.CauldronInteractions;
import net.minecraft.block.BlockCauldron;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Only for the cauldron of the game: the ones of other mods can hold something else.
 */
@Mixin(BlockCauldron.class)
public class MixinBlockCauldron {

	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void useModernInteractions(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == Blocks.cauldron) {
			cir.setReturnValue(CauldronInteractions.use(world, x, y, z, player));
		}
	}

	@Inject(method = "fillWithRain", at = @At("HEAD"), cancellable = true)
	private void updateComparators(World world, int x, int y, int z, CallbackInfo ci) {
		if ((Object) this == Blocks.cauldron) {
			CauldronInteractions.fillWithRain(world, x, y, z);
			ci.cancel();
		}
	}
}
