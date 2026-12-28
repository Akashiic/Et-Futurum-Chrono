package ganymedes01.etfuturum.mixins.early.maps.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = "net.minecraft.client.gui.MapItemRenderer$Instance")
public class MixinMapItemRendererInstance {

	/** What a map doesn't show yet is the paper itself, without the gray pattern of 1.7.10 */
	@ModifyConstant(method = "func_148236_a", constant = {@Constant(intValue = 8), @Constant(intValue = 16)})
	private int removePattern(int alpha) {
		return 0;
	}

	/** Each mark is on top of the ones before it. In 1.7.10 it is below them, and after the third one below the map. */
	@ModifyConstant(method = "func_148237_a", constant = @Constant(floatValue = 0.001F))
	private float raiseMarks(float distance) {
		return -distance;
	}
}
