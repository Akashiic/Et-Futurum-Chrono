package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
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
 * A plant with the shape of a cross that is one block high.
 */
public class BlockSmallPlant extends BlockBush implements IShearable, IQuadModelBlock {

	private boolean needsShears;
	private boolean ignoresSilkTouch;
	private boolean growsOnDryGround;
	private boolean hasItemTexture;
	private PlantOffset offset = PlantOffset.NONE;

	/**
	 * @param replaceable If other blocks can be placed at the position of the plant, like tall grass
	 * @param width       In pixels
	 * @param height      In pixels
	 */
	public BlockSmallPlant(String name, SoundType sound, boolean replaceable, int width, int height) {
		super(replaceable ? Material.vine : Material.plants);
		setBlockName(Utils.getUnlocalisedName(name));
		setBlockTextureName(name);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		Utils.setBlockSound(this, sound);
		float offset = (16 - width) / 32.0F;
		setBlockBounds(offset, 0, offset, 1 - offset, height / 16.0F, 1 - offset);
		setTickRandomly(false);
	}

	/**
	 * It only drops itself if it is broken with shears or silk touch.
	 */
	public BlockSmallPlant setNeedsShears() {
		needsShears = true;
		return this;
	}

	/**
	 * It only drops itself if it is broken with shears.
	 */
	public BlockSmallPlant setNeedsShearsOnly() {
		ignoresSilkTouch = true;
		return setNeedsShears();
	}

	/**
	 * It can also grow on sand and terracotta.
	 */
	public BlockSmallPlant setGrowsOnDryGround() {
		growsOnDryGround = true;
		return this;
	}

	/**
	 * The item has its own texture instead of that of the block.
	 */
	public BlockSmallPlant setHasItemTexture() {
		hasItemTexture = true;
		return this;
	}

	public BlockSmallPlant setOffset(PlantOffset offset) {
		this.offset = offset;
		return this;
	}

	@Override
	protected boolean canPlaceBlockOn(Block ground) {
		return super.canPlaceBlockOn(ground) || growsOnDryGround && isDryGround(ground);
	}

	public static boolean isDryGround(Block ground) {
		return ground.getMaterial() == Material.sand && ground != Blocks.gravel && ground != Blocks.soul_sand || ground == Blocks.hardened_clay || ground == Blocks.stained_hardened_clay;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return needsShears ? null : super.getItemDropped(meta, random, fortune);
	}

	@Override
	protected boolean canSilkHarvest() {
		return needsShears && !ignoresSilkTouch;
	}

	@Override
	public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
		return needsShears;
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		drops.add(new ItemStack(this));
		return drops;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return hasItemTexture ? getTextureName() : null;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL_2D_ITEM;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return PlantModels.CROSS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return getIcon(0, meta);
	}

	@Override
	public PlantOffset getModelOffset() {
		return offset;
	}

	/**
	 * @return true if the plant can be placed at a position without destroying anything
	 */
	protected final boolean canSpreadTo(World world, int x, int y, int z) {
		return world.blockExists(x, y, z) && world.isAirBlock(x, y, z) && canBlockStay(world, x, y, z);
	}
}
