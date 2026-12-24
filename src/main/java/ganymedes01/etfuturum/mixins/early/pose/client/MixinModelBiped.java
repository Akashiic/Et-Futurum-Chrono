package ganymedes01.etfuturum.mixins.early.pose.client;

import ganymedes01.etfuturum.client.model.SwimPose;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public class MixinModelBiped {

	@Inject(method = "setRotationAngles", at = @At("TAIL"))
	private void swim(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
		if (entity instanceof EntityPlayer player) {
			SwimPose.poseLimbs((ModelBiped) (Object) this, player, limbSwing);
		}
	}
}
