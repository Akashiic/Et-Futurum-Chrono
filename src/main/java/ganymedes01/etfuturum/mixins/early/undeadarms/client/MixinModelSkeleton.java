package ganymedes01.etfuturum.mixins.early.undeadarms.client;

import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelSkeleton.class)
public abstract class MixinModelSkeleton extends ModelZombie {

	@Inject(method = "setLivingAnimations", at = @At("TAIL"))
	private void etfuturum$aimOnlyAtTargets(EntityLivingBase skeleton, float limbSwing, float limbSwingAmount, float partialTicks, CallbackInfo ci) {
		aimedBow = skeleton.isEating() && skeleton.getHeldItem() != null && skeleton.getHeldItem().getItem() == Items.bow;
	}
}
