package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Bone meal only works on grass with nothing on it, and sometimes makes the short grass around it tall.
 */
@Mixin(BlockGrass.class)
public class MixinBlockGrass {

	private static final int ETFUTURUM$SHORT_GRASS = 1;
	private static final int ETFUTURUM$TALL_GRASS = 2;

	@Inject(method = "func_149851_a", at = @At("RETURN"), cancellable = true)
	private void needAirAbove(World world, int x, int y, int z, boolean isClient, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(cir.getReturnValueZ() && world.getBlock(x, y + 1, z).getMaterial() == Material.air);
	}

	/**
	 * The third block that is looked at is the one where something can grow.
	 */
	@WrapOperation(method = "func_149853_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", ordinal = 2))
	private Block growTallGrass(World world, int x, int y, int z, Operation<Block> original, @Local(argsOnly = true) Random random) {
		Block block = original.call(world, x, y, z);
		if (block == Blocks.tallgrass && world.getBlockMetadata(x, y, z) == ETFUTURUM$SHORT_GRASS && random.nextFloat() < 0.1F && world.isAirBlock(x, y + 1, z)) {
			Blocks.double_plant.func_149889_c(world, x, y, z, ETFUTURUM$TALL_GRASS, 2);
		}
		return block;
	}
}
