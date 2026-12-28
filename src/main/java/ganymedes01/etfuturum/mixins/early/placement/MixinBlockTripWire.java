package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tripwires don't care about the block below them. In 1.7.10 they remember if there is one, and break when that changes.
 */
@Mixin(BlockTripWire.class)
public class MixinBlockTripWire extends Block {

	@Unique
	private static final int etfuturum$SUSPENDED = 2;
	@Unique
	private static final int etfuturum$ATTACHED = 4;

	protected MixinBlockTripWire(Material material) {
		super(material);
	}

	@Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
	private void etfuturum$stay(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
		int meta = world.getBlockMetadata(x, y, z);
		if ((meta & etfuturum$SUSPENDED) != 0) {
			world.setBlockMetadataWithNotify(x, y, z, meta & ~etfuturum$SUSPENDED, 2);
		}
		ci.cancel();
	}

	@WrapOperation(method = "onBlockAdded", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean etfuturum$neverSuspended(IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		return true;
	}

	@Inject(method = "setBlockBoundsBasedOnState", at = @At("TAIL"))
	private void etfuturum$setBounds(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
		if ((world.getBlockMetadata(x, y, z) & etfuturum$ATTACHED) == 0) {
			setBlockBounds(0, 0, 0, 1, 0.5F, 1);
		} else {
			setBlockBounds(0, 0.0625F, 0, 1, 0.15625F, 1);
		}
	}

	@Inject(method = "func_150140_e", at = @At("HEAD"))
	private void etfuturum$useBounds(World world, int x, int y, int z, CallbackInfo ci) {
		setBlockBoundsBasedOnState(world, x, y, z);
	}
}
