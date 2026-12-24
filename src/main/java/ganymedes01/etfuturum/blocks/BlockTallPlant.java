package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.BlockBush;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Random;

/**
 * A plant that is two blocks high. Only the lower half drops something. Bit 8 of the metadata is set for the upper half, the others are the
 * same for both halves.
 */
public abstract class BlockTallPlant extends BlockBush implements IQuadModelBlock {

	protected static final int UPPER = 8;

	protected BlockTallPlant(String name, SoundType sound) {
		setBlockName(Utils.getUnlocalisedName(name));
		setBlockTextureName(name);
		Utils.setBlockSound(this, sound);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		setTickRandomly(false);
		setBlockBounds(0, 0, 0, 1, 1, 1);
	}

	protected static boolean isUpper(int meta) {
		return (meta & UPPER) != 0;
	}

	/**
	 * @return true if a lower half with this metadata has an upper half
	 */
	protected boolean hasUpperHalf(int lowerMeta) {
		return true;
	}

	/**
	 * @return The metadata of the lower half when it is placed by a player or another entity
	 */
	protected int getMetaForPlacer(EntityLivingBase placer) {
		return 0;
	}

	/**
	 * Places both halves.
	 */
	public void place(World world, int x, int y, int z, int lowerMeta, int flags) {
		world.setBlock(x, y + 1, z, this, lowerMeta | UPPER, 2);
		world.setBlock(x, y, z, this, lowerMeta, flags);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return y + 1 < world.getHeight() && super.canPlaceBlockAt(world, x, y, z) && world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) {
			return super.canBlockStay(world, x, y, z);
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (isUpper(meta)) {
			return world.getBlock(x, y - 1, z) == this && !isUpper(world.getBlockMetadata(x, y - 1, z));
		}
		return (!hasUpperHalf(meta) || world.getBlock(x, y + 1, z) == this) && super.canBlockStay(world, x, y, z);
	}

	@Override
	protected void checkAndDropBlock(World world, int x, int y, int z) {
		if (!canBlockStay(world, x, y, z)) {
			int meta = world.getBlockMetadata(x, y, z);
			if (!isUpper(meta)) {
				dropBlockAsItem(world, x, y, z, meta, 0);
				if (world.getBlock(x, y + 1, z) == this) {
					world.setBlock(x, y + 1, z, CompatWater.getBlockLeftBehind(world, x, y + 1, z), 0, 2);
				}
			}
			world.setBlock(x, y, z, CompatWater.getBlockLeftBehind(world, x, y, z), 0, 2);
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int meta = getMetaForPlacer(placer);
		if (hasUpperHalf(meta)) {
			place(world, x, y, z, meta, 2);
		} else {
			world.setBlockMetadataWithNotify(x, y, z, meta, 2);
		}
	}

	@Override
	public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
		if (isUpper(meta)) {
			if (world.getBlock(x, y - 1, z) == this) {
				if (player.capabilities.isCreativeMode) {
					world.setBlockToAir(x, y - 1, z);
				} else {
					world.func_147480_a(x, y - 1, z, true);
				}
			}
		} else if (player.capabilities.isCreativeMode && world.getBlock(x, y + 1, z) == this) {
			world.setBlock(x, y + 1, z, CompatWater.getBlockLeftBehind(world, x, y + 1, z), 0, 2);
		}
		super.onBlockHarvested(world, x, y, z, meta, player);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return isUpper(meta) ? null : super.getItemDropped(meta, random, fortune);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL_2D_ITEM;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return getModelIcon(0, meta);
	}
}
