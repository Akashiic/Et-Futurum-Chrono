package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.shapes.BlockConnections;
import net.minecraft.block.BlockWall;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockWall.class)
public class MixinBlockWall {

	@WrapOperation(method = "setBlockBoundsBasedOnState", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockWall;canConnectWallTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$connect(BlockWall wall, IBlockAccess world, int neighborX, int neighborY, int neighborZ, Operation<Boolean> original,
									  @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 2) int z) {
		return BlockConnections.canConnect(wall, world, neighborX, neighborY, neighborZ, BlockConnections.getDirection(neighborX - x, neighborZ - z), original.call(wall, world, neighborX, neighborY, neighborZ));
	}
}
