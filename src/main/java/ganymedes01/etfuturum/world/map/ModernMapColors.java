package ganymedes01.etfuturum.world.map;

import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * The colors that maps have in newer versions, and which block has which one. Maps save the index of a color, so the colors that 1.7.10 has keep theirs.
 */
public final class ModernMapColors {

	private static final String FILE = "/assets/etfuturum/map_colors.txt";
	/** In 1.7.10 podzol is where newer versions have obsidian. Blocks of other mods still use the old color, so podzol gets a new index. */
	private static final String PODZOL = "podzol";
	private static final String[] OLD_COLORS = {"none", "grass", "sand", "wool", "fire", "ice", "metal", "plant", "snow", "clay", "dirt", "stone", "water",
			"wood", "quartz", "color_orange", "color_magenta", "color_light_blue", "color_yellow", "color_light_green", "color_pink", "color_gray",
			"color_light_gray", "color_cyan", "color_purple", "color_blue", "color_brown", "color_green", "color_red", "color_black", "gold", "diamond",
			"lapis", "emerald", null, "nether"};

	private static final Map<Block, MapColor[]> COLORS = new IdentityHashMap<>();

	private ModernMapColors() {
	}

	/**
	 * Has to be called after all blocks have been added.
	 */
	public static void load() {
		if (!ConfigFunctions.enableModernMapColors) {
			return;
		}
		Map<String, MapColor> palette = new HashMap<>();
		for (int i = 0; i < OLD_COLORS.length; i++) {
			if (OLD_COLORS[i] != null) {
				palette.put(OLD_COLORS[i], MapColor.mapColorArray[i]);
			}
		}
		Map<Block, MapColor[]> exact = new IdentityHashMap<>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] parts = line.split(" = ");
				String[] key = parts[0].split(":");
				if (key.length == 1) {
					addColor(palette, key[0], Integer.parseInt(parts[1], 16));
					continue;
				}
				String name = key[0] + ":" + key[1];
				if (!GameData.getBlockRegistry().containsKey(name)) { // Turned off in the config
					continue;
				}
				MapColor[] colors = exact.computeIfAbsent(GameData.getBlockRegistry().getObject(name), block -> new MapColor[16]);
				MapColor color = palette.get(parts[1]);
				if (key.length == 2) {
					Arrays.fill(colors, color);
				} else {
					colors[Integer.parseInt(key[2])] = color;
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read " + FILE + ": " + e);
		}
		exact.forEach((block, colors) -> COLORS.put(block, addSameDrops(block, colors)));
	}

	private static void addColor(Map<String, MapColor> palette, String name, int value) {
		MapColor known = palette.get(name);
		if (known != null) {
			known.colorValue = value;
			return;
		}
		MapColor closest = MapColor.airColor;
		int distance = Integer.MAX_VALUE;
		for (int i = MapColor.mapColorArray.length - 1; i > 0; i--) {
			MapColor other = MapColor.mapColorArray[i];
			if (other == null) {
				// Podzol gets the last one, so that the others have the same index as in newer versions
				int index = PODZOL.equals(name) ? i : getFreeIndex();
				palette.put(name, new MapColor(index, value));
				return;
			}
			int red = (other.colorValue >> 16 & 255) - (value >> 16 & 255);
			int green = (other.colorValue >> 8 & 255) - (value >> 8 & 255);
			int blue = (other.colorValue & 255) - (value & 255);
			if (red * red + green * green + blue * blue < distance) {
				distance = red * red + green * green + blue * blue;
				closest = other;
			}
		}
		palette.put(name, closest); // Another mod has used all of them
	}

	private static int getFreeIndex() {
		int index = 1;
		while (MapColor.mapColorArray[index] != null) {
			index++;
		}
		return index;
	}

	/** Metadata that is not in the file, such as the direction of a block, has the color of the metadata that the block drops */
	private static MapColor[] addSameDrops(Block block, MapColor[] exact) {
		MapColor[] colors = exact.clone();
		for (int meta = 0; meta < colors.length; meta++) {
			if (colors[meta] == null) {
				int dropped = block.damageDropped(meta);
				if (dropped >= 0 && dropped < exact.length) {
					colors[meta] = exact[dropped];
				}
			}
		}
		return colors;
	}

	/**
	 * @return The color of the block, the one that it had already if it is from another mod
	 */
	public static MapColor get(Block block, int meta) {
		MapColor[] colors = COLORS.get(block);
		MapColor color = colors == null ? null : colors[meta & 15];
		return color == null ? block.getMapColor(meta) : color;
	}

	/**
	 * The height map of 1.7.10 doesn't know about blocks that let all light through, only the first of them would be on a map.
	 *
	 * @param height The height of the light in this column
	 * @return The height of the highest block, or the given height if there is no block above it
	 */
	public static int getSurface(Chunk chunk, int x, int z, int height) {
		ExtendedBlockStorage[] sections = chunk.getBlockStorageArray();
		for (int i = sections.length - 1; i >= 0 && i >= height >> 4; i--) {
			ExtendedBlockStorage section = sections[i];
			if (section == null || section.isEmpty()) {
				continue;
			}
			int bottom = section.getYLocation();
			for (int y = Math.min(15, 255 - bottom); y >= 0 && bottom + y > height; y--) {
				if (section.getBlockByExtId(x, y, z).getMaterial() != Material.air) {
					return bottom + y;
				}
			}
		}
		return height;
	}
}
