package ganymedes01.etfuturum.mixins.early.blocktextures.client;

import net.minecraft.block.BlockJukebox;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockJukebox.class)
public class MixinBlockJukebox {

	@Unique
	private IIcon etfuturum$bottomIcon;

	@Inject(method = "registerBlockIcons", at = @At("TAIL"))
	private void registerBottom(IIconRegister reg, CallbackInfo ci) {
		etfuturum$bottomIcon = reg.registerIcon("jukebox_bottom");
	}

	@Inject(method = "getIcon", at = @At("HEAD"), cancellable = true)
	private void useBottom(int side, int meta, CallbackInfoReturnable<IIcon> cir) {
		if (side == 0) {
			cir.setReturnValue(etfuturum$bottomIcon);
		}
	}
}
