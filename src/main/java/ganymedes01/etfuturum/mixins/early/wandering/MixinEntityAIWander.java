package ganymedes01.etfuturum.mixins.early.wandering;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAIStroll;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAIWander.class)
public abstract class MixinEntityAIWander extends EntityAIBase {

	@Unique
	private static final float etfuturum$SWIM_CHANCE = 0.001F;
	@Unique
	private static final int etfuturum$SEARCH_RANGE_IN_WATER = 15;

	@Shadow
	private EntityCreature entity;
	@Unique
	private PathEntity etfuturum$path;

	@WrapOperation(method = "shouldExecute", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/RandomPositionGenerator;findRandomTarget(Lnet/minecraft/entity/EntityCreature;II)Lnet/minecraft/util/Vec3;"))
	private Vec3 stayOnLand(EntityCreature mob, int range, int height, Operation<Vec3> original) {
		Object self = this;
		if (!RandomPlaces.isUsedBy(mob) || self instanceof EntityAIStroll && !((EntityAIStroll) self).isOnLand()) {
			return original.call(mob, range, height);
		} else if (mob.isInWater()) {
			Vec3 target = RandomPlaces.onLand(mob, etfuturum$SEARCH_RANGE_IN_WATER, height);
			return target == null ? original.call(mob, range, height) : target;
		}
		return mob.getRNG().nextFloat() < etfuturum$SWIM_CHANCE ? original.call(mob, range, height) : RandomPlaces.onLand(mob, range, height);
	}

	/**
	 * Forgets the path when something else interrupts the walk, but not one that the other task already found.
	 */
	@Inject(method = "startExecuting", at = @At("TAIL"))
	private void rememberPath(CallbackInfo ci) {
		etfuturum$path = entity.getNavigator().getPath();
	}

	@Override
	public void resetTask() {
		if (etfuturum$path != null && ModernMobs.isKnown(entity) && entity.getNavigator().getPath() == etfuturum$path) {
			entity.getNavigator().clearPathEntity();
		}
		etfuturum$path = null;
	}
}
