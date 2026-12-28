package ganymedes01.etfuturum.world.map;

import com.google.common.collect.ImmutableList;
import ganymedes01.etfuturum.api.OverworldAPI;
import ganymedes01.etfuturum.ducks.IExplorationMap;
import ganymedes01.etfuturum.world.EtFuturumWorldGenerator;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiomeManager;
import ganymedes01.etfuturum.world.structure.OceanMonument;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.common.BiomeDictionary;

import java.util.List;
import java.util.function.BiFunction;

/**
 * Maps that lead to structures. This mod only finds ocean monuments, the other structures are found by the mod that generates them, see
 * {@link ganymedes01.etfuturum.api.ExplorationMapAPI}.
 * <p>
 * Loot is made while chunks are generated, which is too early to search. So chests get empty maps that know what to look for, and those become maps when
 * a player opens the chest, or at the latest when a player has them.
 */
public final class ExplorationMaps {

	/** All of 26.4. They are the names of the items there, here they are only kinds of {@link Items#filled_map}. */
	public static final List<String> NAMES = ImmutableList.of("abandoned_camp_map", "buried_ancient_city_map", "buried_mineshaft_map", "buried_treasure_map",
			"buried_trial_chambers_map", "desert_pyramid_map", "desert_village_map", "jungle_pyramid_map", "ocean_monument_map", "plains_village_map",
			"savanna_village_map", "snowy_village_map", "swamp_hut_map", "taiga_village_map", "warm_ocean_ruins_map", "woodland_mansion_map");

	private static final String MAP = "etfuturum:exploration_map";
	private static final String NAME = "etfuturum:map_name";
	/** What an item that isn't a map yet has to look for. */
	private static final String SEARCH = "etfuturum:map_search";
	private static final String DESTINATION = "Destination";
	private static final String RADIUS = "Radius";
	private static final String SKIP_EXISTING = "SkipExisting";
	private static final String DECORATION = "Decoration";
	private static final String ZOOM = "Zoom";
	private static final int MAX_ZOOM = 4;

	private static final int MAP_SIZE = 128;
	/** Biomes are generated in cells of 4 blocks. */
	private static final int CELL = 4;
	private static final int NEIGHBORS = 8;
	/** Brightness of the colors of maps. */
	private static final int LOW = 0;
	private static final int NORMAL = 1;
	private static final int HIGH = 2;
	private static final int LOWEST = 3;

	private static BiFunction<World, NBTTagCompound, int[]> locator;

	private ExplorationMaps() {
	}

	public static void setLocator(BiFunction<World, NBTTagCompound, int[]> newLocator) {
		locator = newLocator;
	}

	/**
	 * @return If there is a mod that finds more than ocean monuments
	 */
	public static boolean hasLocator() {
		return locator != null;
	}

	/**
	 * For the parameters see {@link ganymedes01.etfuturum.api.ExplorationMapAPI#create}.
	 */
	public static ItemStack create(String map, String destination, String decoration, int zoom, int radius, boolean skipExisting, String name) {
		if (!NAMES.contains(map) || MapTarget.byName(decoration) == null) {
			throw new IllegalArgumentException("Unknown map: " + map + " with " + decoration);
		}
		NBTTagCompound search = new NBTTagCompound();
		search.setString(DESTINATION, destination);
		search.setInteger(RADIUS, radius);
		search.setBoolean(SKIP_EXISTING, skipExisting);
		search.setString(DECORATION, decoration);
		search.setByte(ZOOM, (byte) MathHelper.clamp_int(zoom, 0, MAX_ZOOM));
		ItemStack stack = new ItemStack(Items.map);
		stack.setTagInfo(SEARCH, search);
		mark(stack, map, name);
		return stack;
	}

	private static void mark(ItemStack stack, String map, String name) {
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null) {
			nbt = new NBTTagCompound();
			stack.setTagCompound(nbt);
		}
		nbt.setString(MAP, map);
		if (name != null && !name.isEmpty()) {
			nbt.setString(NAME, name);
		}
	}

	/**
	 * @return The name of the item in 26.4, null if it isn't an exploration map
	 */
	public static String getMap(ItemStack stack) {
		return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(MAP) ? stack.getTagCompound().getString(MAP) : null;
	}

	/**
	 * @return null if it isn't an exploration map
	 */
	public static String getDisplayName(ItemStack stack) {
		String map = getMap(stack);
		if (map == null) {
			return null;
		}
		String name = stack.getTagCompound().getString(NAME);
		return StatCollector.translateToLocal(name.isEmpty() ? "item.etfuturum." + map + ".name" : name);
	}

	/**
	 * @return If it still has to be searched for what it leads to
	 */
	public static boolean isUnlocated(ItemStack stack) {
		return stack != null && stack.getItem() == Items.map && stack.hasTagCompound() && stack.getTagCompound().hasKey(SEARCH);
	}

	/**
	 * Searches for what the maps in a chest lead to.
	 */
	public static void locateAll(IInventory inventory, EntityPlayer player) {
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (isUnlocated(stack)) {
				ItemStack map;
				if (inventory instanceof TileEntity tile) {
					map = locate(stack, player.worldObj, tile.xCoord, tile.yCoord, tile.zCoord);
				} else {
					map = locate(stack, player.worldObj, inventory instanceof Entity entity ? entity : player);
				}
				inventory.setInventorySlotContents(slot, map);
			}
		}
	}

	public static ItemStack locate(ItemStack stack, World world, Entity entity) {
		return locate(stack, world, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY), MathHelper.floor_double(entity.posZ));
	}

	/**
	 * @param stack One for which {@link #isUnlocated} is true
	 * @return A map, or null if nothing was found
	 */
	public static ItemStack locate(ItemStack stack, World world, int x, int y, int z) {
		NBTTagCompound search = stack.getTagCompound().getCompoundTag(SEARCH);
		MapTarget target = MapTarget.byName(search.getString(DECORATION));
		int[] place = target == null ? null : find(world, search, x, y, z);
		if (place == null) {
			return null;
		}
		ItemStack map = new ItemStack(Items.filled_map, 1, world.getUniqueDataId("map"));
		String name = "map_" + map.getItemDamage();
		MapData data = new MapData(name);
		data.scale = search.getByte(ZOOM);
		int size = MAP_SIZE << data.scale;
		data.xCenter = getCenter(place[0], size);
		data.zCenter = getCenter(place[1], size);
		data.dimension = world.provider.dimensionId;
		drawBiomes(data, world);
		((IExplorationMap) data).etfuturum$addTarget(target, place[0], place[1]);
		data.markDirty();
		world.setItemData(name, data);
		if (stack.hasDisplayName()) {
			map.setStackDisplayName(stack.getDisplayName());
		}
		mark(map, getMap(stack), stack.getTagCompound().getString(NAME));
		return map;
	}

	/**
	 * Maps are squares of a grid, so what they lead to can be near an edge.
	 */
	private static int getCenter(int coordinate, int size) {
		int half = MAP_SIZE / 2;
		return Math.floorDiv(coordinate + half, size) * size + size / 2 - half;
	}

	/**
	 * Asks the mod that generates structures.
	 *
	 * @param destination A structure of 26.4
	 * @param radius      In cells of the grid of the structure
	 * @return The x and the z of the nearest one, or null if there is none or no such mod
	 */
	public static int[] findStructure(World world, String destination, int x, int y, int z, int radius, boolean skipExisting) {
		if (locator == null) {
			return null;
		}
		NBTTagCompound wanted = new NBTTagCompound();
		wanted.setString(DESTINATION, destination);
		wanted.setInteger("X", x);
		wanted.setInteger("Y", y);
		wanted.setInteger("Z", z);
		wanted.setInteger(RADIUS, radius);
		wanted.setBoolean(SKIP_EXISTING, skipExisting);
		return locator.apply(world, wanted);
	}

	private static int[] find(World world, NBTTagCompound search, int x, int y, int z) {
		int[] found = findStructure(world, search.getString(DESTINATION), x, y, z, search.getInteger(RADIUS), search.getBoolean(SKIP_EXISTING));
		if (found != null) {
			return found;
		}
		return MapTarget.MONUMENT.name.equals(search.getString(DECORATION)) && world.provider.dimensionId == 0 && !OverworldAPI.hasStructure(world, "monument") && EtFuturumWorldGenerator.isMonumentGenerationEnabled()
				? findMonument(world, x >> 4, z >> 4, search.getInteger(RADIUS)) : null;
	}

	/**
	 * Searches one ring of cells after the other.
	 */
	private static int[] findMonument(World world, int chunkX, int chunkZ, int radius) {
		int cellX = OceanMonument.getCell(chunkX);
		int cellZ = OceanMonument.getCell(chunkZ);
		for (int ring = 0; ring <= radius; ring++) {
			for (int x = -ring; x <= ring; x++) {
				int step = Math.abs(x) == ring ? 1 : 2 * ring;
				for (int z = -ring; z <= ring; z += step) {
					ChunkCoordIntPair chunk = OceanMonument.getChunkInCell(world, cellX + x, cellZ + z);
					if (chunk != null) {
						return new int[]{chunk.chunkXPos * 16, chunk.chunkZPos * 16};
					}
				}
			}
		}
		return null;
	}

	/**
	 * Draws the outlines of land and water, like in newer versions. No chunk is generated for it.
	 */
	private static void drawBiomes(MapData data, World world) {
		boolean[] water = getWater(data, world);
		for (int z = 1; z < MAP_SIZE - 1; z++) {
			for (int x = 1; x < MAP_SIZE - 1; x++) {
				int index = x + z * MAP_SIZE;
				int count = 0;
				for (int offsetX = -1; offsetX <= 1; offsetX++) {
					for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
						if ((offsetX != 0 || offsetZ != 0) && water[index + offsetX + offsetZ * MAP_SIZE]) {
							count++;
						}
					}
				}
				MapColor color = MapColor.airColor;
				int brightness = LOWEST;
				if (water[index]) {
					color = MapColor.adobeColor;
					if (count == NEIGHBORS) {
						if (z % 2 == 0) {
							brightness = getWaves(x, z);
						} else {
							color = MapColor.airColor;
						}
					} else if (count > 5) {
						brightness = NORMAL;
					} else if (count > 1) {
						brightness = LOW;
					}
				} else if (count > 0) {
					color = MapColor.brownColor;
					brightness = count > 3 ? NORMAL : LOWEST;
				}
				if (color != MapColor.airColor) {
					data.colors[index] = (byte) (color.colorIndex * 4 + brightness);
				}
			}
		}
	}

	private static int getWaves(int x, int z) {
		return switch ((x + (int) (MathHelper.sin(z) * 7)) / 8 % 5) {
			case 1, 3 -> NORMAL;
			case 2 -> HIGH;
			default -> LOW;
		};
	}

	private static boolean[] getWater(MapData data, World world) {
		int scale = 1 << data.scale;
		int minX = Math.floorDiv(data.xCenter - MAP_SIZE / 2 * scale, CELL);
		int minZ = Math.floorDiv(data.zCenter - MAP_SIZE / 2 * scale, CELL);
		int width = Math.max(1, MAP_SIZE * scale / CELL);
		BiomeGenBase[] biomes = world.getWorldChunkManager().getBiomesForGeneration(null, minX, minZ, width, width);
		boolean[] water = new boolean[MAP_SIZE * MAP_SIZE];
		for (int z = 0; z < MAP_SIZE; z++) {
			for (int x = 0; x < MAP_SIZE; x++) {
				water[x + z * MAP_SIZE] = isWater(biomes[x * scale / CELL + z * scale / CELL * width]);
			}
		}
		return water;
	}

	private static boolean isWater(BiomeGenBase biome) {
		String name = OverworldBiomeManager.getName(biome);
		if (name == null) {
			return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN) || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.RIVER);
		}
		return name.endsWith("ocean") || name.endsWith("river") || name.equals("swamp") || name.equals("mangrove_swamp");
	}
}
