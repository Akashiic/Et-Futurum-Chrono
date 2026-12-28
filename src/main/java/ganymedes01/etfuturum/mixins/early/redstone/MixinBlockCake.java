package ganymedes01.etfuturum.mixins.early.redstone;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCake;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockCake.class)
public abstract class MixinBlockCake extends Block {

	@Unique
	private static final int etfuturum$SLICES = 7;

	protected MixinBlockCake(Material material) {
		super(material);
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return Math.max(0, etfuturum$SLICES - world.getBlockMetadata(x, y, z)) * 2;
	}
}
