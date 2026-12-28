package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSpider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The left legs are mirrored in newer versions.
 */
@Mixin(ModelSpider.class)
public abstract class MixinModelSpider extends ModelBase {

	@Shadow
	public ModelRenderer spiderLeg2, spiderLeg4, spiderLeg6, spiderLeg8;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void etfuturum$mirrorLeftLegs(CallbackInfo ci) {
		if ((Object) this.getClass() == ModelSpider.class) {
			etfuturum$mirror(spiderLeg2);
			etfuturum$mirror(spiderLeg4);
			etfuturum$mirror(spiderLeg6);
			etfuturum$mirror(spiderLeg8);
		}
	}

	@Unique
	private static void etfuturum$mirror(ModelRenderer leg) {
		leg.cubeList.clear();
		leg.mirror = true;
		leg.addBox(-1, -1, -1, 16, 2, 2, 0);
	}
}
