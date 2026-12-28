package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemReed;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemReed.class)
public class MixinItemReed {

	@Shadow
	private Block field_150935_a;

	/**
	 * Vines are the block that the game knows it can replace. The items that place other blocks also do that with water, ferns and the like.
	 */
	@ModifyExpressionValue(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", ordinal = 0))
	private Block etfuturum$replaceClicked(Block clicked, @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 0) int x,
										   @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return clicked != Blocks.snow_layer && clicked != field_150935_a && clicked.isReplaceable(world, x, y, z) ? Blocks.vine : clicked;
	}
}
