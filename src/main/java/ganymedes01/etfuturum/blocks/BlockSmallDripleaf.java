package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;
import java.util.Random;

/**
 * Grows on clay and moss, or on other soil if it is under water. Bone meal turns it into a big dripleaf.
 */
public class BlockSmallDripleaf extends BlockTallPlant implements IGrowable, IShearable {

	private static final String[] ICON_NAMES = {"top", "side", "stem_top", "stem_bottom"};

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockSmallDripleaf() {
		super("small_dripleaf", ModSounds.soundSmallDripleaf);
		setBlockBounds(0.125F, 0, 0.125F, 0.875F, 1, 0.875F);
	}

	private static boolean growsOutOfWaterOn(Block ground) {
		return ground == Blocks.clay || ground == ModBlocks.MOSS_BLOCK.get() || ground == ModBlocks.PALE_MOSS_BLOCK.get();
	}

	@Override
	protected boolean canPlaceBlockOn(Block ground) {
		return BlockBigDripleaf.isSoil(ground);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && (growsOutOfWaterOn(world.getBlock(x, y - 1, z)) || world.getBlock(x, y, z).getMaterial() == Material.water);
	}

	@Override
	protected int getMetaForPlacer(EntityLivingBase placer) {
		return HorizontalFacing.getFacingTowards(placer);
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
		int lowerY = isUpper(meta) ? y - 1 : y;
		world.setBlock(x, lowerY + 1, z, CompatWater.getBlockLeftBehind(world, x, lowerY + 1, z), 0, 2);
		((BlockBigDripleaf) ModBlocks.BIG_DRIPLEAF.get()).placeWithRandomHeight(world, random, x, lowerY, z, meta & 3);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		drops.add(new ItemStack(this));
		return drops;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		setBlockBounds(0.125F, 0, 0.125F, 0.875F, isUpper(world.getBlockMetadata(x, y, z)) ? 0.8125F : 1, 0.875F);
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return (isUpper(meta) ? PlantModels.SMALL_DRIPLEAF_UPPER : PlantModels.SMALL_DRIPLEAF_LOWER)[meta & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return PlantModels.SMALL_DRIPLEAF_UPPER[0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icons[icon];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[ICON_NAMES.length];
		for (int i = 0; i < icons.length; i++) {
			icons[i] = reg.registerIcon(getTextureName() + "_" + ICON_NAMES[i]);
		}
	}
}
