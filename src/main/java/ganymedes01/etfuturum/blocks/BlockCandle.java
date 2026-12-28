package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.recipes.ModRecipes;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * One to four candles. The metadata is the number of candles minus 1, plus 4 if they are lit.
 */
public class BlockCandle extends BlockCandleBase {

	private static final int LIT = 4;
	private static final int LIGHT_PER_CANDLE = 3;
	private static final float[][][] BOXES = {{{7, 0, 7, 9, 6, 9}}, {{5, 0, 6, 11, 6, 9}}, {{5, 0, 6, 10, 6, 11}}, {{5, 0, 5, 11, 6, 10}}};
	private static final float[][][] FLAMES = {
			{{8, 8, 8}},
			{{6, 7, 8}, {10, 8, 7}},
			{{8, 5, 10}, {6, 7, 8}, {9, 8, 7}},
			{{7, 5, 9}, {10, 7, 9}, {6, 7, 6}, {9, 8, 6}}};

	private final int color;

	/**
	 * @param color The same numbers as for wool, or -1 for a candle that isn't dyed
	 */
	public BlockCandle(int color) {
		super(getName(color), getName(color), getName(color) + "_lit");
		this.color = color;
	}

	public static String getName(int color) {
		return color < 0 ? "candle" : ModRecipes.dye_names[color] + "_candle";
	}

	public int getColor() {
		return color;
	}

	/**
	 * @return The candle with the given color, or -1 for the one that isn't dyed
	 */
	public static ModBlocks getCandle(int color) {
		return ModBlocks.CANDLES[color + 1];
	}

	private static boolean canAddCandle(int meta) {
		return (meta & 3) < 3;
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
		return FLAMES[meta & 3];
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES[world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	protected int getLight(int meta) {
		return ((meta & 3) + 1) * LIGHT_PER_CANDLE;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		int meta = world.getBlockMetadata(x, y, z);
		if (stack != null && Block.getBlockFromItem(stack.getItem()) == this && canAddCandle(meta) && player.capabilities.allowEdit) {
			if (!world.isRemote) {
				setMetadataAndLight(world, x, y, z, meta + 1);
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, stepSound.func_150496_b()/*getPlaceSound*/, (stepSound.getVolume() + 1) / 2, stepSound.getPitch() * 0.8F);
				VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
				if (!player.capabilities.isCreativeMode) {
					stack.stackSize--;
				}
			}
			return true;
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z).canPlaceTorchOnTop(world, x, y - 1, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!ConfigFunctions.enableModernBlockPlacement && !canBlockStay(world, x, y, z)) { //They float
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		} else {
			super.onNeighborBlockChange(world, x, y, z, neighbor);
		}
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return (meta & 3) + 1;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return FurnitureModels.CANDLES[world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return super.getModelIcon(isLit(meta) ? 1 : 0, meta);
	}
}
