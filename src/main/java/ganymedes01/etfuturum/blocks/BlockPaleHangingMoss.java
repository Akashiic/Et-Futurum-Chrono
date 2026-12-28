package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Hangs from a block or from more of the same moss, and grows down with bone meal.
 */
public class BlockPaleHangingMoss extends BlockHangingPlant implements IGrowable {

	private static final int TIP = 0;
	public static final int BODY = 1;
	private static final int SOUND_CHANCE = 500;

	@SideOnly(Side.CLIENT)
	private IIcon tipIcon;

	public BlockPaleHangingMoss() {
		super("pale_hanging_moss", ModSounds.soundMossCarpet, false, 14, 0);
		setNeedsShears();
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block above = world.getBlock(x, y + 1, z);
		return above == this || above.isLeaves(world, x, y + 1, z) || super.canBlockStay(world, x, y, z);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return getShape(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		super.onNeighborBlockChange(world, x, y, z, neighbor);
		if (world.getBlock(x, y, z) == this) {
			int shape = getShape(world, x, y, z);
			if (world.getBlockMetadata(x, y, z) != shape) {
				world.setBlockMetadataWithNotify(x, y, z, shape, 2);
			}
		}
	}

	private int getShape(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z) == this ? BODY : TIP;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		setBlockBounds((float) minX, world.getBlockMetadata(x, y, z) == TIP ? 0.125F : 0, (float) minZ, (float) maxX, 1, (float) maxZ);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(SOUND_CHANCE) == 0) {
			Block above = world.getBlock(x, y + 1, z);
			if (above == ModBlocks.PALE_OAK_LOG.get() || above == ModBlocks.LEAVES.get()) {
				world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.pale_hanging_moss.idle", 1.0F, 1.0F, false);
			}
		}
	}

	private int getHeightBelowTip(World world, int x, int y, int z) {
		do {
			y--;
		} while (world.getBlock(x, y, z) == this);
		return y;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		int growY = getHeightBelowTip(world, x, y, z);
		return growY >= 0 && world.isAirBlock(x, growY, z);
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World world, Random random, int x, int y, int z) {
		return true;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random random, int x, int y, int z) {
		world.setBlock(x, getHeightBelowTip(world, x, y, z), z, this, TIP, 3);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return meta == BODY || side == 1 ? blockIcon : tipIcon; //The item asks for the upper side, and the block in the world for the lower one
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		tipIcon = reg.registerIcon(getTextureName() + "_tip");
	}
}
