package ganymedes01.etfuturum.mixins.early.sneakpose.client;

import ganymedes01.etfuturum.client.model.SneakPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public class MixinModelBiped {

	@Unique
	private SneakPose etfuturum$sneakPose;

	@Inject(method = "setRotationAngles", at = @At("HEAD"))
	private void standUp(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (etfuturum$sneakPose != null) {
			etfuturum$sneakPose.reset();
		}
	}

	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void sneak(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayer) {
			if (etfuturum$sneakPose == null) {
				etfuturum$sneakPose = new SneakPose();
			}
			etfuturum$sneakPose.apply((ModelBiped) (Object) this);
		}
	}
}
