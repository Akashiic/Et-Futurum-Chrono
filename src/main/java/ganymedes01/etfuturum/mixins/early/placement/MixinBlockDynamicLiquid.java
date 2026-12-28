package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockCandle;
import ganymedes01.etfuturum.blocks.BlockDecoratedPot;
import ganymedes01.etfuturum.blocks.BlockMultiface;
import ganymedes01.etfuturum.blocks.BlockScaffolding;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.BlockRailBase;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockDynamicLiquid.class)
public class MixinBlockDynamicLiquid {

	/**
	 * Liquids don't flow into the blocks that can hold water in the newest version, and don't wash them away.
	 */
	@ModifyReturnValue(method = "func_149807_p", at = @At("RETURN"))
	private boolean etfuturum$isBlocked(boolean blocked, World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == ModBlocks.STRAW_BED.get()) {
			return false;
		}
		return blocked || block instanceof BlockRailBase || block instanceof BlockCandle || block instanceof BlockDecoratedPot
				|| block instanceof BlockMultiface || block instanceof BlockScaffolding || block == ModBlocks.STRUCTURE_VOID.get();
	}

	/**
	 * Layers of snow only drop snowballs for shovels.
	 */
	@WrapOperation(method = "func_149813_h", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;dropBlockAsItem(Lnet/minecraft/world/World;IIIII)V"))
	private void etfuturum$dropNoSnow(Block block, World world, int x, int y, int z, int meta, int fortune, Operation<Void> original) {
		if (block != Blocks.snow_layer) {
			original.call(block, world, x, y, z, meta, fortune);
		}
	}
}
