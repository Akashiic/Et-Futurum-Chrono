package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.BlockSapling;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

@Mixin(BlockSapling.class)
public class MixinBlockSapling {

	/**
	 * Giant spruces make podzol around them when they grow from saplings too, not only in new chunks, and giant jungle trees have vines on their leaves.
	 */
	@WrapOperation(method = "func_149878_d", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/gen/feature/WorldGenerator;generate(Lnet/minecraft/world/World;Ljava/util/Random;III)Z"))
	private boolean decorateGiantTree(WorldGenerator tree, World world, Random random, int x, int y, int z, Operation<Boolean> original) {
		boolean grown = original.call(tree, world, random, x, y, z);
		if (grown && tree instanceof WorldGenMegaPineTree spruce) {
			spruce.func_150524_b(world, random, x, y, z);
		} else if (grown && tree instanceof WorldGenMegaJungle) {
			PlantRules.addVinesToLeaves(world, random, x, y, z);
		}
		return grown;
	}
}
