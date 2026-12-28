package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * After BugTorch, which replaces this method with one that doesn't look at the ground either, so there is nothing to change then.
 */
@Mixin(value = BlockPumpkin.class, priority = 1100)
public class MixinBlockPumpkin {

	@WrapOperation(method = {"canPlaceBlockAt"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"), require = 0)
	private boolean etfuturum$canHold(IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		return true;
	}
}
