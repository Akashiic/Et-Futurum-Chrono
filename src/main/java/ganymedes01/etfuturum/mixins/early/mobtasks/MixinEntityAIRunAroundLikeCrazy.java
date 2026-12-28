package ganymedes01.etfuturum.mixins.early.mobtasks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.ai.EntityAIRunAroundLikeCrazy;
import net.minecraft.entity.passive.EntityHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAIRunAroundLikeCrazy.class)
public class MixinEntityAIRunAroundLikeCrazy {

	@Shadow
	private EntityHorse horseHost;

	/**
	 * Calms down at once when it is tamed.
	 */
	@ModifyReturnValue(method = "continueExecuting", at = @At("RETURN"))
	private boolean calmDown(boolean continues) {
		return continues && !(horseHost.isTame() && ModernMobs.isKnown(horseHost));
	}
}
