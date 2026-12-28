package ganymedes01.etfuturum.mixins.early.jukebox;

import ganymedes01.etfuturum.core.utils.JukeboxSongs;
import ganymedes01.etfuturum.ducks.IModernJukebox;
import net.minecraft.block.BlockJukebox;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives power while the music plays, works with hoppers and plays the records in the chest above.
 */
@Mixin(BlockJukebox.TileEntityJukebox.class)
public abstract class MixinTileEntityJukebox extends TileEntity implements IInventory, IModernJukebox {

	@Unique
	private static final int PLAY_RECORD = 1005;
	@Unique
	private static final int NOTE_INTERVAL = 20;
	@Unique
	private static final int NOTE_COLORS = 4;
	@Unique
	private static final double NOTE_COLOR_STEP = 1 / 24D;
	@Unique
	private static final double NOTE_HEIGHT = 1.2D;

	@Unique
	private boolean etfuturum$playing;
	@Unique
	private long etfuturum$ticks;
	@Unique
	private int etfuturum$position = -1;

	@Shadow
	public abstract ItemStack func_145856_a();

	@Shadow
	public abstract void func_145857_a(ItemStack stack);

	@Inject(method = "readFromNBT", at = @At("TAIL"))
	private void etfuturum$readSong(NBTTagCompound compound, CallbackInfo ci) {
		etfuturum$playing = compound.hasKey("ticks_since_song_started") && func_145856_a() != null;
		etfuturum$ticks = compound.getLong("ticks_since_song_started");
		etfuturum$position = compound.hasKey("playlist_position") ? compound.getInteger("playlist_position") : -1;
	}

	@Inject(method = "writeToNBT", at = @At("TAIL"))
	private void etfuturum$writeSong(NBTTagCompound compound, CallbackInfo ci) {
		if (etfuturum$playing) {
			compound.setLong("ticks_since_song_started", etfuturum$ticks);
		}
		if (etfuturum$position >= 0) {
			compound.setInteger("playlist_position", etfuturum$position);
		}
	}

	/** Servers with Bukkit say no here, as the jukebox of 1.7 has nothing to do */
	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) {
			return;
		}
		if (etfuturum$playing && !JukeboxSongs.isOver(func_145856_a(), etfuturum$ticks)) {
			if (etfuturum$ticks % NOTE_INTERVAL == 0) {
				double y = yCoord + NOTE_HEIGHT + (etfuturum$getPlaylist() != null ? 1 : 0);
				((WorldServer) worldObj).func_147487_a("note", xCoord + 0.5D, y, zCoord + 0.5D, 0, worldObj.rand.nextInt(NOTE_COLORS) * NOTE_COLOR_STEP, 0, 0, 1);
			}
			etfuturum$ticks++;
			return;
		}
		boolean ended = etfuturum$playing;
		if (ended) {
			etfuturum$playing = false;
			etfuturum$ticks = 0;
			worldObj.playAuxSFX(PLAY_RECORD, xCoord, yCoord, zCoord, 0);
		}
		IInventory playlist = etfuturum$getPlaylist();
		if (playlist != null) {
			etfuturum$playNext(playlist);
		}
		if (ended) {
			etfuturum$notifyNeighbors();
		}
	}

	@Unique
	private IInventory etfuturum$getPlaylist() {
		return JukeboxSongs.getPlaylist(worldObj, xCoord, yCoord, zCoord);
	}

	/**
	 * Swaps the record with the next one of the playlist, or plays it again if there is no other
	 */
	@Unique
	private void etfuturum$playNext(IInventory playlist) {
		ItemStack record = func_145856_a();
		etfuturum$position = JukeboxSongs.findNext(playlist, etfuturum$position);
		if (etfuturum$position >= 0) {
			ItemStack next = playlist.getStackInSlot(etfuturum$position);
			playlist.setInventorySlotContents(etfuturum$position, record);
			setInventorySlotContents(0, next);
		} else if (record != null) {
			setInventorySlotContents(0, record);
		}
	}

	@Unique
	private void etfuturum$notifyNeighbors() {
		worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, Blocks.jukebox);
		markDirty();
	}

	@Override
	public boolean etfuturum$isPlaying() {
		return etfuturum$playing;
	}

	@Override
	public void etfuturum$onRecordChanged() {
		etfuturum$playing = func_145856_a() != null;
		etfuturum$ticks = 0;
		etfuturum$notifyNeighbors();
	}

	@Override
	public int etfuturum$getPlaylistPosition() {
		return etfuturum$position;
	}

	@Override
	public int getSizeInventory() {
		return 1;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? func_145856_a() : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		ItemStack record = getStackInSlot(slot);
		if (record != null && amount > 0) {
			setInventorySlotContents(slot, null);
			return record;
		}
		return null;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		return null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot != 0) {
			return;
		}
		func_145857_a(stack);
		if (worldObj != null && !worldObj.isRemote) {
			worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, stack == null ? 0 : 1, 2);
			worldObj.playAuxSFX(PLAY_RECORD, xCoord, yCoord, zCoord, stack == null ? 0 : Item.getIdFromItem(stack.getItem()));
			etfuturum$onRecordChanged();
		}
	}

	@Override
	public String getInventoryName() {
		return Blocks.jukebox.getUnlocalizedName() + ".name";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return 1;
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64;
	}

	@Override
	public void openInventory() {
	}

	@Override
	public void closeInventory() {
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return slot == 0 && func_145856_a() == null && JukeboxSongs.isRecord(stack);
	}
}
