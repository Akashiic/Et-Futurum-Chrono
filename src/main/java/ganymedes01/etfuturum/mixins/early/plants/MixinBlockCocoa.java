package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BlockCocoa.class, priority = 1100) //After AppleCore, which replaces updateTick
public class MixinBlockCocoa {

	/**
	 * Same as in {@link MixinBlockBush}.
	 */
	@WrapOperation(method = {"updateTick", "onNeighborBlockChange"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;II)Z"))
	private boolean etfuturum$notifyNeighbors(World world, int x, int y, int z, Block block, int meta, int flags, Operation<Boolean> original) {
		return original.call(world, x, y, z, block, meta, world.doChunksNearChunkExist(x, y, z, 1) ? flags | 1 : flags);
	}
}
