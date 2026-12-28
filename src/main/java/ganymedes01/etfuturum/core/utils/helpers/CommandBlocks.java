package ganymedes01.etfuturum.core.utils.helpers;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.tileentities.ICommandBlockTile;
import ganymedes01.etfuturum.tileentities.TileEntityDirectionalCommandBlock;
import net.minecraft.block.Block;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * What the GUI of all command blocks shows and changes.
 */
public final class CommandBlocks {

	private static final String TRACK_OUTPUT = "TrackOutput";
	private static final String SUCCESS_COUNT = "SuccessCount";
	private static final int MAX_COMMAND_LENGTH = 32500;

	private CommandBlocks() {
	}

	private static NBTTagCompound write(CommandBlockLogic logic) {
		NBTTagCompound nbt = new NBTTagCompound();
		logic.func_145758_a/*writeToNBT*/(nbt);
		return nbt;
	}

	public static void resetSuccessCount(CommandBlockLogic logic) {
		if (logic.func_145760_g/*getSuccessCount*/() != 0) {
			NBTTagCompound nbt = write(logic);
			nbt.setInteger(SUCCESS_COUNT, 0);
			logic.func_145759_b/*readFromNBT*/(nbt);
		}
	}

	/**
	 * @return If the command block at this side of the one at the position ran and was successful
	 */
	public static boolean wasSuccessful(World world, int x, int y, int z, ForgeDirection side) {
		return world.getTileEntity(x + side.offsetX, y + side.offsetY, z + side.offsetZ) instanceof TileEntityCommandBlock tile
				&& tile.func_145993_a().func_145760_g/*getSuccessCount*/() > 0;
	}

	public static NBTTagCompound getEditorData(CommandBlockLogic logic) {
		NBTTagCompound data = new NBTTagCompound();
		data.setString("command", logic.func_145753_i/*getCommand*/());
		data.setString("output", logic.func_145749_h/*getLastOutput*/() == null ? "" : logic.func_145749_h/*getLastOutput*/().getUnformattedText());
		data.setBoolean("track_output", write(logic).getBoolean(TRACK_OUTPUT));
		return data;
	}

	public static NBTTagCompound getEditorData(TileEntityCommandBlock tile) {
		NBTTagCompound data = getEditorData(tile.func_145993_a());
		ICommandBlockTile settings = (ICommandBlockTile) tile;
		data.setByte("mode", (byte) Mode.get(tile.getBlockType()).ordinal());
		data.setBoolean("conditional", settings.isConditional());
		data.setBoolean("always_active", settings.isAlwaysActive());
		return data;
	}

	/**
	 * @return The command
	 */
	public static String applyEditorData(CommandBlockLogic logic, NBTTagCompound data) {
		String command = EditorData.getString(data, "command", MAX_COMMAND_LENGTH);
		boolean tracksOutput = data.getBoolean("track_output");
		NBTTagCompound nbt = write(logic);
		nbt.setBoolean(TRACK_OUTPUT, tracksOutput);
		logic.func_145759_b/*readFromNBT*/(nbt);
		logic.func_145752_a/*setCommand*/(command);
		if (!tracksOutput) {
			logic.func_145750_b/*setLastOutput*/(null);
		}
		return command;
	}

	public static void sendResult(EntityPlayer player, String command) {
		if (!MinecraftServer.getServer().isCommandBlockEnabled()) {
			player.addChatComponentMessage(new ChatComponentTranslation("advMode.notEnabled"));
		} else if (!command.isEmpty()) {
			player.addChatComponentMessage(new ChatComponentTranslation("advMode.setCommand.success", command));
		}
	}

	public static void applyEditorData(TileEntityCommandBlock tile, EntityPlayer player, NBTTagCompound data) {
		World world = tile.getWorldObj();
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		String command = applyEditorData(tile.func_145993_a(), data);
		boolean isAlwaysActive = data.getBoolean("always_active");
		boolean wasAlwaysActive = ((ICommandBlockTile) tile).isAlwaysActive();
		Mode oldMode = Mode.get(tile.getBlockType());
		Mode mode = Mode.VALUES[EditorData.getInteger(data, "mode", oldMode.ordinal(), 0, Mode.VALUES.length - 1)];
		if (mode != oldMode) {
			tile = replace(world, tile, oldMode, mode);
		}
		if (tile != null) {
			((ICommandBlockTile) tile).setAlwaysActive(isAlwaysActive);
			((ICommandBlockTile) tile).setConditional(data.getBoolean("conditional"));
			tile.markDirty();
			if (tile instanceof TileEntityDirectionalCommandBlock directional) {
				((BlockDirectionalCommandBlock) mode.getBlock()).startIfActive(world, x, y, z, directional);
			} else {
				world.markBlockForUpdate(x, y, z);
				if (mode == oldMode && isAlwaysActive && !wasAlwaysActive && (world.getBlockMetadata(x, y, z) & 1) == 0) {
					world.scheduleBlockUpdate(x, y, z, mode.getBlock(), mode.getBlock().tickRate(world));
				}
			}
		}
		sendResult(player, command);
	}

	/**
	 * Puts another command block there, with the same front and command.
	 */
	private static TileEntityCommandBlock replace(World world, TileEntityCommandBlock tile, Mode oldMode, Mode mode) {
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		int meta = world.getBlockMetadata(x, y, z);
		ForgeDirection front = oldMode == Mode.IMPULSE ? BlockDirectionalCommandBlock.getImpulseFront(meta) : BlockDirectionalCommandBlock.getFront(meta);
		if (front == ForgeDirection.UNKNOWN) {
			front = ForgeDirection.NORTH;
		}
		boolean isPowered = world.isBlockIndirectlyGettingPowered(x, y, z);
		NBTTagCompound logic = write(tile.func_145993_a());
		world.setBlock(x, y, z, mode.getBlock(), mode == Mode.IMPULSE ? front.ordinal() + 1 << 1 | (isPowered ? 1 : 0) : front.ordinal(), 3);
		TileEntity newTile = world.getTileEntity(x, y, z);
		if (!(newTile instanceof TileEntityCommandBlock commandBlock)) {
			return null;
		}
		commandBlock.func_145993_a().func_145759_b/*readFromNBT*/(logic);
		if (commandBlock instanceof TileEntityDirectionalCommandBlock directional) {
			directional.setPowered(isPowered);
		}
		return commandBlock;
	}

	/**
	 * In the order of the button.
	 */
	public enum Mode {
		CHAIN,
		REPEATING,
		IMPULSE;

		public static final Mode[] VALUES = values();

		public static Mode get(Block block) {
			return block instanceof BlockDirectionalCommandBlock directional ? directional.isChain() ? CHAIN : REPEATING : IMPULSE;
		}

		private Block getBlock() {
			return switch (this) {
				case CHAIN -> ModBlocks.CHAIN_COMMAND_BLOCK.get();
				case REPEATING -> ModBlocks.REPEATING_COMMAND_BLOCK.get();
				case IMPULSE -> Blocks.command_block;
			};
		}
	}
}
