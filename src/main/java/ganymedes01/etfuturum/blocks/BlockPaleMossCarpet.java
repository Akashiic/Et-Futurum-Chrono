package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * A carpet that also grows up the walls next to it. The walls can be covered up to the block above, which is then another block of this kind
 * without the carpet itself. The metadata has a bit for each covered wall.
 */
public class BlockPaleMossCarpet extends Block implements IQuadModelBlock, IGrowable {

	private static final int ALL_SIDES = 15;
	private static final float[] CARPET = {0, 0, 0, 16, 1, 16};
	private static final float[][][] SHORT_SIDE = HorizontalFacing.turnBoxes(new float[]{0, 0, 0, 16, 10, 1});
	private static final float[][][] TALL_SIDE = HorizontalFacing.turnBoxes(new float[]{0, 0, 0, 16, 16, 1});
	private static final float THICKNESS = 0.0625F;

	private static final AtomicReferenceArray<QuadModel> MODELS = new AtomicReferenceArray<>(2 << 8);

	@SideOnly(Side.CLIENT)
	private IIcon tallSideIcon;
	@SideOnly(Side.CLIENT)
	private IIcon smallSideIcon;

	public BlockPaleMossCarpet() {
		super(Material.carpet);
		setBlockName(Utils.getUnlocalisedName("pale_moss_carpet"));
		setBlockTextureName("pale_moss_carpet");
		setHardness(0.1F);
		setHarvestLevel("hoe", 0);
		Utils.setBlockSound(this, ModSounds.soundMossCarpet);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		setBlockBounds(0, 0, 0, 1, THICKNESS, 1);
	}

	/**
	 * @return true if this block only covers walls
	 */
	private boolean isTopper(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z) == this;
	}

	private static int getSupportedSides(World world, int x, int y, int z) {
		int sides = 0;
		for (int facing = 0; facing < 4; facing++) {
			ForgeDirection direction = HorizontalFacing.getDirection(facing);
			if (BlockSupport.canHoldVines(world, x + direction.offsetX, y, z + direction.offsetZ, direction.getOpposite())) {
				sides |= 1 << facing;
			}
		}
		return sides;
	}

	/**
	 * @param allSides If false, each wall is only covered with a chance of 50%
	 * @return The metadata of the block that can be placed above the carpet, or 0 if there can be none
	 */
	private int getNewTopper(World world, int x, int y, int z, Random random, boolean allSides) {
		if (y + 1 >= world.getHeight() || isTopper(world, x, y, z) || !world.isAirBlock(x, y + 1, z)) {
			return 0;
		}
		return getSupportedSides(world, x, y, z) & getSupportedSides(world, x, y + 1, z) & (allSides ? ALL_SIDES : random.nextInt(ALL_SIDES + 1));
	}

	/**
	 * Places a carpet that is adjusted to the walls around it, as it can be found in the world.
	 */
	public void place(World world, int x, int y, int z, Random random, int flags) {
		world.setBlock(x, y, z, this, getSupportedSides(world, x, y, z), flags);
		int topper = getNewTopper(world, x, y, z, random, false);
		if (topper != 0) {
			world.setBlock(x, y + 1, z, this, topper, flags);
		}
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && !isTopper(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return !world.isAirBlock(x, y - 1, z);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return getSupportedSides(world, x, y, z);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		if (!world.isRemote) {
			int topper = getNewTopper(world, x, y, z, world.rand, false);
			if (topper != 0) {
				world.setBlock(x, y + 1, z, this, topper, 3);
			}
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
			return;
		}
		int oldSides = world.getBlockMetadata(x, y, z);
		int sides = getSupportedSides(world, x, y, z);
		if (isTopper(world, x, y, z)) {
			sides &= oldSides;
			if (sides == 0) {
				world.setBlockToAir(x, y, z);
				return;
			}
		}
		if (sides != oldSides) {
			world.setBlockMetadataWithNotify(x, y, z, sides, 2);
		}
	}

	/**
	 * Removes the part above the carpet as long as it can still be told apart from a carpet.
	 */
	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y + 1, z) == this && !isTopper(world, x, y, z)) {
			world.setBlock(x, y + 1, z, Blocks.air, 0, 2);
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		return isTopper(world, x, y, z) ? new ArrayList<>() : super.getDrops(world, x, y, z, meta, fortune);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return getNewTopper(world, x, y, z, world.rand, true) != 0;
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
		world.setBlock(x, y + 1, z, this, getNewTopper(world, x, y, z, random, true), 3);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return isTopper(world, x, y, z) ? null : AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + THICKNESS, z + 1);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		if (!isTopper(world, x, y, z)) {
			setBlockBounds(0, 0, 0, 1, THICKNESS, 1);
			return;
		}
		int sides = world.getBlockMetadata(x, y, z);
		boolean north = (sides & 1) != 0;
		boolean east = (sides & 2) != 0;
		boolean south = (sides & 4) != 0;
		boolean west = (sides & 8) != 0;
		boolean alongX = north || south;
		boolean alongZ = east || west;
		setBlockBounds(alongX || west ? 0 : 1 - THICKNESS, 0, alongZ || north ? 0 : 1 - THICKNESS, alongX || east ? 1 : THICKNESS, 1, alongZ || south ? 1 : THICKNESS);
	}

	@Override
	public void setBlockBoundsForItemRender() {
		setBlockBounds(0, 0, 0, 1, THICKNESS, 1);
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
		int sides = world.getBlockMetadata(x, y, z) & ALL_SIDES;
		int tallSides = getTallSides(world, x, y, z, sides);
		int index = (isTopper(world, x, y, z) ? 1 << 8 : 0) | tallSides << 4 | sides;
		QuadModel model = MODELS.get(index);
		if (model == null) {
			model = new QuadModel();
			if (index < 1 << 8) {
				model.add(PlantModels.PALE_MOSS_CARPET);
			}
			for (int facing = 0; facing < 4; facing++) {
				if ((sides & 1 << facing) != 0) {
					model.add(((tallSides & 1 << facing) != 0 ? PlantModels.PALE_MOSS_CARPET_TALL_SIDE : PlantModels.PALE_MOSS_CARPET_SHORT_SIDE)[facing]);
				}
			}
			MODELS.set(index, model);
		}
		return model;
	}

	private int getTallSides(IBlockAccess world, int x, int y, int z, int sides) {
		return world.getBlock(x, y + 1, z) == this ? sides & world.getBlockMetadata(x, y + 1, z) : 0;
	}

	/**
	 * @return The boxes of the carpet and the parts at the walls, in pixels
	 */
	public float[][] getOutlineBoxes(IBlockAccess world, int x, int y, int z) {
		int sides = world.getBlockMetadata(x, y, z) & ALL_SIDES;
		int tallSides = getTallSides(world, x, y, z, sides);
		List<float[]> boxes = new ArrayList<>(5);
		if (!isTopper(world, x, y, z)) {
			boxes.add(CARPET);
		}
		for (int facing = 0; facing < 4; facing++) {
			if ((sides & 1 << facing) != 0) {
				boxes.add(((tallSides & 1 << facing) != 0 ? TALL_SIDE : SHORT_SIDE)[facing][0]);
			}
		}
		return boxes.isEmpty() ? null : boxes.toArray(new float[0][]);
	}

	@Override
	public QuadModel getItemModel() {
		return PlantModels.PALE_MOSS_CARPET;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return switch (icon) {
			case 1 -> tallSideIcon;
			case 2 -> smallSideIcon;
			default -> blockIcon;
		};
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		tallSideIcon = reg.registerIcon(getTextureName() + "_side_tall");
		smallSideIcon = reg.registerIcon(getTextureName() + "_side_small");
	}
}
