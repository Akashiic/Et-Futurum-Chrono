package ganymedes01.etfuturum.mixins.early.placement;

import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockDoublePlant.class)
public abstract class MixinBlockDoublePlant extends BlockBush {

	private static final int TALL_GRASS = 2;
	private static final int LARGE_FERN = 3;

	@Shadow
	public abstract int func_149885_e/*getType*/(IBlockAccess world, int x, int y, int z);

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		int type = func_149885_e(world, x, y, z);
		return type == TALL_GRASS || type == LARGE_FERN || super.isReplaceable(world, x, y, z);
	}
}
