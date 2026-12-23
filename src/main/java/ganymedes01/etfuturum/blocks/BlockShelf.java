package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityShelf;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Shows three items. With a redstone signal it connects to the shelves next to it and swaps their items with the hotbar.
 * The metadata is the direction of the front, plus 4 with a signal.
 */
public class BlockShelf extends BlockQuadModel {

	private static final int POWERED = 4;
	private static final int MAX_ROW_LENGTH = 3;
	private static final float[][][] BOXES = HorizontalFacing.turnBoxes(new float[]{0, 12, 11, 16, 16, 13}, new float[]{0, 0, 13, 16, 16, 16}, new float[]{0, 0, 11, 16, 4, 13});
	/** The first index is the same as for {@link FurnitureModels#SHELF_BACK}. */
	private static final QuadModel[][] MODELS = createModels();

	public BlockShelf(WoodVariant wood) {
		super(Material.wood, wood.getName() + "_shelf", wood.getName() + "_shelf");
		setHardness(2.0F);
		setResistance(5.0F);
		setHarvestLevel("axe", 0);
		setBlockSound(ModSounds.soundShelf);
	}

	private static QuadModel[][] createModels() {
		QuadModel[][] models = new QuadModel[FurnitureModels.SHELF_BACK.length][4];
		for (int back = 0; back < models.length; back++) {
			for (int facing = 0; facing < 4; facing++) {
				models[back][facing] = new QuadModel().add(FurnitureModels.SHELF_BODY[facing]).add(FurnitureModels.SHELF_BACK[back][facing]);
			}
		}
		return models;
	}

	private static TileEntityShelf getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityShelf shelf ? shelf : null;
	}

	/**
	 * @param steps How far the other shelf is to the left, or to the right if it is negative
	 * @return A shelf next to this one that can be in the same row, or null
	 */
	private static TileEntityShelf getNeighbor(IBlockAccess world, int x, int y, int z, int facing, int steps) {
		ForgeDirection left = HorizontalFacing.getDirection(facing + 1);
		x += left.offsetX * steps;
		z += left.offsetZ * steps;
		return world.getBlock(x, y, z) instanceof BlockShelf && world.getBlockMetadata(x, y, z) == (POWERED | facing) ? getTile(world, x, y, z) : null;
	}

	/**
	 * @return The shelves in the same row, from left to right
	 */
	private static Deque<TileEntityShelf> getRow(IBlockAccess world, TileEntityShelf shelf, int facing) {
		Deque<TileEntityShelf> row = new ArrayDeque<>();
		row.add(shelf);
		TileEntityShelf last = shelf;
		for (int i = 1; i < MAX_ROW_LENGTH && last != null && last.isConnectedLeft(); i++) {
			last = getNeighbor(world, shelf.xCoord, shelf.yCoord, shelf.zCoord, facing, i);
			if (last != null) {
				row.addFirst(last);
			}
		}
		last = shelf;
		for (int i = 1; i < MAX_ROW_LENGTH && last != null && last.isConnectedRight(); i++) {
			last = getNeighbor(world, shelf.xCoord, shelf.yCoord, shelf.zCoord, facing, -i);
			if (last != null) {
				row.addLast(last);
			}
		}
		return row;
	}

	private static void connect(World world, int x, int y, int z, int facing) {
		TileEntityShelf shelf = getTile(world, x, y, z);
		if (shelf == null) {
			return;
		}
		int length = 1;
		boolean connectLeft = false;
		boolean connectRight = false;
		TileEntityShelf left = getNeighbor(world, x, y, z, facing, 1);
		if (left != null) {
			int leftLength = getRow(world, left, facing).size();
			if (length + leftLength <= MAX_ROW_LENGTH) {
				length += leftLength;
				connectLeft = true;
				left.setConnected(left.isConnectedLeft(), true);
			}
		}
		TileEntityShelf right = getNeighbor(world, x, y, z, facing, -1);
		if (right != null && length + getRow(world, right, facing).size() <= MAX_ROW_LENGTH) {
			connectRight = true;
			right.setConnected(true, right.isConnectedRight());
		}
		shelf.setConnected(connectLeft, connectRight);
	}

	private static void disconnect(World world, int x, int y, int z, int facing) {
		TileEntityShelf left = getNeighbor(world, x, y, z, facing, 1);
		if (left != null) {
			left.setConnected(left.isConnectedLeft(), false);
		}
		TileEntityShelf right = getNeighbor(world, x, y, z, facing, -1);
		if (right != null) {
			right.setConnected(false, right.isConnectedRight());
		}
		TileEntityShelf shelf = getTile(world, x, y, z);
		if (shelf != null) {
			shelf.setConnected(false, false);
		}
	}

	private void updatePower(World world, int x, int y, int z) {
		if (world.isRemote) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
		if (powered == ((meta & POWERED) != 0)) {
			return;
		}
		int facing = meta & 3;
		world.setBlockMetadataWithNotify(x, y, z, powered ? facing | POWERED : facing, 3);
		if (powered) {
			connect(world, x, y, z, facing);
		} else {
			disconnect(world, x, y, z, facing);
		}
		playSound(world, x, y, z, powered ? "activate" : "deactivate");
		VibrationManager.emit(world, powered ? VibrationEvent.BLOCK_ACTIVATE : VibrationEvent.BLOCK_DEACTIVATE, x + 0.5D, y + 0.5D, z + 0.5D, null, this);
	}

	private static void playSound(World world, int x, int y, int z, String name) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.shelf." + name, 1, 1);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer), 3);
		updatePower(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		updatePower(world, x, y, z);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y, z) != this) {
			if ((meta & POWERED) != 0 && !world.isRemote) {
				disconnect(world, x, y, z, meta & 3);
			}
			TileEntityShelf shelf = getTile(world, x, y, z);
			if (shelf != null) {
				shelf.dropItems();
			}
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, block);
			super.breakBlock(world, x, y, z, block, meta);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int meta = world.getBlockMetadata(x, y, z);
		int slot = HorizontalFacing.getColumn(meta & 3, side, hitX, hitZ, TileEntityShelf.SIZE);
		TileEntityShelf shelf = getTile(world, x, y, z);
		if (slot < 0 || shelf == null) {
			return false;
		}
		if (world.isRemote) {
			return true;
		}
		if ((meta & POWERED) != 0) {
			if (swapHotbar(getRow(world, shelf, meta & 3), player)) {
				playSound(world, x, y, z, "multi_swap");
			}
		} else {
			ItemStack held = player.getHeldItem();
			ItemStack removed = shelf.getStackInSlot(slot);
			if (held == null && removed == null) {
				return true;
			}
			boolean keep = player.capabilities.isCreativeMode && removed == null;
			shelf.swap(slot, keep ? held.copy() : held);
			if (!keep) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, removed);
			}
			shelf.markDirty();
			playSound(world, x, y, z, removed == null ? "place_item" : held == null ? "take_item" : "single_swap");
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		}
		player.inventoryContainer.detectAndSendChanges();
		return true;
	}

	private static boolean swapHotbar(Deque<TileEntityShelf> row, EntityPlayer player) {
		int hotbarSlot = InventoryPlayer.getHotbarSize() - row.size() * TileEntityShelf.SIZE;
		boolean swapped = false;
		for (TileEntityShelf shelf : row) {
			for (int slot = 0; slot < TileEntityShelf.SIZE; slot++, hotbarSlot++) {
				ItemStack placed = player.inventory.getStackInSlot(hotbarSlot);
				ItemStack removed = shelf.swap(slot, placed);
				player.inventory.setInventorySlotContents(hotbarSlot, removed);
				swapped |= placed != null || removed != null;
			}
			shelf.markDirty();
		}
		return swapped;
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		TileEntityShelf shelf = getTile(world, x, y, z);
		if (shelf == null || HorizontalFacing.getFacing(ForgeDirection.getOrientation(side)) != (world.getBlockMetadata(x, y, z) & 3)) {
			return 0;
		}
		int signal = 0;
		for (int slot = 0; slot < TileEntityShelf.SIZE; slot++) {
			if (shelf.getStackInSlot(slot) != null) {
				signal |= 1 << slot;
			}
		}
		return signal;
	}

	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
		return HorizontalFacing.getFacing(side) == (world.getBlockMetadata(x, y, z) + 2 & 3);
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityShelf();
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
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		int back = 0;
		if ((meta & POWERED) != 0) {
			TileEntityShelf shelf = getTile(world, x, y, z);
			boolean left = shelf != null && shelf.isConnectedLeft();
			boolean right = shelf != null && shelf.isConnectedRight();
			back = left ? right ? 3 : 4 : right ? 2 : 1;
		}
		return MODELS[back][meta & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.SHELF_ITEM;
	}
}
