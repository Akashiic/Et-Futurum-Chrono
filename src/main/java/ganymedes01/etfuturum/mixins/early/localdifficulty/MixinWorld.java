package ganymedes01.etfuturum.mixins.early.localdifficulty;

import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class MixinWorld {

	/**
	 * The same chances are multiplied with it in newer versions.
	 */
	@Inject(method = "func_147473_B", at = @At("HEAD"), cancellable = true)
	private void useModernDifficulty(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
		cir.setReturnValue(RegionalDifficulty.getSpecialMultiplier((World) (Object) this, x, z));
	}
}
