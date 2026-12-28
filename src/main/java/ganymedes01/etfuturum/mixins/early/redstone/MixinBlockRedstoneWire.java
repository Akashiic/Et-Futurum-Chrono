package ganymedes01.etfuturum.mixins.early.redstone;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.shapes.WireConnections;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockRedstoneWire.class)
public class MixinBlockRedstoneWire {

	/**
	 * If the wires give power, which they don't while a wire looks for the power around it
	 */
	@Shadow
	private boolean field_150181_a;

	@WrapOperation(method = {"func_150175_a", "onBlockAdded", "breakBlock"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z"))
	private boolean etfuturum$isConductor(Block block, Operation<Boolean> original) {
		return WireConnections.isConductor(block, original.call(block));
	}

	@Inject(method = "isProvidingWeakPower", at = @At("HEAD"), cancellable = true)
	private void etfuturum$powerConnectedSides(IBlockAccess world, int x, int y, int z, int side, CallbackInfoReturnable<Integer> cir) {
		if (field_150181_a && side >= 2 && side <= 5) {
			int power = world.getBlockMetadata(x, y, z);
			//The block that asks is on the other side
			int facing = side == 2 ? 2 : side == 3 ? 0 : side == 4 ? 1 : 3;
			cir.setReturnValue(power == 0 || (WireConnections.getPoweredSides(world, x, y, z) & 1 << facing) == 0 ? 0 : power);
		}
	}

	@ModifyReturnValue(method = "isPowerProviderOrWire", at = @At("RETURN"))
	private static boolean etfuturum$connectToJukebox(boolean original, IBlockAccess world, int x, int y, int z, int side) {
		return original || side != -1 && ConfigFunctions.enableModernJukebox && world.getBlock(x, y, z) == Blocks.jukebox;
	}
}
