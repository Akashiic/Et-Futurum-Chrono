package ganymedes01.etfuturum.client.subtitle;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import ganymedes01.etfuturum.client.sound.ModernSoundEvents;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import makamys.mclib.ext.assetdirector.ADConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The texts of the subtitles of the sounds that come from {@link Reference#MODERN_TEXTURES_VERSION}. They are read from the language files of that
 * version, so that every sound has one in the language of the player.
 */
public class ModernSubtitles {

	private static final String ENGLISH = "en_us";
	private static final String PREFIX = "subtitles.";

	private static String loadedLanguage;
	private static final Map<String, String> TEXTS = new HashMap<>();

	/**
	 * English is in the game jar. A language that is chosen later is downloaded the next time the game starts.
	 */
	public static void addFiles(ADConfig config) {
		config.addJar(Reference.MODERN_TEXTURES_VERSION);
		String language = getLanguage();
		if (!language.equals(ENGLISH)) {
			config.addObject(Reference.MODERN_TEXTURES_VERSION, "minecraft/lang/" + language + ".json");
		}
	}

	/**
	 * @param event the name of the event, without its domain
	 * @return null if the sound doesn't have a subtitle, or if the texts could not be downloaded
	 */
	public static String getText(String event) {
		String key = ModernSoundEvents.getSubtitle(event);
		if (key == null) {
			return null;
		}
		String language = getLanguage();
		if (!language.equals(loadedLanguage)) {
			loadedLanguage = language;
			TEXTS.clear();
			load(ENGLISH);
			if (!language.equals(ENGLISH)) {
				load(language);
			}
		}
		return TEXTS.get(key);
	}

	private static String getLanguage() {
		return Minecraft.getMinecraft().gameSettings.language.toLowerCase(Locale.ROOT);
	}

	private static void load(String language) {
		ResourceLocation file = new ResourceLocation(Reference.MCAssetVer, "lang/" + language + ".json");
		try (InputStreamReader reader = new InputStreamReader(
				Minecraft.getMinecraft().getResourceManager().getResource(file).getInputStream(), StandardCharsets.UTF_8)) {
			JsonObject texts = new JsonParser().parse(reader).getAsJsonObject();
			for (Map.Entry<String, JsonElement> text : texts.entrySet()) {
				if (text.getKey().startsWith(PREFIX)) {
					TEXTS.put(text.getKey().substring(PREFIX.length()), text.getValue().getAsString());
				}
			}
		} catch (IOException | JsonParseException e) {
			Logger.warn("Could not read the subtitles of " + file);
		}
	}
}
