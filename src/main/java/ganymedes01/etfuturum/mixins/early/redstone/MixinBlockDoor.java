package ganymedes01.etfuturum.mixins.early.redstone;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.BlockDoor;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Neighbours are told which block was there before. Servers with Bukkit only looked at the power if that one gave some, so a placed block of redstone opened no door. */
@Mixin(BlockDoor.class)
public class MixinBlockDoor {

	@ModifyExpressionValue(method = "onNeighborBlockChange", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;canProvidePower()Z"))
	private boolean etfuturum$noticePower(boolean original, @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return original || world.isBlockIndirectlyGettingPowered(x, y, z) || world.isBlockIndirectlyGettingPowered(x, y + 1, z);
	}
}
