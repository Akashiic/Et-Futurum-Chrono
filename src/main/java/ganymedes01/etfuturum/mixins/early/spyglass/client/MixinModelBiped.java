package ganymedes01.etfuturum.mixins.early.spyglass.client;

import ganymedes01.etfuturum.client.renderer.item.SpyglassView;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public class MixinModelBiped {

	@Shadow
	public ModelRenderer bipedHead;
	@Shadow
	public ModelRenderer bipedRightArm;

	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void holdSpyglass(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayer player && SpyglassView.isUsing(player)) {
			bipedRightArm.rotateAngleX = MathHelper.clamp_float(bipedHead.rotateAngleX - 1.9198622F - (entity.isSneaking() ? 0.2617994F : 0), -2.4F, 3.3F);
			bipedRightArm.rotateAngleY = bipedHead.rotateAngleY - 0.2617994F;
		}
	}
}
