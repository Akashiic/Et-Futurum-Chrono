package ganymedes01.etfuturum.mixins.early.gamerules;

import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.block.BlockVine;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(BlockVine.class)
public class MixinBlockVine {

	@Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
	private void dontSpread(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		if (!world.isRemote && !ModernGameRule.VINES_SPREAD.isEnabled(world)) {
			ci.cancel();
		}
	}
}
