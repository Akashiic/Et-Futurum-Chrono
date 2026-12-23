package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The part of a big dripleaf below the leaf. The metadata is the direction.
 */
public class BlockBigDripleafStem extends Block implements IQuadModelBlock, IGrowable {

	public BlockBigDripleafStem() {
		super(Material.plants);
		setBlockName(Utils.getUnlocalisedName("big_dripleaf_stem"));
		setBlockTextureName("big_dripleaf_stem");
		setHardness(0.1F);
		setHarvestLevel("axe", 0);
		Utils.setBlockSound(this, ModSounds.soundBigDripleaf);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y - 1, z);
		return (ground == this || BlockBigDripleaf.isSoil(ground)) && BlockBigDripleaf.isDripleafPart(world.getBlock(x, y + 1, z));
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			world.scheduleBlockUpdate(x, y, z, this, 1);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!canBlockStay(world, x, y, z)) {
			world.func_147480_a(x, y, z, true);
		}
	}

	/**
	 * @return The height of the leaf that belongs to the stem at a position
	 */
	private int getLeafY(World world, int x, int y, int z) {
		while (world.getBlock(x, y, z) == this) {
			y++;
		}
		return y;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return BlockBigDripleaf.growTaller(world, x, getLeafY(world, x, y, z), z, true);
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
		BlockBigDripleaf.growTaller(world, x, getLeafY(world, x, y, z), z, false);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(ModBlocks.BIG_DRIPLEAF.get());
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return Item.getItemFromBlock(ModBlocks.BIG_DRIPLEAF.get());
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		HorizontalFacing.setBlockBounds(this, world.getBlockMetadata(x, y, z), 5, 0, 9, 11, 16, 15);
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
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return PlantModels.BIG_DRIPLEAF_STEM[world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return blockIcon;
	}
}
