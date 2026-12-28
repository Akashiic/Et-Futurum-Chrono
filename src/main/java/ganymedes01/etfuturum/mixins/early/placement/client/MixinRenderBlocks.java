package ganymedes01.etfuturum.mixins.early.placement.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.shapes.BlockConnections;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderBlocks.class, priority = 1100) // After Angelica, which replaces the drawing of fences
public class MixinRenderBlocks {

	@WrapOperation(method = "renderBlockFence", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$connectFence(BlockFence fence, IBlockAccess world, int neighborX, int neighborY, int neighborZ, Operation<Boolean> original,
										   @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 2) int z) {
		return BlockConnections.canConnect(fence, world, neighborX, neighborY, neighborZ, BlockConnections.getDirection(neighborX - x, neighborZ - z), original.call(fence, world, neighborX, neighborY, neighborZ));
	}

	@WrapOperation(method = "renderBlockWall", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockWall;canConnectWallTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$connectWall(BlockWall wall, IBlockAccess world, int neighborX, int neighborY, int neighborZ, Operation<Boolean> original,
										  @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 2) int z) {
		return BlockConnections.canConnect(wall, world, neighborX, neighborY, neighborZ, BlockConnections.getDirection(neighborX - x, neighborZ - z), original.call(wall, world, neighborX, neighborY, neighborZ));
	}

	/**
	 * Tripwires always have the same height.
	 */
	@WrapOperation(method = "renderBlockTripWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/IBlockAccess;getBlockMetadata(III)I"))
	private int etfuturum$lowerWire(IBlockAccess world, int x, int y, int z, Operation<Integer> original) {
		return original.call(world, x, y, z) & ~2;
	}

	@WrapOperation(method = "renderBlockTripWireSource", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$lowerHook(IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		return true;
	}
}
