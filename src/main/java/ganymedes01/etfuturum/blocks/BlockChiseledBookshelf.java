package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityChiseledBookshelf;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Holds six books. The metadata is the direction of the front.
 */
public class BlockChiseledBookshelf extends BlockQuadModel {

	private static final int COLUMNS = 3;

	public BlockChiseledBookshelf() {
		super(Material.wood, "chiseled_bookshelf", "chiseled_bookshelf_empty", "chiseled_bookshelf_occupied", "chiseled_bookshelf_side", "chiseled_bookshelf_top");
		setHardness(1.5F);
		setHarvestLevel("axe", 0);
		setBlockSound(ModSounds.soundChiseledBookshelf);
	}

	private static void playSound(World world, int x, int y, int z, String name, ItemStack book) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.chiseled_bookshelf." + name + (book.getItem() == Items.enchanted_book ? ".enchanted" : ""), 1, 1);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int column = HorizontalFacing.getColumn(world.getBlockMetadata(x, y, z), side, hitX, hitZ, COLUMNS);
		if (column < 0 || !(world.getTileEntity(x, y, z) instanceof TileEntityChiseledBookshelf shelf)) {
			return false;
		}
		int slot = hitY >= 0.5F ? column : column + COLUMNS;
		ItemStack held = player.getHeldItem();
		ItemStack book = shelf.getStackInSlot(slot);
		if (book == null) {
			if (held == null || !shelf.isItemValidForSlot(slot, held)) {
				return ConfigFunctions.enableModernItemUse;
			}
			if (!world.isRemote) {
				ItemStack placed = held.copy();
				placed.stackSize = 1;
				if (!player.capabilities.isCreativeMode) {
					held.stackSize--;
				}
				shelf.setInventorySlotContents(slot, placed);
				playSound(world, x, y, z, "insert", placed);
			}
		} else if (!world.isRemote) {
			shelf.setInventorySlotContents(slot, null);
			playSound(world, x, y, z, "pickup", book);
			if (!player.inventory.addItemStackToInventory(book)) {
				player.dropPlayerItemWithRandomChoice(book, false);
			}
			player.inventoryContainer.detectAndSendChanges();
		}
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y, z) != this) {
			if (world.getTileEntity(x, y, z) instanceof TileEntityChiseledBookshelf shelf) {
				shelf.dropItems();
			}
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, block);
			super.breakBlock(world, x, y, z, block, meta);
		}
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return world.getTileEntity(x, y, z) instanceof TileEntityChiseledBookshelf shelf ? shelf.getLastSlot() + 1 : 0;
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	protected ItemStack createStackedBlock(int meta) {
		return new ItemStack(Item.getItemFromBlock(this));
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityChiseledBookshelf();
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return true;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return FULL_CUBE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int books = world.getTileEntity(x, y, z) instanceof TileEntityChiseledBookshelf shelf ? shelf.getBooks() : 0;
		return FurnitureModels.CHISELED_BOOKSHELF[books][world.getBlockMetadata(x, y, z) & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.CHISELED_BOOKSHELF[0][0];
	}
}
