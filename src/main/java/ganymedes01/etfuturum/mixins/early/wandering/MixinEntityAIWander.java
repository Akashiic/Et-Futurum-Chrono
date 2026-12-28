package ganymedes01.etfuturum.mixins.early.wandering;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAIWander.class)
public class MixinEntityAIWander {

	@Unique
	private static final float etfuturum$SWIM_CHANCE = 0.001F;
	@Unique
	private static final int etfuturum$SEARCH_RANGE_IN_WATER = 15;
	@Unique
	private static final int etfuturum$TRIES = 5;

	@WrapOperation(method = "shouldExecute", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/RandomPositionGenerator;findRandomTarget(Lnet/minecraft/entity/EntityCreature;II)Lnet/minecraft/util/Vec3;"))
	private Vec3 stayOnLand(EntityCreature mob, int range, int height, Operation<Vec3> original) {
		if (!ModernMobs.isKnown(mob) || mob.canBreatheUnderwater() || !mob.isInWater() && mob.getRNG().nextFloat() < etfuturum$SWIM_CHANCE) {
			return original.call(mob, range, height);
		}
		boolean isInWater = mob.isInWater();
		for (int i = 0; i < etfuturum$TRIES; i++) {
			Vec3 target = original.call(mob, isInWater ? etfuturum$SEARCH_RANGE_IN_WATER : range, height);
			if (target != null && !etfuturum$leadsIntoWater(mob, target, height)) {
				return target;
			}
		}
		return isInWater ? original.call(mob, range, height) : null;
	}

	/**
	 * Places in the air are above the ones where they end up.
	 */
	@Unique
	private static boolean etfuturum$leadsIntoWater(EntityCreature mob, Vec3 target, int height) {
		int x = MathHelper.floor_double(target.xCoord);
		int y = MathHelper.floor_double(target.yCoord);
		int z = MathHelper.floor_double(target.zCoord);
		for (int i = 0; i <= height; i++) {
			Block block = mob.worldObj.getBlock(x, y - i, z);
			if (block.getMaterial() == Material.water) {
				return true;
			}
			if (block.getMaterial().blocksMovement()) {
				return false;
			}
		}
		return false;
	}
}
