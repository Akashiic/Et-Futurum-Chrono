package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockPinkPetals extends BaseFlower implements IGrowable, IQuadModelBlock {

	private static final int STEM = 1;
	/** The directions for the upper two bits of the metadata, clockwise from north */
	private static final int[] FACING = {0, 1, 3, 2};

	@SideOnly(Side.CLIENT)
	private IIcon stemIcon;

	public BlockPinkPetals() {
		this("pink_petals");
	}

	/**
	 * @param name Also used for the textures, together with the suffix {@code _stem} for the stems
	 */
	public BlockPinkPetals(String name) {
		super();
		setNames(name);
		Utils.setBlockSound(this, ModSounds.soundPinkPetals);
	}

	/**
	 * @return The direction as a number from 0 to 3, clockwise from north
	 */
	public static int getFacing(int meta) {
		return FACING[meta >> 2 & 3];
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return PlantModels.FLOWER_BED[meta & 3][getFacing(meta)];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icon == STEM ? stemIcon : blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getModelColor(IBlockAccess world, int x, int y, int z) {
		return Blocks.grass.colorMultiplier(world, x, y, z);
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon(getTextureName());
		stemIcon = reg.registerIcon(getTextureName() + "_stem");
	}

	@Override
	public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
		int ordinal = MathHelper.floor_double((double) (placer.rotationYaw / 90.0F) + 0.5D) & 3;
		switch (ordinal) {
			case 1:
				ordinal = 4;
				break;
			case 2:
				ordinal = 12;
				break;
			case 3:
				ordinal = 8;
				break;
		}
		worldIn.setBlockMetadataWithNotify(x, y, z, ordinal, 2);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
		return addSegment(this, world, x, y, z, player);
	}

	/**
	 * Adds one more of the held item to a block that can have up to 4 of them in its lower two bits.
	 */
	static boolean addSegment(Block block, World world, int x, int y, int z, EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		int meta = world.getBlockMetadata(x, y, z);
		if (stack == null || stack.getItem() != Item.getItemFromBlock(block) || meta % 4 == 3) {
			return false;
		}
		world.playSound(x + 0.5F, y + 0.5F, z + 0.5F, block.stepSound.func_150496_b()/*getPlaceSound*/, (block.stepSound.getVolume() + 1.0F) / 2.0F, block.stepSound.getPitch() * 0.8F, false);
		world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		return true;
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return (meta % 4) + 1;
	}

	@Override
	public int getDamageValue(World worldIn, int x, int y, int z) {
		return 0;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
		setBlockBounds(0, 0, 0, 1, 0.1875F, 1);
	}

	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x, y, z, 1 + x, 0.1875 + y, 1 + z);
	}

	@Override
	public String getItemIconName() {
		return getTextureName();
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL_2D_ITEM;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return true;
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
		int meta = world.getBlockMetadata(x, y, z);
		if (meta % 4 < 3) {
			world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
		} else {
			dropBlockAsItem(world, x, y, z, new ItemStack(getItemDropped(meta, random, 0), 1, quantityDropped(meta, 0, random)));
		}
	}
}
