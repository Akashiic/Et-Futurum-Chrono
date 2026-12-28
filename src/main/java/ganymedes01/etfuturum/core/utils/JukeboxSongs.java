package ganymedes01.etfuturum.core.utils;

import com.google.common.collect.ImmutableMap;
import ganymedes01.etfuturum.items.ItemEtFuturumRecord;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.IBlockAccess;

import java.util.Map;

/**
 * The length of the music of the records, what comparators get from them, and the playlists that are made of the records in a chest on a jukebox.
 */
public class JukeboxSongs {

	private static final int TICKS_PER_SECOND = 20;
	private static final int MAX_POWER = 15;
	/** {seconds, comparator output}, by the name of the record */
	private static final Map<String, int[]> SONGS = ImmutableMap.<String, int[]>builder()
			.put("13", new int[]{178, 1}).put("cat", new int[]{185, 2}).put("blocks", new int[]{345, 3}).put("chirp", new int[]{185, 4})
			.put("far", new int[]{174, 5}).put("mall", new int[]{197, 6}).put("mellohi", new int[]{96, 7}).put("stal", new int[]{150, 8})
			.put("strad", new int[]{188, 9}).put("ward", new int[]{251, 10}).put("11", new int[]{71, 11}).put("wait", new int[]{238, 12})
			.put("pigstep", new int[]{149, 13}).put("otherside", new int[]{195, 14}).put("5", new int[]{178, 15}).put("relic", new int[]{218, 14})
			.put("creator", new int[]{176, 12}).put("creator_music_box", new int[]{73, 11}).put("precipice", new int[]{299, 13})
			.put("tears", new int[]{175, 10}).put("lava_chicken", new int[]{134, 9}).put("bounce", new int[]{234, 8}).put("flurry", new int[]{154, 7}).build();

	private JukeboxSongs() {
	}

	private static int[] getSong(ItemStack stack) {
		//Records of other mods may have the name of one of the game
		return stack != null && stack.getItem() instanceof ItemRecord record && isFromGame(record) ? SONGS.get(record.recordName) : null;
	}

	private static boolean isFromGame(ItemRecord record) {
		return record.getClass() == ItemRecord.class || record instanceof ItemEtFuturumRecord;
	}

	public static boolean isRecord(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemRecord;
	}

	/**
	 * @return If the music is over. Nobody knows how long the music of records of other mods is, so it only ends when they are taken out.
	 */
	public static boolean isOver(ItemStack stack, long ticks) {
		int[] song = getSong(stack);
		return song != null && ticks >= (long) (song[0] + 1) * TICKS_PER_SECOND;
	}

	/**
	 * @param original What the comparator would get, which depends on the ID of the item and can be anything for records of mods
	 */
	public static int getComparatorOutput(ItemStack stack, int original) {
		int[] song = getSong(stack);
		return song != null ? song[1] : Math.max(0, Math.min(original, MAX_POWER));
	}

	/**
	 * @return The chest above the jukebox whose records it plays one after the other, or null. Large chests don't work.
	 */
	public static IInventory getPlaylist(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != Blocks.jukebox || !(world.getTileEntity(x, y + 1, z) instanceof TileEntityChest chest)) {
			return null;
		}
		chest.checkForAdjacentChests();
		boolean large = chest.adjacentChestXNeg != null || chest.adjacentChestXPos != null || chest.adjacentChestZNeg != null || chest.adjacentChestZPos != null;
		return large ? null : chest;
	}

	/**
	 * @return The slot of the first record after the position, starting again at the first slot after the last one, or -1
	 */
	public static int findNext(IInventory playlist, int position) {
		int size = playlist.getSizeInventory();
		int start = Math.max(-1, Math.min(position, size));
		for (int offset = 1; offset <= size; offset++) {
			int slot = (start + offset) % size;
			if (isRecord(playlist.getStackInSlot(slot))) {
				return slot;
			}
		}
		return -1;
	}
}
