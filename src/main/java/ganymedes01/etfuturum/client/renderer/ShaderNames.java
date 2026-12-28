package ganymedes01.etfuturum.client.renderer;

import com.github.bsideup.jabel.Desugar;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Shader packs list the blocks, items and entities that glow, wave or reflect by their IDs. Those of this mod have other IDs, so they get the ones that
 * the pack has for the same things of newer versions. Packs can have different lists for old and new versions, ours are taken from the new ones.
 */
public final class ShaderNames {

	private static final String LIST = "/assets/etfuturum/shader_names.txt";
	private static final String NAMESPACE = Reference.MOD_ID + ":";
	private static final String VERSION_DEFINE = "MC_VERSION";
	/** 26.4.1, in the way that shader packs write it. */
	private static final String MODERN_VERSION = "260401";
	private static final int METADATA_COUNT = 16;

	/** By their new name, with the properties of each one. */
	private static final ListMultimap<String, Entry> ENTRIES = ArrayListMultimap.create();

	private enum Kind {
		BLOCK, ITEM, ENTITY
	}

	@Desugar
	private record Entry(Set<String> properties, List<String> names) {
	}

	static {
		readList();
	}

	private ShaderNames() {
	}

	private static void readList() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(ShaderNames.class.getResourceAsStream(LIST), StandardCharsets.UTF_8))) {
			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				int separator = line.indexOf(" =");
				if (line.startsWith("#") || separator < 0) {
					continue;
				}
				String[] key = line.substring(0, separator).split(":");
				String names = line.substring(separator + 2).trim();
				ENTRIES.put(key[0], new Entry(getProperties(key), names.isEmpty() ? Collections.emptyList() : Arrays.asList(names.split(" "))));
			}
		} catch (IOException e) {
			Logger.error("Could not read " + LIST + ": " + e);
		}
	}

	private static Set<String> getProperties(String[] parts) {
		return Arrays.stream(parts).filter(part -> part.contains("=")).collect(Collectors.toSet());
	}

	/**
	 * @param names   What the pack has in the file, for the version that Angelica chose
	 * @param options The options of the pack
	 * @param defines The names and the values of the preprocessor
	 */
	public static void addTo(Properties names, Path directory, String file, Object options, Iterable<?> defines) {
		Kind kind = switch (file) {
			case "block.properties" -> Kind.BLOCK;
			case "item.properties" -> Kind.ITEM;
			case "entity.properties" -> Kind.ENTITY;
			default -> null;
		};
		if (kind == null) {
			return;
		}
		try {
			String prefix = file.substring(0, file.indexOf('.') + 1);
			Properties modernNames = loadModern(directory, file, options, defines);
			for (String key : modernNames.stringPropertyNames()) {
				if (!key.startsWith(prefix)) {
					continue;
				}
				String added = Arrays.stream(modernNames.getProperty(key).trim().split("\\s+")).flatMap(name -> getNames(name, kind).stream()).distinct().collect(Collectors.joining(" "));
				if (!added.isEmpty()) {
					names.setProperty(key, (names.getProperty(key, "") + " " + added).trim());
				}
			}
		} catch (ReflectiveOperationException | IOException | LinkageError e) {
			Logger.warn("Could not add the names of " + file + " to the shader pack: " + e);
		}
	}

	private static Properties loadModern(Path directory, String file, Object options, Iterable<?> defines) throws ReflectiveOperationException, IOException {
		Class<?> idMap = Class.forName("net.coderbot.iris.shaderpack.IdMap");
		Method read = idMap.getDeclaredMethod("readProperties", Path.class, String.class);
		read.setAccessible(true);
		Class<?> pair = Class.forName("net.coderbot.iris.shaderpack.StringPair");
		List<Object> modernDefines = new ArrayList<>();
		for (Object define : defines) {
			if (!VERSION_DEFINE.equals(pair.getMethod("getKey").invoke(define))) {
				modernDefines.add(define);
			}
		}
		modernDefines.add(pair.getConstructor(String.class, String.class).newInstance(VERSION_DEFINE, MODERN_VERSION));
		Method preprocess = Class.forName("net.coderbot.iris.shaderpack.preprocessor.PropertiesPreprocessor")
				.getMethod("preprocessSource", String.class, options.getClass(), Iterable.class);
		Properties properties = new Properties();
		properties.load(new StringReader((String) preprocess.invoke(null, read.invoke(null, directory, file), options, modernDefines)));
		return properties;
	}

	/**
	 * @param modernName As in the pack, for example <code>minecraft:candle:lit=true</code>
	 */
	private static List<String> getNames(String modernName, Kind kind) {
		String[] parts = modernName.split(":");
		int start = parts.length > 1 && !parts[1].contains("=") && !Character.isDigit(parts[1].charAt(0)) ? 1 : 0;
		if (start > 0 && !parts[0].equals("minecraft")) {
			return Collections.emptyList();
		}
		String name = parts[start];
		if (kind == Kind.ENTITY) {
			String entityName = Reference.MOD_ID + "." + name;
			return EntityList.stringToClassMapping.containsKey(entityName) ? Collections.singletonList(entityName) : Collections.emptyList();
		}
		Set<String> properties = getProperties(parts);
		if (properties.contains("waterlogged=true")) {
			return Collections.emptyList();
		}
		Entry entry = findEntry(name, properties);
		if (entry == null) {
			return exists(name, kind) ? Collections.singletonList(NAMESPACE + name) : Collections.emptyList();
		}
		List<String> names = new ArrayList<>();
		for (String ours : entry.names()) {
			addName(names, ours, kind);
		}
		return names;
	}

	private static Entry findEntry(String name, Set<String> properties) {
		Entry best = null;
		for (Entry entry : ENTRIES.get(name)) {
			if (properties.containsAll(entry.properties()) && (best == null || entry.properties().size() > best.properties().size())) {
				best = entry;
			}
		}
		return best;
	}

	private static void addName(List<String> names, String ours, Kind kind) {
		int end = Math.max(ours.indexOf('/'), ours.indexOf(':'));
		String name = end < 0 ? ours : ours.substring(0, end);
		if (!exists(name, kind)) {
			return;
		}
		if (end < 0 || kind == Kind.ITEM) {
			names.add(NAMESPACE + ours.replace('/', ':'));
		} else if (ours.charAt(end) == ':') {
			names.add(NAMESPACE + ours);
		} else {
			Block block = GameRegistry.findBlock(Reference.MOD_ID, name);
			int damage = Integer.parseInt(ours.substring(end + 1));
			String metadata = IntStream.range(0, METADATA_COUNT).filter(meta -> block.damageDropped(meta) == damage).mapToObj(String::valueOf).collect(Collectors.joining(","));
			if (!metadata.isEmpty()) {
				names.add(NAMESPACE + name + ":" + metadata);
			}
		}
	}

	private static boolean exists(String name, Kind kind) {
		return kind == Kind.BLOCK ? GameRegistry.findBlock(Reference.MOD_ID, name) != null : GameRegistry.findItem(Reference.MOD_ID, name) != null;
	}
}
