package ganymedes01.etfuturum.ducks;

import net.minecraft.potion.PotionEffect;

/**
 * An effect that knows the weaker one that comes back after it.
 */
public interface ILayeredEffect {

	PotionEffect etfuturum$getHidden();

	void etfuturum$setHidden(PotionEffect effect);
}
