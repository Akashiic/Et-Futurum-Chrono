package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.shapes.BlockSupport;
import ganymedes01.etfuturum.shapes.IBlockSupport;
import ganymedes01.etfuturum.shapes.ISupportingBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class MixinBlock implements ISupportingBlock {

	@Unique
	private IBlockSupport etfuturum$support;

	@Override
	public IBlockSupport etfuturum$getSupport() {
		return etfuturum$support;
	}

	@Override
	public void etfuturum$setSupport(IBlockSupport support) {
		etfuturum$support = support;
	}

	@Inject(method = "isSideSolid", at = @At("HEAD"), cancellable = true, remap = false)
	private void etfuturum$isSideFull(IBlockAccess world, int x, int y, int z, ForgeDirection side, CallbackInfoReturnable<Boolean> cir) {
		int flags = etfuturum$getFlags(world, x, y, z);
		if (flags != BlockSupport.UNKNOWN) {
			cir.setReturnValue(BlockSupport.isFull(flags, side));
		}
	}

	@Inject(method = "canPlaceTorchOnTop", at = @At("HEAD"), cancellable = true, remap = false)
	private void etfuturum$hasCenterOnTop(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		int flags = etfuturum$getFlags(world, x, y, z);
		if (flags != BlockSupport.UNKNOWN) {
			cir.setReturnValue(BlockSupport.hasCenterOnTop(flags));
		}
	}

	@Inject(method = "canCreatureSpawn", at = @At("HEAD"), cancellable = true, remap = false)
	private void etfuturum$canSpawnOn(EnumCreatureType type, IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		int flags = etfuturum$getFlags(world, x, y, z);
		if (flags != BlockSupport.UNKNOWN) {
			cir.setReturnValue(BlockSupport.canSpawnOn(flags));
		}
	}

	@ModifyReturnValue(method = "canSustainPlant", at = @At("RETURN"), remap = false)
	private boolean etfuturum$growOnMycelium(boolean original, IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plant) {
		return original || (Object) this == Blocks.mycelium && plant.getPlantType(world, x, y + 1, z) == EnumPlantType.Plains;
	}

	@Unique
	private int etfuturum$getFlags(IBlockAccess world, int x, int y, int z) {
		return etfuturum$support == null ? BlockSupport.UNKNOWN : etfuturum$support.get(world, x, y, z);
	}
}
