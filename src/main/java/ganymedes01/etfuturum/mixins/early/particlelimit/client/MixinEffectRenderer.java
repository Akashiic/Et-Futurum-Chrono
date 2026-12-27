package ganymedes01.etfuturum.mixins.early.particlelimit.client;

import net.minecraft.client.particle.EffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Has a low priority because only one mixin can change a constant, and the game doesn't start if the one of Hodgepodge doesn't get it.
 */
@Mixin(value = EffectRenderer.class, priority = 900)
public class MixinEffectRenderer {

	private static final int VANILLA_LIMIT = 4000;
	private static final int MODERN_LIMIT = 16384;

	/**
	 * There can be more than 4000 flakes of ash around the player in basalt deltas, which would make all other particles disappear.
	 * Other mods can change the limit too, then theirs is used.
	 */
	@ModifyConstant(method = "addEffect", constant = @Constant(intValue = VANILLA_LIMIT), require = 0)
	private int raiseParticleLimit(int limit) {
		return limit == VANILLA_LIMIT ? MODERN_LIMIT : limit;
	}
}
