package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

/**
 * Grows on the side of a block and makes entities bounce. The metadata is the direction it grows to, plus 4 if it is fully grown.
 */
public class BlockShelfMushroom extends Block implements IQuadModelBlock, IGrowable, IBouncyBlock {

	private static final int GROWN = 4;
	private static final float FALL_DAMAGE = 0.5F;

	/** The boxes for the direction north: the cap and the stem of the small one, then of the big one. */
	private static final float[][][] BOXES = {{{3, 9, 9, 13, 11, 16}, {5, 8, 12, 11, 9, 16}}, {{1, 8, 6, 15, 11, 16}, {4, 6, 10, 12, 8, 16}}};

	/** The first index is the age, the second one is the direction. */
	private static final float[][][][] TURNED_BOXES = {HorizontalFacing.turnBoxes(BOXES[0]), HorizontalFacing.turnBoxes(BOXES[1])};

	@SideOnly(Side.CLIENT)
	private IIcon[] stages;

	public BlockShelfMushroom() {
		super(Material.plants);
		setBlockName(Utils.getUnlocalisedName("shelf_mushroom"));
		setBlockTextureName("shelf_mushroom");
		setHardness(0.2F);
		setHarvestLevel("axe", 0);
		Utils.setBlockSound(this, ModSounds.soundShelfMushroom);
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	private static int getAge(int meta) {
		return meta >> 2 & 1;
	}

	private static boolean hasSupport(World world, int x, int y, int z, int facing) {
		ForgeDirection direction = HorizontalFacing.getDirection(facing);
		return world.isSideSolid(x - direction.offsetX, y, z - direction.offsetZ, direction);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		if (super.canPlaceBlockAt(world, x, y, z)) {
			for (int facing = 0; facing < 4; facing++) {
				if (hasSupport(world, x, y, z, facing)) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		int firstSupported = 0;
		for (int facing = 3; facing >= 0; facing--) {
			if (hasSupport(world, x, y, z, facing)) {
				if (HorizontalFacing.getDirection(facing).ordinal() == side) {
					return facing;
				}
				firstSupported = facing;
			}
		}
		return firstSupported;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return hasSupport(world, x, y, z, world.getBlockMetadata(x, y, z));
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		}
	}

	public static float[][] getBoxes(int meta) {
		return TURNED_BOXES[getAge(meta)][meta & 3];
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return 1 + getAge(meta);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
		entity.fallDistance *= FALL_DAMAGE;
		if (!world.isRemote && entity instanceof EntityPlayer player && !player.isSneaking()) {
			//The player who bounces hears it already
			world.playSoundToNearExcept(player, Reference.MODERN_ASSET_VER + ":block.shelf_mushroom.bounce", 1.0F, 1.0F);
		}
	}

	@Override
	public double getBounciness() {
		return 0.75D;
	}

	@Override
	public void onBounce(World world, int x, int y, int z, Entity entity) {
		if (entity instanceof EntityItem || entity instanceof EntityTNTPrimed) {
			return;
		}
		String sound = Reference.MODERN_ASSET_VER + ":block.shelf_mushroom.bounce";
		if (world.isRemote) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1.0F, 1.0F, false);
		} else {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1.0F, 1.0F);
		}
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return getAge(world.getBlockMetadata(x, y, z)) == 0;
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
		world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) | GROWN, 3);
	}

	private void setBounds(int meta, int box) {
		float[] bounds = BOXES[getAge(meta)][box];
		HorizontalFacing.setBlockBounds(this, meta, bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5]);
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity) {
		int meta = world.getBlockMetadata(x, y, z);
		for (int box = 0; box < 2; box++) {
			setBounds(meta, box);
			AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
			if (mask.intersectsWith(bounds)) {
				list.add(bounds);
			}
		}
		setBlockBoundsBasedOnState(world, x, y, z);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		float[][] boxes = BOXES[getAge(meta)];
		float[] cap = boxes[0];
		HorizontalFacing.setBlockBounds(this, meta, cap[0], boxes[1][1], cap[2], cap[3], cap[4], cap[5]);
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
		int meta = world.getBlockMetadata(x, y, z);
		return PlantModels.SHELF_MUSHROOM[getAge(meta)][meta & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return PlantModels.SHELF_MUSHROOM[1][0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return stages[icon];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon(getTextureName() + "_particle");
		stages = new IIcon[2];
		for (int i = 0; i < stages.length; i++) {
			stages[i] = reg.registerIcon(getTextureName() + "_stage" + i);
		}
	}
}
