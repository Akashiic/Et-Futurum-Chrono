package ganymedes01.etfuturum.mixins.early.placement.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockTripWire;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockTripWire.class)
public class MixinBlockTripWire {

	/**
	 * Whether it is drawn with a line to the wire beside it. The second one is that wire, without the bit for no block below.
	 */
	@WrapOperation(method = "func_150139_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/IBlockAccess;getBlockMetadata(III)I", ordinal = 1))
	private static int etfuturum$connectAll(IBlockAccess world, int x, int y, int z, Operation<Integer> original) {
		return original.call(world, x, y, z) & ~2;
	}
}
