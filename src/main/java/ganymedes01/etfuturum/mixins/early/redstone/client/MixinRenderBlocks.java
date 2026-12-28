package ganymedes01.etfuturum.mixins.early.redstone.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.shapes.WireConnections;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(RenderBlocks.class)
public class MixinRenderBlocks {

	@Shadow
	public IBlockAccess blockAccess;

	/**
	 * The method asks for the blocks beside the wire first, which already gives all connections, and then for the ones above and below
	 */
	@WrapOperation(method = "renderBlockRedstoneWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockRedstoneWire;isPowerProviderOrWire(Lnet/minecraft/world/IBlockAccess;IIII)Z"))
	private boolean etfuturum$isConnected(IBlockAccess world, int sideX, int sideY, int sideZ, int side, Operation<Boolean> original, Block block, int x, int y, int z) {
		return side == -1 ? original.call(world, sideX, sideY, sideZ, side) : (WireConnections.get(world, x, y, z) & 1 << (side + 2 & 3)) != 0;
	}

	/**
	 * The last four calls are not for the connections but for the wire that climbs up at the sides
	 */
	@WrapOperation(method = "renderBlockRedstoneWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isBlockNormalCube()Z"),
			slice = @Slice(to = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isBlockNormalCube()Z", ordinal = 9)))
	private boolean etfuturum$isConductor(Block neighbor, Operation<Boolean> original) {
		return WireConnections.isConductor(neighbor, original.call(neighbor));
	}

	@WrapOperation(method = "renderBlockRedstoneWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isBlockNormalCube()Z", ordinal = 10))
	private boolean etfuturum$climbsWest(Block neighbor, Operation<Boolean> original, Block block, int x, int y, int z) {
		return etfuturum$climbs(x, y, z, 3);
	}

	@WrapOperation(method = "renderBlockRedstoneWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isBlockNormalCube()Z", ordinal = 11))
	private boolean etfuturum$climbsEast(Block neighbor, Operation<Boolean> original, Block block, int x, int y, int z) {
		return etfuturum$climbs(x, y, z, 1);
	}

	@WrapOperation(method = "renderBlockRedstoneWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isBlockNormalCube()Z", ordinal = 12))
	private boolean etfuturum$climbsNorth(Block neighbor, Operation<Boolean> original, Block block, int x, int y, int z) {
		return etfuturum$climbs(x, y, z, 0);
	}

	@WrapOperation(method = "renderBlockRedstoneWire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isBlockNormalCube()Z", ordinal = 13))
	private boolean etfuturum$climbsSouth(Block neighbor, Operation<Boolean> original, Block block, int x, int y, int z) {
		return etfuturum$climbs(x, y, z, 2);
	}

	private boolean etfuturum$climbs(int x, int y, int z, int side) {
		return (WireConnections.get(blockAccess, x, y, z) & 1 << side + 4) != 0;
	}
}
