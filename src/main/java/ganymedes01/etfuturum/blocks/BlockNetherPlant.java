package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Plants of the Nether forests. They grow on nylium, soul soil, mycelium and wherever grass grows, but not on soul sand.
 */
public abstract class BlockNetherPlant extends BlockBush {

	protected BlockNetherPlant(Block.SoundType sound, float width, float height) {
		Utils.setBlockSound(this, sound);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		float edge = (1 - width) / 2;
		setBlockBounds(edge, 0, edge, 1 - edge, height, 1 - edge);
	}

	@Override
	public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
		return EnumPlantType.Nether;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y - 1, z);
		return block == ModBlocks.NYLIUM.get() || block == ModBlocks.SOUL_SOIL.get() || block == Blocks.mycelium
				|| block.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, Blocks.tallgrass);
	}
}
