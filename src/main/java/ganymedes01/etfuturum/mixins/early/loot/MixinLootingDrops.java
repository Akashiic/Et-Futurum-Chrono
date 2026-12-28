package ganymedes01.etfuturum.mixins.early.loot;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntitySkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

/**
 * Looting adds to the drops of skeletons and blazes instead of widening their range, so they drop nothing less often.
 */
@Mixin({EntityBlaze.class, EntitySkeleton.class})
public class MixinLootingDrops {

	@WrapOperation(method = "dropFewItems", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false))
	private int etfuturum$addLooting(Random random, int bound, Operation<Integer> original, boolean hitByPlayer, int looting) {
		if (looting <= 0 || bound <= looting || !ModernMobs.isKnown((EntityLivingBase) (Object) this)) {
			return original.call(random, bound);
		}
		return original.call(random, bound - looting) + Math.round(random.nextFloat() * looting);
	}
}
