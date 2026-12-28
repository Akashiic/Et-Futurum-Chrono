package ganymedes01.etfuturum.mixins.early.furnaces;

import ganymedes01.etfuturum.core.utils.FurnaceRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFurnace;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockFurnace.class)
public class MixinBlockFurnace {

	/** Set while it only changes between lit and unlit */
	@Shadow
	private static boolean field_149934_M;

	@Inject(method = "breakBlock", at = @At("HEAD"))
	private void dropExperience(World world, int x, int y, int z, Block block, int meta, CallbackInfo ci) {
		if (!field_149934_M) {
			FurnaceRules.dropExperience(world, world.getTileEntity(x, y, z), x + 0.5D, y + 0.5D, z + 0.5D);
		}
	}
}
