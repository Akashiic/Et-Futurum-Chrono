package ganymedes01.etfuturum.mixins.early.redstone;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.shapes.WireConnections;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneComparator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockRedstoneComparator.class)
public class MixinBlockRedstoneComparator {

	@WrapOperation(method = "getInputStrength", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z"))
	private boolean etfuturum$isConductor(Block block, Operation<Boolean> original) {
		return WireConnections.isConductor(block, original.call(block));
	}
}
