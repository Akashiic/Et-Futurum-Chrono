package ganymedes01.etfuturum.mixins.early.trident.client;

import ganymedes01.etfuturum.entities.ITridentUser;
import ganymedes01.etfuturum.items.ItemTrident;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public class MixinModelBiped {

	@Shadow
	public ModelRenderer bipedRightArm;

	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void holdTridentUp(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayer player ? player.isUsingItem() && player.getItemInUse().getItem() instanceof ItemTrident : entity instanceof ITridentUser user && user.isAimingTrident()) {
			bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F - (float) Math.PI;
			bipedRightArm.rotateAngleY = 0;
		}
	}
}
