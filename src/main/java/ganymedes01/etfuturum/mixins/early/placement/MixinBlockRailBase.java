package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.BlockRailBase;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockRailBase.class)
public class MixinBlockRailBase {

	@WrapOperation(method = {"canPlaceBlockAt", "onNeighborBlockChange"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$canHold(IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		return BlockSupport.hasRigidTop(world, x, y, z);
	}
}
