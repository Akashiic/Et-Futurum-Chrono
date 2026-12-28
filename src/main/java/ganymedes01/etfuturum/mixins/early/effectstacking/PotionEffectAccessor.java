package ganymedes01.etfuturum.mixins.early.effectstacking;

import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PotionEffect.class)
public interface PotionEffectAccessor {

	@Accessor("duration")
	void etfuturum$setDuration(int duration);
}
