package ganymedes01.etfuturum.mixins.early.wandering;

import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * It also chose places in the air and in water, so that mobs left on their own swam around instead of waiting.
 */
@Mixin(RandomPositionGenerator.class)
public class MixinRandomPositionGenerator {

	@Inject(method = "findRandomTargetBlock", at = @At("HEAD"), cancellable = true)
	private static void findPlaceToStand(EntityCreature mob, int range, int height, Vec3 direction, CallbackInfoReturnable<Vec3> cir) {
		if (RandomPlaces.isUsedBy(mob)) {
			Vec3 place = direction == null ? RandomPlaces.anywhere(mob, range, height) : RandomPlaces.inDirection(mob, range, height, direction.xCoord, direction.zCoord, Math.PI / 2);
			if (place != null) {
				//The corner of the block like the original, because PathEntity.isDestinationSame rounds towards zero
				place.xCoord = Math.floor(place.xCoord);
				place.zCoord = Math.floor(place.zCoord);
			}
			cir.setReturnValue(place);
		}
	}
}
