package ganymedes01.etfuturum.mixins.early.dismounting;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.DismountPosition;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity_CraftBukkit {

	@Shadow
	public Entity ridingEntity;

	@Dynamic("Added by CraftBukkit, with the code of mountEntity")
	@WrapOperation(method = "setPassengerOf(Lnet/minecraft/entity/Entity;)V", remap = false, at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setLocationAndAngles(DDDFF)V", remap = true))
	private void etfu$dismountLikeNewerVersions(Entity rider, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
		Vec3 position = DismountPosition.findForMob(rider, ridingEntity, x, y, z);
		original.call(rider, position.xCoord, position.yCoord, position.zCoord, yaw, pitch);
	}
}
