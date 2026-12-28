package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Hooks connect to every wire between them, no matter what is below the wires.
 */
@Mixin(BlockTripWireHook.class)
public class MixinBlockTripWireHook {

	@Unique
	private static final int etfuturum$SUSPENDED = 2;

	@WrapOperation(method = "func_150136_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isSideSolid(IIILnet/minecraftforge/common/util/ForgeDirection;)Z", remap = false))
	private boolean etfuturum$ignoreBlockBelow(World world, int x, int y, int z, ForgeDirection side, Operation<Boolean> original) {
		return true;
	}

	/**
	 * The second one is the one of the wire.
	 */
	@WrapOperation(method = "func_150136_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockMetadata(III)I", ordinal = 1))
	private int etfuturum$getWire(World world, int x, int y, int z, Operation<Integer> original) {
		return original.call(world, x, y, z) & ~etfuturum$SUSPENDED;
	}

	@ModifyVariable(method = "func_150136_a", at = @At("HEAD"), argsOnly = true, ordinal = 5)
	private int etfuturum$getChangedWire(int meta) {
		return meta & ~etfuturum$SUSPENDED;
	}
}
