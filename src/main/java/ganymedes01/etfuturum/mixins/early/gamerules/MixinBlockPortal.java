package ganymedes01.etfuturum.mixins.early.gamerules;

import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockPortal.class)
public class MixinBlockPortal {

	@Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
	private void closeWayToNether(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
		if (!world.isRemote && world.provider.dimensionId == 0 && !ModernGameRule.NETHER_PORTALS.isEnabled(world)) {
			ci.cancel();
		}
	}
}
