package ganymedes01.etfuturum.mixins.early.plants;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * Only adds to the growth, so that other mods can still change it.
 */
@Mixin(BlockCactus.class)
public abstract class MixinBlockCactus extends Block {

	private static final int ETFUTURUM$AGE_FOR_FLOWER = 8;
	private static final int ETFUTURUM$MAX_AGE = 15;
	private static final int ETFUTURUM$MAX_HEIGHT = 3;

	private MixinBlockCactus() {
		super(null);
	}

	@Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
	private void growFlower(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		if (this != Blocks.cactus || !ModBlocks.CACTUS_FLOWER.isEnabled() || world.isRemote || !world.isAirBlock(x, y + 1, z)) {
			return;
		}
		int height = 1;
		while (height < ETFUTURUM$MAX_HEIGHT && world.getBlock(x, y - height, z) == this) {
			height++;
		}
		int age = world.getBlockMetadata(x, y, z);
		boolean isTall = height >= ETFUTURUM$MAX_HEIGHT;
		boolean flower = age == ETFUTURUM$AGE_FOR_FLOWER && canBlockStay(world, x, y + 1, z) && random.nextDouble() <= (isTall ? 0.25D : 0.1D);
		if (flower) {
			world.setBlock(x, y + 1, z, ModBlocks.CACTUS_FLOWER.get());
		}
		//The game only lets cactuses age that can still grow
		if ((flower || isTall) && age < ETFUTURUM$MAX_AGE) {
			world.setBlockMetadataWithNotify(x, y, z, age + 1, 4);
			ci.cancel();
		}
	}
}
