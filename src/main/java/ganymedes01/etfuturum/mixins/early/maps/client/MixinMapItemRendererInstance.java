package ganymedes01.etfuturum.mixins.early.maps.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * What a map doesn't show yet is the paper itself, without the gray pattern of 1.7.10.
 */
@Mixin(targets = "net.minecraft.client.gui.MapItemRenderer$Instance")
public class MixinMapItemRendererInstance {

	@ModifyConstant(method = "func_148236_a", constant = {@Constant(intValue = 8), @Constant(intValue = 16)})
	private int removePattern(int alpha) {
		return 0;
	}
}
