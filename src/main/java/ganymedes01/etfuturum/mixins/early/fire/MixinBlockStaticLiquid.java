package ganymedes01.etfuturum.mixins.early.fire;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Which plants lava sets on fire doesn't follow from their material.
 */
@Mixin(BlockStaticLiquid.class)
public class MixinBlockStaticLiquid {

	@ModifyReturnValue(method = "isFlammable", at = @At("RETURN"))
	private boolean etfuturum$modernFlammables(boolean flammable, World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (flammable) {
			return block != ModBlocks.AZALEA.get() && block != ModBlocks.CAVE_VINE.get() && block != ModBlocks.CAVE_VINE_PLANT.get()
					&& block != ModBlocks.CREAKING_HEART.get() && block != ModBlocks.LEAF_LITTER.get() && block != ModBlocks.MOSS_CARPET.get();
		}
		return block == Blocks.double_plant || block == ModBlocks.CACTUS_FLOWER.get() || block == ModBlocks.FIREFLY_BUSH.get()
				|| block == ModBlocks.PALE_HANGING_MOSS.get() || block == ModBlocks.PALE_MOSS_BLOCK.get() || block == ModBlocks.PITCHER_PLANT.get();
	}
}
