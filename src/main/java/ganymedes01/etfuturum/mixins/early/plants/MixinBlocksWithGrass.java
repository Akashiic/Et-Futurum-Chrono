package ganymedes01.etfuturum.mixins.early.plants;

import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockMycelium;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin({BlockGrass.class, BlockMycelium.class})
public class MixinBlocksWithGrass {

	@Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
	private void useModernRules(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		Block block = (Block) (Object) this;
		if (block == Blocks.grass || block == Blocks.mycelium) {
			if (!world.isRemote) {
				PlantRules.tickGrass(world, x, y, z, random, block);
			}
			ci.cancel();
		}
	}
}
