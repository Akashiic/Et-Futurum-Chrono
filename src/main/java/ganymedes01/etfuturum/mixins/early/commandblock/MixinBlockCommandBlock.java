package ganymedes01.etfuturum.mixins.early.commandblock;

import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(BlockCommandBlock.class)
public class MixinBlockCommandBlock {

	/**
	 * Normal command blocks have no direction in this version, so they start the chains on all sides that point away from them.
	 */
	@Inject(method = "updateTick", at = @At("TAIL"))
	private void etfuturum$executeChains(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		if (!world.isRemote) {
			BlockDirectionalCommandBlock.executeChains(world, x, y, z);
		}
	}
}
