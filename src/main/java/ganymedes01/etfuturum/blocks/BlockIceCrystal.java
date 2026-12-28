package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * The metadata is the direction it points to.
 */
public class BlockIceCrystal extends Block {

	private static final float HEIGHT = 7 / 16F;
	private static final float OFFSET = 3 / 16F;
	private static final int SOUND_CHANCE = 100;

	public BlockIceCrystal() {
		super(MaterialNotSolid.CRYSTAL);
		this.setHardness(1.5F);
		this.setLightLevel(4 / 15F);
		this.setHarvestLevel("pickaxe", 0);
		Utils.setBlockSound(this, ModSounds.soundIceCrystal);
		this.setBlockName(Utils.getUnlocalisedName("ice_crystal"));
		this.setBlockTextureName("ice_crystal");
		this.setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return side;
	}

	@Override
	public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
		return super.canPlaceBlockOnSide(world, x, y, z, side) && canStay(world, x, y, z, side);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return canStay(world, x, y, z, world.getBlockMetadata(x, y, z));
	}

	/**
	 * @param side The direction it points to
	 */
	public static boolean canStay(World world, int x, int y, int z, int side) {
		ForgeDirection direction = ForgeDirection.getOrientation(side);
		return world.isSideSolid(x - direction.offsetX, y - direction.offsetY, z - direction.offsetZ, direction);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			world.func_147480_a/*destroyBlock*/(x, y, z, true);
		}
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		ForgeDirection direction = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
		setBlockBounds(getMin(direction.offsetX), getMin(direction.offsetY), getMin(direction.offsetZ), getMax(direction.offsetX), getMax(direction.offsetY), getMax(direction.offsetZ));
	}

	private static float getMin(int offset) {
		if (offset == 0) {
			return OFFSET;
		}
		return offset > 0 ? 0 : 1 - HEIGHT;
	}

	private static float getMax(int offset) {
		if (offset == 0) {
			return 1 - OFFSET;
		}
		return offset > 0 ? HEIGHT : 1;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (random.nextInt(SOUND_CHANCE) == 0) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MODERN_ASSET_VER + ":block.ice_crystal.ambient", 1.0F, MathHelper.randomFloatClamp(random, 0.8F, 1.2F), false);
		}
	}

	@Override
	public int getMobilityFlag() {
		return 1;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.AMETHYST_CLUSTER;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return getTextureName();
	}
}
