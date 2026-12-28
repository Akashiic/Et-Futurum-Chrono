package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Creepers of this version float above the ground. In newer versions their legs also start with the other side.
 */
@Mixin(ModelCreeper.class)
public abstract class MixinModelCreeper extends ModelBase {

	@Shadow
	public ModelRenderer leg1, leg2, leg3, leg4;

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

	@Inject(method = "setRotationAngles", at = @At("RETURN"))
	private void etfuturum$startWithOtherLegs(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if ((Object) this.getClass() == ModelCreeper.class) {
			leg1.rotateAngleX = -leg1.rotateAngleX;
			leg2.rotateAngleX = -leg2.rotateAngleX;
			leg3.rotateAngleX = -leg3.rotateAngleX;
			leg4.rotateAngleX = -leg4.rotateAngleX;
		}
	}
}
