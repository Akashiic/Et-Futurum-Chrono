package ganymedes01.etfuturum.mixins.early.shield.client;

import ganymedes01.etfuturum.items.ItemShield;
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

	/**
	 * Vanilla has already lowered it for a held item, by a tenth of half a turn.
	 */
	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void raiseShield(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayer player && player.isUsingItem() && ItemShield.isShield(player.getItemInUse()) && player.getItemInUse() == player.getHeldItem()) {
			bipedRightArm.rotateAngleX += -(float) Math.PI / 5 + MathHelper.clamp_float(bipedHead.rotateAngleX, -1.3962634F, 0.43633232F);
			bipedRightArm.rotateAngleY = -(float) Math.PI / 6 + MathHelper.clamp_float(bipedHead.rotateAngleY, -(float) Math.PI / 6, (float) Math.PI / 6);
		}
	}
}
