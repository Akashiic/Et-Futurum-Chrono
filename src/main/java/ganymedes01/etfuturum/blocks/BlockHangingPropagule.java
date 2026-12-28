package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Grows below mangrove leaves and only drops a propagule once it is fully grown. The metadata is the age.
 */
public class BlockHangingPropagule extends BaseBlock implements IGrowable {
	public static final int MAX_AGE = 4;
	private static final float[] MIN_Y = {13 / 16F, 10 / 16F, 7 / 16F, 3 / 16F, 0};

	public BlockHangingPropagule() {
		super(Material.plants);
		setNames("mangrove_propagule_hanging");
		setHardness(0.0F);
		setBlockSound(Block.soundTypeGrass);
		setTickRandomly(true);
		setCreativeTab(null);
	}

	public static int getAge(IBlockAccess world, int x, int y, int z) {
		return Math.min(world.getBlockMetadata(x, y, z), MAX_AGE);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.getBlock(x, y + 1, z) == ModBlocks.LEAVES.get() && world.getBlockMetadata(x, y + 1, z) % 4 == 0;
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!world.isRemote) {
			func_149853_b(world, random, x, y, z);
		}
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return getAge(world, x, y, z) < MAX_AGE;
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
		return true;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random rand, int x, int y, int z) {
		int age = getAge(world, x, y, z);
		if (age < MAX_AGE) {
			world.setBlockMetadataWithNotify(x, y, z, age + 1, 2);
		}
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return meta >= MAX_AGE ? ModBlocks.SAPLING.getItem() : null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return ModBlocks.SAPLING.getItem();
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		float offsetX = (float) PlantOffset.HORIZONTAL.getX(x, z);
		float offsetZ = (float) PlantOffset.HORIZONTAL.getZ(x, z);
		setBlockBounds(0.4375F + offsetX, MIN_Y[getAge(world, x, y, z)], 0.4375F + offsetZ, 0.5625F + offsetX, 1.0F, 0.5625F + offsetZ);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.HANGING_PROPAGULE;
	}
}
