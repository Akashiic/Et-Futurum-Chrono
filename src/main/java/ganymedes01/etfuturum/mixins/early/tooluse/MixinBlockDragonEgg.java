package ganymedes01.etfuturum.mixins.early.tooluse;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDragonEgg;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockDragonEgg.class)
public class MixinBlockDragonEgg {

	/**
	 * The second one is the block at the place where the egg would go to.
	 */
	@WrapOperation(method = "func_150019_m", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", ordinal = 1))
	private Block onlyAboveBlock(World world, int x, int y, int z, Operation<Block> original) {
		Block block = original.call(world, x, y, z);
		if (block.getMaterial() != Material.air) {
			return block;
		}
		Block below = original.call(world, x, y - 1, z);
		return below.getMaterial() == Material.air ? (Block) (Object) this : block;
	}
}
