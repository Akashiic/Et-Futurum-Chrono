package ganymedes01.etfuturum.client;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import ganymedes01.etfuturum.client.sound.ModernSoundEvents;
import ganymedes01.etfuturum.compat.netherlicious.NetherliciousMigration;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Changes and adds sound events depending on the config. The files are downloaded, see {@link ModernSoundEvents}.
 */
public class DynamicSoundsResourcePack implements IResourcePack {

	/**
	 * Caves had 13 sounds in 1.7.10.
	 */
	public static final int FIRST_NEW_CAVE_SOUND = 14;
	public static final int LAST_NEW_CAVE_SOUND = 23;

	/**
	 * The contents of sounds.json for each domain that has something in it.
	 */
	private final Map<String, JsonObject> sounds = new HashMap<>();

	private DynamicSoundsResourcePack() {
		if (ConfigSounds.caveAmbience) {
			JsonArray caveSounds = new JsonArray();
			for (int i = FIRST_NEW_CAVE_SOUND; i <= LAST_NEW_CAVE_SOUND; i++) {
				caveSounds.add(new JsonPrimitive(Reference.MCAssetVer + ":ambient/cave/cave" + i));
			}
			JsonObject cave = new JsonObject();
			cave.add("sounds", caveSounds);
			getSounds("minecraft").add("ambient.cave.cave", cave);
		}
		if (ConfigSounds.modernVanillaSounds) {
			addAll("minecraft", ModernSoundEvents.REPLACEMENTS);
		}
		if (ConfigSounds.modernMusic) {
			addAll("minecraft", ModernSoundEvents.MUSIC);
		}
		if (ConfigSounds.biomeMusic) {
			addAll(Reference.MOD_ID, ModernSoundEvents.BIOME_MUSIC);
		}
		if (NetherliciousMigration.isActive()) {
			addAll(Reference.MOD_ID, ModernSoundEvents.NETHERLICIOUS_RECORDS);
		}
		if (!ModernSoundEvents.getRegisteredNestedEvents().isEmpty()) {
			addAll(Reference.MCAssetVer, ModernSoundEvents.getRegisteredNestedEvents());
		}
	}

	private JsonObject getSounds(String domain) {
		return sounds.computeIfAbsent(domain, k -> new JsonObject());
	}

	private void addAll(String domain, String file) {
		JsonObject target = getSounds(domain);
		for (Map.Entry<String, JsonElement> event : ModernSoundEvents.readSounds(file).entrySet()) {
			target.add(event.getKey(), event.getValue());
		}
	}

	private void addAll(String domain, Map<String, JsonElement> events) {
		JsonObject target = getSounds(domain);
		for (Map.Entry<String, JsonElement> event : events.entrySet()) {
			target.add(event.getKey(), event.getValue());
		}
	}

	@Override
	public Set<String> getResourceDomains() {
		return ImmutableSet.copyOf(sounds.keySet());
	}

	@Override
	public IMetadataSection getPackMetadata(IMetadataSerializer p_135058_1_, String p_135058_2_) {
		return null;
	}

	@Override
	public BufferedImage getPackImage() {
		return null;
	}

	@Override
	public String getPackName() {
		return "Et Futurum Requiem dynamic sounds.json";
	}

	@Override
	public InputStream getInputStream(ResourceLocation resLoc) throws IOException {
		if (!resourceExists(resLoc)) {
			throw new FileNotFoundException(resLoc.toString());
		}
		return new ByteArrayInputStream(sounds.get(resLoc.getResourceDomain()).toString().getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public boolean resourceExists(ResourceLocation resLoc) {
		return resLoc.getResourcePath().equals("sounds.json") && sounds.containsKey(resLoc.getResourceDomain());
	}

	@SuppressWarnings("unchecked")
	public static void inject() {
		DynamicSoundsResourcePack dynamicResourcePack = new DynamicSoundsResourcePack();
		if (dynamicResourcePack.sounds.isEmpty()) {
			return;
		}
		Minecraft.getMinecraft().defaultResourcePacks.add(dynamicResourcePack);
		IResourceManager resMan = Minecraft.getMinecraft().getResourceManager();
		if (resMan instanceof SimpleReloadableResourceManager) {
			((SimpleReloadableResourceManager) resMan).reloadResourcePack(dynamicResourcePack);
		}
	}
}
