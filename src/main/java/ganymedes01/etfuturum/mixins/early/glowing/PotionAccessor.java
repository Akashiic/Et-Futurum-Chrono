package ganymedes01.etfuturum.mixins.early.glowing;

import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * There are only 32 potion IDs, and with the effects of this mod all of them are taken.
 */
@Mixin(Potion.class)
public interface PotionAccessor {

	@Mutable
	@Accessor("potionTypes")
	static void etfuturum$setPotionTypes(Potion[] types) {
		throw new AssertionError();
	}
}
