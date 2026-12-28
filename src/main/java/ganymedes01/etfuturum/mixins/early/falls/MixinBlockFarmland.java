package ganymedes01.etfuturum.mixins.early.falls;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.FallRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockFarmland.class, priority = 1100)
public class MixinBlockFarmland {

	@Inject(method = "onFallenUpon", at = @At("HEAD"), cancellable = true)
	private void etfuturum$ignoreSmallAnimals(World world, int x, int y, int z, Entity entity, float distance, CallbackInfo ci) {
		if (FallRules.isTooSmallToTrample(entity)) {
			ci.cancel();
		}
	}

	@WrapOperation(method = {"updateTick", "onFallenUpon", "onNeighborBlockChange"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"), require = 0)
	private boolean etfuturum$pushUp(World world, int x, int y, int z, Block block, Operation<Boolean> original) {
		boolean changed = original.call(world, x, y, z, block);
		FallRules.pushUp(world, x, y, z);
		return changed;
	}

	/** The search doesn't find who fell so fast that it still counts as being higher up. */
	@Inject(method = "onFallenUpon", at = @At("RETURN"))
	private void etfuturum$pushUpWhoFell(World world, int x, int y, int z, Entity entity, float distance, CallbackInfo ci) {
		if (world.getBlock(x, y, z) == Blocks.dirt) {
			FallRules.pushUp(entity, y);
		}
	}
}
