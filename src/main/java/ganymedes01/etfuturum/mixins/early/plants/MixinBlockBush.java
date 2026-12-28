package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBush.class)
public class MixinBlockBush {

	/**
	 * Plants that lost their support vanished without telling the blocks around them, which left carpets floating in the air.
	 * Neighbors that aren't loaded don't get loaded for it.
	 */
	@WrapOperation(method = "checkAndDropBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;II)Z"))
	private boolean etfuturum$notifyNeighbors(World world, int x, int y, int z, Block block, int meta, int flags, Operation<Boolean> original) {
		return original.call(world, x, y, z, block, meta, world.doChunksNearChunkExist(x, y, z, 1) ? flags | 1 : flags);
	}
}
