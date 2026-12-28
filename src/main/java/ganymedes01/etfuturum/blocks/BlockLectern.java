package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.GUIIDs;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityLectern;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import ganymedes01.etfuturum.core.handlers.ModernToolUse;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * The metadata is the direction of the front, plus 4 for the short moment it gives a redstone signal.
 */
public class BlockLectern extends BlockQuadModel {

	private static final int POWERED = 4;
	private static final int SIGNAL_TICKS = 2;
	private static final float[] BASE = {0, 0, 0, 16, 2, 16};
	private static final float[] POST = {4, 2, 4, 12, 14, 12};
	private static final float[][] COLLISION_BOXES = {BASE, POST};
	private static final float[][][] BOXES = HorizontalFacing.turnBoxes(BASE, POST, new float[]{0, 10, 1, 16, 14, 5.333333F}, new float[]{0, 12, 5.333333F, 16, 16, 9.666667F}, new float[]{0, 14, 9.666667F, 16, 18, 14});

	public BlockLectern() {
		super(Material.wood, "lectern", "lectern_base", "planks_oak", "lectern_front", "lectern_sides", "lectern_top");
		setHardness(2.5F);
		setHarvestLevel("axe", 0);
		setBlockSound(Block.soundTypeWood);
	}

	private void setPowered(World world, int x, int y, int z, boolean powered) {
		int facing = world.getBlockMetadata(x, y, z) & 3;
		world.setBlockMetadataWithNotify(x, y, z, powered ? facing | POWERED : facing, 3);
		world.notifyBlocksOfNeighborChange(x, y - 1, z, this);
	}

	/**
	 * Called on the server when a player who reads the book turns to another page.
	 */
	public void setPage(World world, int x, int y, int z, int page) {
		if (world.getTileEntity(x, y, z) instanceof TileEntityLectern lectern && lectern.getBook() != null && lectern.setPage(page)) {
			setPowered(world, x, y, z, true);
			world.scheduleBlockUpdate(x, y, z, this, SIGNAL_TICKS);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.book.page_turn", 1, world.rand.nextFloat() * 0.1F + 0.9F);
		}
	}

	/**
	 * Called on the server when a player takes the book.
	 */
	public void takeBook(World world, int x, int y, int z, EntityPlayer player) {
		if (world.getTileEntity(x, y, z) instanceof TileEntityLectern lectern && lectern.getBook() != null && player.capabilities.allowEdit) {
			ItemStack book = lectern.getBook();
			lectern.setBook(null);
			setPowered(world, x, y, z, false);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
			if (!player.inventory.addItemStackToInventory(book)) {
				player.dropPlayerItemWithRandomChoice(book, false);
			}
			player.inventoryContainer.detectAndSendChanges();
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if ((world.getBlockMetadata(x, y, z) & POWERED) != 0) {
			setPowered(world, x, y, z, false);
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!(world.getTileEntity(x, y, z) instanceof TileEntityLectern lectern)) {
			return false;
		}
		if (lectern.getBook() != null) {
			if (world.isRemote) {
				player.openGui(EtFuturum.instance, GUIIDs.LECTERN, world, x, y, z);
			}
			return true;
		}
		ItemStack stack = player.getHeldItem();
		if (!TileEntityLectern.isBook(stack)) {
			return ConfigFunctions.enableModernToolUse && ModernToolUse.isNoBlock(stack);
		}
		if (!world.isRemote) {
			ItemStack book = stack.copy();
			book.stackSize = 1;
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			lectern.setBook(book);
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, this);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.book.put", 1, 1);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		}
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y, z) != this) {
			if (world.getTileEntity(x, y, z) instanceof TileEntityLectern lectern && lectern.getBook() != null && !world.isRemote) {
				ForgeDirection direction = HorizontalFacing.getDirection(meta);
				TileEntityLectern.dropItem(world, x + 0.5D + direction.offsetX * 0.25D, y + 1, z + 0.5D + direction.offsetZ * 0.25D, lectern.getBook());
			}
			if ((meta & POWERED) != 0) {
				world.notifyBlocksOfNeighborChange(x, y - 1, z, this);
			}
			super.breakBlock(world, x, y, z, block, meta);
		}
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return (world.getBlockMetadata(x, y, z) & POWERED) != 0 ? 15 : 0;
	}

	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
		return side == 1 ? isProvidingWeakPower(world, x, y, z, side) : 0;
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return world.getTileEntity(x, y, z) instanceof TileEntityLectern lectern ? lectern.getComparatorSignal() : 0;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityLectern();
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES[world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	protected float[][] getCollisionBoxes(World world, int x, int y, int z) {
		return COLLISION_BOXES;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return FurnitureModels.LECTERN[world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.LECTERN[0];
	}
}
