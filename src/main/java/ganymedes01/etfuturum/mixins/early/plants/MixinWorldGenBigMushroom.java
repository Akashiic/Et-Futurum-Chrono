package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldGenBigMushroom.class)
public class MixinWorldGenBigMushroom {

	/**
	 * The second block that is looked at is the ground.
	 */
	@WrapOperation(method = "generate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", ordinal = 1))
	private Block growOnNewGround(World world, int x, int y, int z, Operation<Block> original) {
		Block ground = original.call(world, x, y, z);
		return PlantRules.canGrowHugeMushroom(ground) ? Blocks.dirt : ground;
	}
}
