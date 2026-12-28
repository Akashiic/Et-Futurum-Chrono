package ganymedes01.etfuturum.mixins.early.dismounting;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.DismountPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity {

	@Shadow
	public Entity ridingEntity;

	/**
	 * Mobs, because players have their own method for this.
	 */
	@WrapOperation(method = "mountEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setLocationAndAngles(DDDFF)V"), require = 0)
	private void etfu$dismountLikeNewerVersions(Entity rider, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
		etfu$dismount(rider, x, y, z, yaw, pitch, original);
	}

	/**
	 * Servers with Bukkit moved it here.
	 */
	@Dynamic
	@WrapOperation(method = "setPassengerOf(Lnet/minecraft/entity/Entity;)V", remap = false, at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setLocationAndAngles(DDDFF)V", remap = true), require = 0)
	private void etfu$dismountLikeNewerVersionsWithBukkit(Entity rider, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
		etfu$dismount(rider, x, y, z, yaw, pitch, original);
	}

	@Unique
	private void etfu$dismount(Entity rider, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
		Vec3 position = rider instanceof EntityLivingBase && !rider.worldObj.isRemote ? DismountPosition.find((EntityLivingBase) rider, ridingEntity) : null;
		if (position == null) {
			original.call(rider, x, y, z, yaw, pitch);
		} else {
			original.call(rider, position.xCoord, position.yCoord, position.zCoord, yaw, pitch);
		}
	}
}
