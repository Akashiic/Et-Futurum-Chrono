package ganymedes01.etfuturum.mixins.early.blockuse;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.BlockOre;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockOre.class)
public class MixinBlockOre {

	/**
	 * Lapis lazuli ore drops 4 to 9 instead of 4 to 8.
	 */
	@ModifyExpressionValue(method = "quantityDropped(Ljava/util/Random;)I", at = @At(value = "CONSTANT", args = "intValue=5"))
	private int etfuturum$dropMoreLapis(int range) {
		return range + 1;
	}
}
