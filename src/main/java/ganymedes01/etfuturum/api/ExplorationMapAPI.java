package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.function.BiFunction;

/**
 * For mods that generate structures. This mod has the maps that lead to them, the other one knows where they are and puts maps in its chests. It can be
 * on the server only. Can be used by reflection, nothing here will be renamed.
 */
public final class ExplorationMapAPI {

	/**
	 * Goes up when something is added.
	 */
	public static final int VERSION = 1;

	private ExplorationMapAPI() {
	}

	/**
	 * Makes an item for a chest. The structure is searched for when a player opens the chest or gets the item in another way, and then it becomes a map.
	 * If nothing is found the item disappears.
	 *
	 * @param map          The item of 26.4, for example buried_treasure_map
	 * @param destination  What the locator gets: a structure of 26.4, or one of its tags with # in front
	 * @param decoration   What the map shows there, with the name of 26.4, for example red_x
	 * @param zoom         0 to 4, like the zoom of other maps
	 * @param radius       How far to search. What it means is up to the locator, in 26.4 it is in cells of the grid of the structure
	 * @param skipExisting If the structure should be one that no other map leads to
	 * @param name         The key of a name for the map, or null for the one of the item
	 * @return null if maps like this are turned off
	 * @throws IllegalArgumentException If there is no such map or decoration
	 */
	public static ItemStack create(String map, String destination, String decoration, int zoom, int radius, boolean skipExisting, String name) {
		return ConfigBlocksItems.enableExplorationMaps ? ExplorationMaps.create(map, destination, decoration, zoom, radius, skipExisting, name) : null;
	}

	/**
	 * Sets who finds the structures. There is one for all worlds, and a new one replaces it. It is called on the thread of the server and gets this:
	 * <ul>
	 * <li>Destination (string): a structure, or a tag with # in front</li>
	 * <li>X, Y, Z (int): where to begin</li>
	 * <li>Radius (int)</li>
	 * <li>SkipExisting (boolean)</li>
	 * </ul>
	 *
	 * @param locator Returns the x and the z of the nearest one, or null if there is none
	 */
	public static void setLocator(BiFunction<World, NBTTagCompound, int[]> locator) {
		ExplorationMaps.setLocator(locator);
	}
}
