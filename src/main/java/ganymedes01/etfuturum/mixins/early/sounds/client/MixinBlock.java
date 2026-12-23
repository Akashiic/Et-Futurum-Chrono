package ganymedes01.etfuturum.mixins.early.sounds.client;

import ganymedes01.etfuturum.client.sound.AmbientBlockSounds;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(Block.class)
public class MixinBlock {

	/**
	 * None of the vanilla blocks that get a sound here override this.
	 */
	@Inject(method = "randomDisplayTick", at = @At("HEAD"))
	private void playAmbientSound(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		AmbientBlockSounds.randomDisplayTick((Block) (Object) this, world, x, y, z, random);
	}
}
