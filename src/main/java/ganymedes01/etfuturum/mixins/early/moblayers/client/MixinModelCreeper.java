package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Creepers of this version float above the ground.
 */
@Mixin(ModelCreeper.class)
public abstract class MixinModelCreeper extends ModelBase {

	@Unique
	private static final int etfuturum$HEIGHT_ABOVE_GROUND = 2;

	@Inject(method = "<init>(F)V", at = @At("RETURN"))
	private void etfuturum$standOnGround(float size, CallbackInfo ci) {
		if ((Object) this.getClass() == ModelCreeper.class) {
			for (Object part : boxList) {
				((ModelRenderer) part).rotationPointY += etfuturum$HEIGHT_ABOVE_GROUND;
			}
		}
	}
}
