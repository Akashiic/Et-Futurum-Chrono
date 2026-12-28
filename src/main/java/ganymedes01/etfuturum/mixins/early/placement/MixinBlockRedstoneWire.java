package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockRedstoneWire.class)
public class MixinBlockRedstoneWire {

	@WrapOperation(method = {"canPlaceBlockAt"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$canHold(IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		return original.call(world, x, y, z) || world.getBlock(x, y, z) == Blocks.hopper;
	}
}
