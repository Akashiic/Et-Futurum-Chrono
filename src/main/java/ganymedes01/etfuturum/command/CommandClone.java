package ganymedes01.etfuturum.command;

import net.minecraft.block.Block;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

class CommandClone extends ModernCommand {

	private static final int MAX_BLOCKS = 32768;
	private static final int SEND_TO_CLIENTS = 2;

	CommandClone() {
		super("clone");
	}

	private static class CopiedBlock {

		private final int x;
		private final int y;
		private final int z;
		private final Block block;
		private final int meta;
		private final NBTTagCompound tile;

		private CopiedBlock(World world, int x, int y, int z) {
			this.x = x;
			this.y = y;
			this.z = z;
			block = world.getBlock(x, y, z);
			meta = world.getBlockMetadata(x, y, z);
			TileEntity tileEntity = world.getTileEntity(x, y, z);
			tile = tileEntity == null ? null : new NBTTagCompound();
			if (tile != null) {
				tileEntity.writeToNBT(tile);
			}
		}
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 9);
		ChunkCoordinates a = parseBlockPosition(sender, args, 0);
		ChunkCoordinates b = parseBlockPosition(sender, args, 3);
		ChunkCoordinates to = parseBlockPosition(sender, args, 6);
		ChunkCoordinates from = new ChunkCoordinates(Math.min(a.posX, b.posX), Math.min(a.posY, b.posY), Math.min(a.posZ, b.posZ));
		int sizeX = Math.abs(a.posX - b.posX) + 1;
		int sizeY = Math.abs(a.posY - b.posY) + 1;
		int sizeZ = Math.abs(a.posZ - b.posZ) + 1;
		if ((long) sizeX * sizeY * sizeZ > MAX_BLOCKS) {
			throw new CommandException(getKey("tooBig"), (long) sizeX * sizeY * sizeZ, MAX_BLOCKS);
		}
		boolean isMasked = false;
		boolean isForced = false;
		boolean isMoved = false;
		for (int i = 9; i < args.length; i++) {
			switch (args[i]) {
				case "masked" -> isMasked = true;
				case "force" -> isForced = true;
				case "move" -> isMoved = true;
				case "replace", "normal" -> {
				}
				default -> throw wrongUsage();
			}
		}
		World world = sender.getEntityWorld();
		if (!isLoaded(world, from, sizeX, sizeY, sizeZ) || !isLoaded(world, to, sizeX, sizeY, sizeZ)) {
			throw new CommandException("commands.etfuturum.fill.outOfWorld");
		}
		boolean overlaps = Math.abs(from.posX - to.posX) < sizeX && Math.abs(from.posY - to.posY) < sizeY && Math.abs(from.posZ - to.posZ) < sizeZ;
		if (overlaps && !isForced && !isMoved) {
			throw new CommandException(getKey("overlap"));
		}

		//Blocks that need others are placed last and removed first
		List<CopiedBlock> solid = new ArrayList<>();
		List<CopiedBlock> attached = new ArrayList<>();
		for (int y = 0; y < sizeY; y++) {
			for (int z = 0; z < sizeZ; z++) {
				for (int x = 0; x < sizeX; x++) {
					CopiedBlock copy = new CopiedBlock(world, from.posX + x, from.posY + y, from.posZ + z);
					if (!isMasked || copy.block != Blocks.air) {
						(copy.block.renderAsNormalBlock() || copy.tile != null ? solid : attached).add(copy);
					}
				}
			}
		}
		List<CopiedBlock> copies = new ArrayList<>(solid);
		copies.addAll(attached);
		if (isMoved) {
			for (int i = copies.size() - 1; i >= 0; i--) {
				CopiedBlock copy = copies.get(i);
				setBlock(world, copy.x, copy.y, copy.z, Blocks.air, 0);
			}
		}
		int offsetX = to.posX - from.posX;
		int offsetY = to.posY - from.posY;
		int offsetZ = to.posZ - from.posZ;
		for (CopiedBlock copy : copies) {
			int x = copy.x + offsetX;
			int y = copy.y + offsetY;
			int z = copy.z + offsetZ;
			setBlock(world, x, y, z, copy.block, copy.meta);
			TileEntity tile = copy.tile == null ? null : world.getTileEntity(x, y, z);
			if (tile != null) {
				copy.tile.setInteger("x", x);
				copy.tile.setInteger("y", y);
				copy.tile.setInteger("z", z);
				tile.readFromNBT(copy.tile);
				tile.markDirty();
				world.markBlockForUpdate(x, y, z);
			}
		}
		for (CopiedBlock copy : copies) {
			world.notifyBlockChange(copy.x + offsetX, copy.y + offsetY, copy.z + offsetZ, copy.block);
			if (isMoved) {
				world.notifyBlockChange(copy.x, copy.y, copy.z, Blocks.air);
			}
		}
		if (copies.isEmpty()) {
			throw new CommandException(getKey("failed"));
		}
		succeed(sender, "success", copies.size());
	}

	private static boolean isLoaded(World world, ChunkCoordinates from, int sizeX, int sizeY, int sizeZ) {
		return world.checkChunksExist(from.posX, from.posY, from.posZ, from.posX + sizeX - 1, from.posY + sizeY - 1, from.posZ + sizeZ - 1);
	}

	/**
	 * Without the drops of what was there.
	 */
	static void setBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getTileEntity(x, y, z) instanceof IInventory inventory) {
			for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
				inventory.setInventorySlotContents(slot, null);
			}
		}
		world.setBlock(x, y, z, block, meta, SEND_TO_CLIENTS);
		if (world.getBlock(x, y, z) == block && world.getBlockMetadata(x, y, z) != meta) {
			world.setBlockMetadataWithNotify(x, y, z, meta, SEND_TO_CLIENTS);
		}
	}
}
