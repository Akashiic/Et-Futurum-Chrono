package ganymedes01.etfuturum.mixins.early.redstone;

import net.minecraft.block.BlockRedstoneTorch;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * A redstone torch that burned out stays off for a while and then lights up again on its own.
 */
@Mixin(BlockRedstoneTorch.class)
public class MixinBlockRedstoneTorch {

	@Unique
	private static final int etfuturum$BURNED_OUT_TICKS = 160;

	@Inject(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"))
	private void lightUpLater(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		// Until then, changes next to the torch don't do anything, because the same block can't be scheduled twice
		world.scheduleBlockUpdate(x, y, z, Blocks.unlit_redstone_torch, etfuturum$BURNED_OUT_TICKS);
	}
}
