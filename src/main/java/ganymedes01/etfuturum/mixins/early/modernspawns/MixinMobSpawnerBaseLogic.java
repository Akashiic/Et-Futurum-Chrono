package ganymedes01.etfuturum.mixins.early.modernspawns;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MobSpawnerBaseLogic.class)
public class MixinMobSpawnerBaseLogic {

	@Shadow
	private int spawnRange;

	/**
	 * Only those in the area where new ones appear count, instead of twice as far away.
	 */
	@WrapOperation(method = "updateSpawner", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/AxisAlignedBB;expand(DDD)Lnet/minecraft/util/AxisAlignedBB;"))
	private AxisAlignedBB countNearby(AxisAlignedBB box, double x, double y, double z, Operation<AxisAlignedBB> original, @Local Entity mob) {
		return ModernMobs.isKnown(mob) ? original.call(box, (double) spawnRange, (double) spawnRange, (double) spawnRange) : original.call(box, x, y, z);
	}

	/**
	 * The area is around the middle of the spawner, instead of its corner.
	 */
	@WrapOperation(method = "updateSpawner", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setLocationAndAngles(DDDFF)V"))
	private void spawnAroundMiddle(Entity mob, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
		double offset = ModernMobs.isKnown(mob) ? 0.5D : 0;
		original.call(mob, x + offset, y, z + offset, yaw, pitch);
	}
}
