package ganymedes01.etfuturum.mixins.early.redstone;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.shapes.WireConnections;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Block.class)
public class MixinBlock {

	@ModifyReturnValue(method = "shouldCheckWeakPower", at = @At("RETURN"), remap = false)
	private boolean etfuturum$isConductor(boolean original) {
		return WireConnections.isConductor((Block) (Object) this, original);
	}
}
