package ganymedes01.etfuturum.mixins.early.blocktextures.client;

import net.minecraft.block.BlockQuartz;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The bottom of a quartz block looks like its top. The slabs and stairs take their textures from it.
 */
@Mixin(BlockQuartz.class)
public abstract class MixinBlockQuartz {

	@Shadow
	public abstract IIcon getIcon(int side, int meta);

	@Inject(method = "getIcon", at = @At("HEAD"), cancellable = true)
	private void useTopForBottom(int side, int meta, CallbackInfoReturnable<IIcon> cir) {
		if (side == 0 && (meta < 1 || meta > 4)) {
			cir.setReturnValue(getIcon(1, meta));
		}
	}
}
