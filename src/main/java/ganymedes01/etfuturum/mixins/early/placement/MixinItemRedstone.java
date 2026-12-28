package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemRedstone;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRedstone.class)
public class MixinItemRedstone {

	/**
	 * Snow layers are the only block that the game knows it can replace.
	 */
	@ModifyExpressionValue(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", ordinal = 0))
	private Block etfuturum$replaceClicked(Block clicked, @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 0) int x,
										   @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return clicked.isReplaceable(world, x, y, z) ? Blocks.snow_layer : clicked;
	}

	@ModifyExpressionValue(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isAirBlock(III)Z"))
	private boolean etfuturum$replaceNextTo(boolean air, @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 0) int x,
											@Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return air || world.getBlock(x, y, z).isReplaceable(world, x, y, z);
	}
}
