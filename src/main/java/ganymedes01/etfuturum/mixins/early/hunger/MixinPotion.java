package ganymedes01.etfuturum.mixins.early.hunger;

import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Potion.class)
public class MixinPotion {

	@ModifyConstant(method = "performEffect", constant = @Constant(floatValue = 0.025F))
	private float etfuturum$changeHunger(float amount) {
		return 0.005F;
	}
}
