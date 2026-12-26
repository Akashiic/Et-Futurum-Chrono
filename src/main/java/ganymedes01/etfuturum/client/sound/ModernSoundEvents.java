package ganymedes01.etfuturum.client.sound;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ganymedes01.etfuturum.lib.Reference;
import makamys.mclib.ext.assetdirector.ADConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Every sound event of {@link Reference#MODERN_TEXTURES_VERSION}, with the category it belongs to and how far away it can be heard.
 * The list is in {@code assets/etfuturum/modern_sound_events.txt}. Events that are not registered from here are not downloaded, and are silent.
 */
public class ModernSoundEvents {

	/**
	 * Sounds that replace the ones of vanilla events.
	 */
	public static final String REPLACEMENTS = "modern_sound_replacements.json";
	/**
	 * The new music of the vanilla music events.
	 */
	public static final String MUSIC = "modern_music.json";
	/**
	 * The music of each biome, registered under the etfuturum domain.
	 */
	public static final String BIOME_MUSIC = "modern_biome_music.json";
	/**
	 * The music of the records of Netherlicious, registered under the etfuturum domain. It is the music of the game, these just never were records in it.
	 */
	public static final String NETHERLICIOUS_RECORDS = "netherlicious_records.json";

	/**
	 * Events that play other events. AssetDirector can't register them, so here they have the files of the ones they play.
	 */
	public static final String NESTED = "modern_nested_sounds.json";

	private static final String ASSETS = "/assets/etfuturum/";
	private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();
	private static final Map<String, Float> ATTENUATIONS = new HashMap<>();
	private static final Map<String, String> SUBTITLES = new HashMap<>();
	private static final Map<String, JsonElement> NESTED_EVENTS = new HashMap<>();
	private static final Map<String, JsonElement> REGISTERED_NESTED_EVENTS = new HashMap<>();

	static {
		try (BufferedReader reader = new BufferedReader(open("modern_sound_events.txt"))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] event = line.split("[=,]");
				CATEGORIES.put(event[0], event[1]);
				if (event.length > 2 && !event[2].isEmpty()) {
					ATTENUATIONS.put(Reference.MCAssetVer + ":" + event[0], Float.valueOf(event[2]));
				}
				if (event.length > 3) {
					SUBTITLES.put(event[0], event[3]);
				}
			}
		} catch (IOException e) {
			throw new RuntimeException("Could not read the list of modern sound events", e);
		}
		for (Map.Entry<String, JsonElement> event : readSounds(NESTED).entrySet()) {
			NESTED_EVENTS.put(event.getKey(), event.getValue());
		}
	}

	private static InputStreamReader open(String file) throws IOException {
		InputStream stream = ModernSoundEvents.class.getResourceAsStream(ASSETS + file);
		if (stream == null) {
			throw new IOException("Missing " + ASSETS + file);
		}
		return new InputStreamReader(stream, StandardCharsets.UTF_8);
	}

	public static Collection<String> getAll() {
		return CATEGORIES.keySet();
	}

	public static boolean exists(String event) {
		return CATEGORIES.containsKey(event);
	}

	/**
	 * @return the distance in blocks at which each event stops being heard, for the ones where it isn't the usual 16. The keys include the domain.
	 */
	public static Map<String, Float> getAttenuations() {
		return ImmutableMap.copyOf(ATTENUATIONS);
	}

	/**
	 * @return the key of the subtitle of an event, without {@code subtitles.}, or null for the ones that don't show any.
	 */
	public static String getSubtitle(String event) {
		return SUBTITLES.get(event);
	}

	/**
	 * Reads one of the {@code sounds.json} parts of this mod.
	 */
	public static JsonObject readSounds(String file) {
		try (InputStreamReader reader = open(file)) {
			return new JsonParser().parse(reader).getAsJsonObject();
		} catch (IOException e) {
			throw new RuntimeException("Could not read " + file, e);
		}
	}

	/**
	 * @return the contents of the events of {@link #NESTED} that got registered
	 */
	public static Map<String, JsonElement> getRegisteredNestedEvents() {
		return REGISTERED_NESTED_EVENTS;
	}

	/**
	 * Has the same event only once, even if it is registered for more than one reason.
	 */
	public static class Config extends ADConfig {

		private final Set<String> registered = new HashSet<>();

		@Override
		public void addSoundEvent(String version, String event, String category) {
			if (!registered.add(version + ":" + event)) {
				return;
			}
			JsonElement nested = version.equals(Reference.MODERN_TEXTURES_VERSION) ? NESTED_EVENTS.get(event) : null;
			if (nested != null) {
				REGISTERED_NESTED_EVENTS.put(event, nested);
				addFiles(nested);
			} else {
				super.addSoundEvent(version, event, category);
			}
		}

		/**
		 * Registers events of the modern version, with their own category.
		 */
		public void addModernSoundEvents(String... events) {
			for (String event : events) {
				String category = CATEGORIES.get(event);
				if (category == null) {
					throw new IllegalArgumentException("There is no sound event named " + event + " in " + Reference.MCAssetVer);
				}
				addSoundEvent(Reference.MODERN_TEXTURES_VERSION, event, category);
			}
		}

		/**
		 * Registers the sound files that one of the {@code sounds.json} parts of this mod takes from the modern version.
		 */
		public void addFilesOf(String soundsFile) {
			for (Map.Entry<String, JsonElement> event : readSounds(soundsFile).entrySet()) {
				addFiles(event.getValue());
			}
		}

		private void addFiles(JsonElement event) {
			String domain = Reference.MCAssetVer + ":";
			for (JsonElement sound : event.getAsJsonObject().getAsJsonArray("sounds")) {
				String name = sound.getAsJsonObject().get("name").getAsString();
				if (name.startsWith(domain)) {
					addObject(Reference.MODERN_TEXTURES_VERSION, "minecraft/sounds/" + name.substring(domain.length()) + ".ogg");
				}
			}
		}
	}
}
