package ganymedes01.etfuturum.mixins.early.coppergolems;

import ganymedes01.etfuturum.entities.EntityCopperGolem;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockPumpkin.class)
public class MixinBlockPumpkin {

	@Inject(method = "onBlockAdded", at = @At("TAIL"))
	private void buildCopperGolem(World world, int x, int y, int z, CallbackInfo ci) {
		if (world.getBlock(x, y, z) == (Object) this) {
			EntityCopperGolem.tryBuild(world, x, y, z);
		}
	}
}
