package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Random;

/**
 * A whole cake with a candle. The lowest bit of the metadata is set if it is lit, the others are the color.
 */
public class BlockCandleCake extends BlockCandleBase {

	private static final int LIT = 1;
	private static final float[][] BOXES = {{1, 0, 1, 15, 8, 15}, {7, 8, 7, 9, 14, 9}};
	private static final float[][] FLAMES = {{8, 16, 8}};
	private static final int FULL_CAKE_SIGNAL = 14;
	private static final int CANDLE_ICON = 3;

	private final int firstColor;

	/**
	 * @param firstColor The color for the lowest metadata, or -1 for the candle that isn't dyed
	 */
	public BlockCandleCake(int firstColor) {
		super("candle_cake", "cake_side", "cake_top", "cake_bottom");
		this.firstColor = firstColor;
		setHardness(0.5F);
		setBlockSound(Block.soundTypeCloth);
		setCreativeTab(null);
	}

	/**
	 * Puts a candle on a cake.
	 */
	public static void place(World world, int x, int y, int z, int color) {
		ModBlocks block = color < 0 ? ModBlocks.CANDLE_CAKE : color < 8 ? ModBlocks.DYED_CANDLE_CAKE : ModBlocks.DYED_CANDLE_CAKE_2;
		world.setBlock(x, y, z, block.get(), color < 0 ? 0 : (color & 7) << 1, 3);
	}

	private Block getCandle(int meta) {
		return BlockCandle.getCandle(firstColor < 0 ? -1 : firstColor + (meta >> 1)).get();
	}

	@Override
	protected boolean isLit(int meta) {
		return (meta & LIT) != 0;
	}

	@Override
	protected int withLit(int meta, boolean lit) {
		return lit ? meta | LIT : meta & ~LIT;
	}

	@Override
	protected float[][] getFlames(int meta) {
		return FLAMES;
	}

	@Override
	protected int getLight(int meta) {
		return 3;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int meta = world.getBlockMetadata(x, y, z);
		if (tryLight(world, x, y, z, player)) {
			return true;
		}
		if (hitY > 0.5F && player.getHeldItem() == null && isLit(meta)) {
			extinguish(world, x, y, z, player);
			return true;
		}
		if (!player.canEat(false)) {
			return false;
		}
		if (!world.isRemote) {
			dropBlockAsItem(world, x, y, z, meta, 0);
			world.setBlock(x, y, z, Blocks.cake, 0, 3);
			Blocks.cake.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
		}
		return true;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z).getMaterial().isSolid();
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			world.setBlockToAir(x, y, z);
		} else {
			super.onNeighborBlockChange(world, x, y, z, neighbor);
		}
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		drops.add(new ItemStack(getCandle(meta)));
		return drops;
	}

	@Override
	protected boolean canSilkHarvest() {
		return false;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(getCandle(meta));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return Items.cake;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return FULL_CAKE_SIGNAL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return FurnitureModels.CANDLE_CAKE;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icon == CANDLE_ICON ? ((BlockCandle) getCandle(meta)).getModelIcon(0, isLit(meta) ? 4 : 0) : super.getModelIcon(2 - icon, meta);
	}
}
