package ganymedes01.etfuturum.mixins.early.netherwood;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.core.utils.NetherWood;
import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lava sets fire to everything made of wood. The wood of the Nether forests has the same material, but doesn't burn.
 */
@Mixin(BlockStaticLiquid.class)
public class MixinBlockStaticLiquid {

	@ModifyReturnValue(method = "isFlammable", at = @At("RETURN"))
	private boolean netherWoodDoesNotBurn(boolean flammable, World world, int x, int y, int z) {
		return flammable && !NetherWood.isNetherWood(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));
	}
}
