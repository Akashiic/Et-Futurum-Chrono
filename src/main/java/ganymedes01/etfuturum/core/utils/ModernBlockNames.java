package ganymedes01.etfuturum.core.utils;

import net.minecraft.block.Block;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Finds the blocks that newer versions have under names of their own and that are only metadata here, like granite or red wool.
 */
public final class ModernBlockNames {

	/** For the models of the items of blocks, so it has the names of all of them */
	private static final String FILE = "/assets/etfuturum/modern_item_models.txt";

	private static Map<String, String> blocks;

	private ModernBlockNames() {
	}

	/**
	 * @param name Without the "minecraft:" at the beginning
	 * @return The block and its metadata, null if there is no such name or the block is turned off
	 */
	public static Pair<Block, Integer> find(String name) {
		if (blocks == null) {
			blocks = read();
		}
		String value = blocks.get(name);
		if (value == null) {
			return null;
		}
		int space = value.indexOf(' ');
		String id = value.substring(0, space);
		return Block.blockRegistry.containsKey(id) ? ImmutablePair.of((Block) Block.blockRegistry.getObject(id), Integer.parseInt(value.substring(space + 1))) : null;
	}

	private static Map<String, String> read() {
		Map<String, String> names = new HashMap<>();
		try (InputStream stream = ModernBlockNames.class.getResourceAsStream(FILE);
				BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				int equals = line.indexOf(" = ");
				if (equals >= 0 && line.substring(0, equals).matches("[^#\\s]+:\\S+ \\d+")) {
					names.putIfAbsent(line.substring(equals + 3).trim(), line.substring(0, equals));
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read " + FILE + ": " + e);
		}
		return names;
	}
}
