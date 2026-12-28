package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.blocks.BlockBeetroot;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.Random;

@Mixin(BlockCrops.class)
public abstract class MixinBlockCrops_Drops extends BlockBush {

	@Unique
	private static final float etfuturum$SEED_CHANCE = 0.5714286F;
	@Unique
	private static final int etfuturum$RIPE = 7;

	@Shadow
	protected abstract Item func_149866_i/*getSeed*/();

	@ModifyArg(method = "dropBlockAsItemWithChance", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockBush;dropBlockAsItemWithChance(Lnet/minecraft/world/World;IIIIFI)V"), index = 6)
	private int useFortune(int none, @Local(argsOnly = true, ordinal = 4) int fortune) {
		return etfuturum$hasModernDrops() ? fortune : none;
	}

	@WrapOperation(method = "getDrops", remap = false, at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I"))
	private int growMoreSeeds(Random rand, int bound, Operation<Integer> original) {
		return etfuturum$hasModernDrops() ? rand.nextFloat() < etfuturum$SEED_CHANCE ? 0 : bound : original.call(rand, bound);
	}

	/**
	 * Ripe crops always give one seed, too.
	 */
	@ModifyReturnValue(method = "getDrops", remap = false, at = @At("RETURN"))
	private ArrayList<ItemStack> alwaysDropSeed(ArrayList<ItemStack> drops, World world, int x, int y, int z, int meta, int fortune) {
		if (meta >= etfuturum$RIPE && etfuturum$hasModernDrops()) {
			drops.add(new ItemStack(func_149866_i/*getSeed*/()));
		}
		return drops;
	}

	@Unique
	private boolean etfuturum$hasModernDrops() {
		Block crop = this;
		return crop == Blocks.wheat || crop == Blocks.carrots || crop == Blocks.potatoes || crop instanceof BlockBeetroot;
	}
}
