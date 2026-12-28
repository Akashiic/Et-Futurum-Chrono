package ganymedes01.etfuturum.mixins.early.chests;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.core.utils.ChestRules;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEnderChest.class)
public class MixinBlockEnderChest {

	@ModifyExpressionValue(method = "onBlockActivated", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z"))
	private boolean isBelowFullBlock(boolean original, World world, int x, int y, int z) {
		return ChestRules.isBlockedByBlock(world, x, y, z);
	}
}
