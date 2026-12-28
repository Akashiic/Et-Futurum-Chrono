package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.tileentities.TileEntityMobHead;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The metadata is 0 on the ground, or 1 plus the direction it looks at on a wall. The rotation on the ground is in the tile entity.
 */
public class BlockMobHead extends BlockQuadModel {

	private static final int INVISIBLE_RENDER_TYPE = -1;
	private static final int ROTATIONS = 16;
	private static final QuadModel NO_MODEL = new QuadModel();
	private static final float[][] DRAGON_OUTLINE = {{4, 0, 4, 12, 8.5F, 12}};
	private static final float[][][] WALL_BOXES = HorizontalFacing.turnBoxes(new float[]{4, 4, 8, 12, 12, 16});

	private final boolean dragon;
	private final float[][] groundBoxes;
	private final float[][][] wallBoxes;

	public BlockMobHead(boolean dragon) {
		super(Material.circuits, dragon ? "dragon_head" : "piglin_head", "soul_sand");
		this.dragon = dragon;
		groundBoxes = new float[][]{dragon ? new float[]{4, 0, 4, 12, 8, 12} : new float[]{3, 0, 3, 13, 8, 13}};
		wallBoxes = dragon ? WALL_BOXES : HorizontalFacing.turnBoxes(new float[]{3, 4, 8, 13, 12, 16});
		setHardness(1.0F);
		setBlockSound(Block.soundTypeStone);
	}

	public boolean isDragon() {
		return dragon;
	}

	/**
	 * @return The direction it looks at, or -1 if it is on the ground
	 */
	public static int getWallFacing(int meta) {
		return meta == 0 ? -1 : meta - 1 & 3;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return HorizontalFacing.getFacing(ForgeDirection.getOrientation(side)) + 1;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		if (world.getTileEntity(x, y, z) instanceof TileEntityMobHead head) {
			head.setRotation(MathHelper.floor_double(placer.rotationYaw * ROTATIONS / 360.0F + 0.5D) & ROTATIONS - 1);
			if (!world.isRemote) {
				head.markForSync();
			}
		}
		onNeighborBlockChange(world, x, y, z, this);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileEntityMobHead head) {
			head.setPowered(world.isBlockIndirectlyGettingPowered(x, y, z));
		}
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityMobHead();
	}

	@Override
	public float[][] getOutlineBoxes(IBlockAccess world, int x, int y, int z) {
		float[][] boxes = getBoxes(world, x, y, z);
		return boxes == groundBoxes && boxes[0][0] == 4 ? DRAGON_OUTLINE : boxes;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		int facing = getWallFacing(world.getBlockMetadata(x, y, z));
		return facing < 0 ? groundBoxes : wallBoxes[facing];
	}

	@Override
	public int getRenderType() {
		return INVISIBLE_RENDER_TYPE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return NO_MODEL;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null;
	}
}
