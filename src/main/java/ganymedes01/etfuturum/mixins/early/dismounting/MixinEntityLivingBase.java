package ganymedes01.etfuturum.mixins.early.dismounting;

import ganymedes01.etfuturum.core.utils.DismountPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	@Inject(method = "dismountEntity", at = @At("HEAD"), cancellable = true)
	private void etfu$dismountLikeNewerVersions(Entity vehicle, CallbackInfo ci) {
		EntityLivingBase rider = (EntityLivingBase) (Object) this;
		Vec3 position = DismountPosition.find(rider, vehicle);
		if (position != null) {
			rider.setPositionAndUpdate(position.xCoord, position.yCoord, position.zCoord);
			ci.cancel();
		}
	}
}
