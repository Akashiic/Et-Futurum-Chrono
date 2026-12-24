package ganymedes01.etfuturum.mixins.early.crossbow.client;

import ganymedes01.etfuturum.client.model.CrossbowPose;
import ganymedes01.etfuturum.entities.ICrossbowUser;
import ganymedes01.etfuturum.items.ItemCrossbow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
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
	@Shadow
	public ModelRenderer bipedLeftArm;

	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void poseWithCrossbow(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (!(entity instanceof EntityPlayer) && !(entity instanceof ICrossbowUser)) {
			return;
		}
		ItemStack held = ((EntityLivingBase) entity).getHeldItem();
		if (held == null || !(held.getItem() instanceof ItemCrossbow)) {
			return;
		}
		float partialTicks = Minecraft.getMinecraft().timer.renderPartialTicks;
		if (entity instanceof ICrossbowUser user && user.isChargingCrossbow()) {
			CrossbowPose.charge(bipedRightArm, bipedLeftArm, user.getCrossbowCharge(partialTicks));
		} else if (entity instanceof EntityPlayer player && player.isUsingItem()) {
			CrossbowPose.charge(bipedRightArm, bipedLeftArm, (player.getItemInUseDuration() + partialTicks) / ItemCrossbow.getChargeTicks(held));
		} else if (ItemCrossbow.isCharged(held)) {
			CrossbowPose.hold(bipedHead, bipedRightArm, bipedLeftArm);
		}
	}
}
