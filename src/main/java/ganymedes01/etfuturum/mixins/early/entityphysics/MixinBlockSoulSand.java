package ganymedes01.etfuturum.mixins.early.entityphysics;

import net.minecraft.block.BlockSoulSand;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockSoulSand.class)
public class MixinBlockSoulSand {

	/** {@link ganymedes01.etfuturum.entities.SlowBlocks} does it. */
	@Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
	private void etfuturum$slowDownOnlyOnce(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
		ci.cancel();
	}
}
