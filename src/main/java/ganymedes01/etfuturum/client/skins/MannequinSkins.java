package ganymedes01.etfuturum.client.skins;

import com.google.common.collect.Iterables;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.api.client.ISkinDownloadCallback;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.entities.MannequinProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.codec.binary.Base64;

import javax.annotation.Nullable;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the skins of mannequins. It never waits: until a skin is there, and if there is none, the player looks like one of the default ones.
 */
@SideOnly(Side.CLIENT)
public final class MannequinSkins {

	private static final String[] DEFAULT_NAMES = {"alex", "ari", "efe", "kai", "makena", "noor", "steve", "sunny", "zuri"};
	private static final Pattern DEFAULT_SKIN = Pattern.compile("(?:minecraft:)?entity/player/(slim|wide)/(" + String.join("|", DEFAULT_NAMES) + ")");
	/** The profiles come from commands and servers, so nothing else is downloaded. */
	private static final Pattern URL = Pattern.compile("https?://textures\\.minecraft\\.net/texture/[0-9a-fA-F]{16,128}");
	private static final int MAX_SKINS = 256;
	private static final int MAX_REQUESTS = 256;
	private static final UUID NOBODY = new UUID(0, 0);

	private static final Map<String, Skin> SKINS = new LinkedHashMap<String, Skin>(64, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Skin> eldest) {
			return size() > MAX_SKINS;
		}
	};
	private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(MAX_REQUESTS), task -> {
		Thread thread = new Thread(task, "Mannequin profile lookup");
		thread.setDaemon(true);
		return thread;
	});

	private static NewSkinManager skinManager;
	private static GameProfileRepository repository;

	static {
		WORKER.allowCoreThreadTimeOut(true);
	}

	private MannequinSkins() {
	}

	public static class Skin {

		private volatile ResourceLocation body;
		private volatile ResourceLocation cape;
		private volatile ResourceLocation elytra;
		private volatile boolean slim;

		public ResourceLocation getBody() {
			return body;
		}

		@Nullable
		public ResourceLocation getCape() {
			return cape;
		}

		/**
		 * @return Null for the normal one
		 */
		@Nullable
		public ResourceLocation getElytra() {
			return elytra;
		}

		public boolean isSlim() {
			return slim;
		}
	}

	/**
	 * @param json See {@link MannequinProfile#toJson}
	 */
	public static Skin get(String json) {
		Skin skin = SKINS.get(json);
		if (skin == null) {
			skin = create(MannequinProfile.fromJson(json));
			SKINS.put(json, skin);
		}
		return skin;
	}

	private static Skin create(MannequinProfile profile) {
		Skin skin = new Skin();
		String name = profile.getName();
		UUID id = profile.getId();
		UUID look = id != null ? id : name != null ? UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)) : NOBODY;
		int index = Math.floorMod(look.hashCode(), DEFAULT_NAMES.length * 2);
		skin.slim = index < DEFAULT_NAMES.length;
		skin.body = getTexture("entity/player/" + (skin.slim ? "slim/" : "wide/") + DEFAULT_NAMES[index % DEFAULT_NAMES.length]);
		apply(profile, skin);

		if (profile.getTextures() != null) {
			load(profile, skin, profile.getTextures());
		} else if (name == null != (id == null)) {
			//Like in newer versions, a profile that has both is complete, even without a skin
			try {
				WORKER.execute(() -> find(profile, skin));
			} catch (RejectedExecutionException e) {
				Logger.warn("Too many mannequins with different profiles, some will not get their skin");
			}
		}
		return skin;
	}

	/**
	 * What the profile says itself is more important than what the player has.
	 */
	private static void apply(MannequinProfile profile, Skin skin) {
		if (profile.getBody() != null) {
			skin.body = getTexture(profile.getBody());
		}
		if (profile.getCape() != null) {
			skin.cape = getTexture(profile.getCape());
		}
		if (profile.getElytra() != null) {
			skin.elytra = getTexture(profile.getElytra());
		}
		if (profile.isSlim() != null) {
			skin.slim = profile.isSlim();
		}
	}

	private static ResourceLocation getTexture(String name) {
		Matcher defaultSkin = DEFAULT_SKIN.matcher(name);
		if (defaultSkin.matches()) {
			//Only these are downloaded, see mob_textures.txt
			return new ResourceLocation("textures/entity/mannequin_" + defaultSkin.group(1) + "_" + defaultSkin.group(2) + ".png");
		}
		int colon = name.indexOf(':');
		return new ResourceLocation(colon < 0 ? "minecraft" : name.substring(0, colon), "textures/" + name.substring(colon + 1) + ".png");
	}

	private static void find(MannequinProfile profile, Skin skin) {
		try {
			UUID id = profile.getId() != null ? profile.getId() : findId(profile.getName());
			if (id == null) {
				return;
			}
			GameProfile player = Minecraft.getMinecraft().func_152347_ac/*getSessionService*/().fillProfileProperties(new GameProfile(id, profile.getName()), true);
			Property textures = Iterables.getFirst(player.getProperties().get("textures"), null);
			if (textures != null) {
				Minecraft.getMinecraft().func_152344_a/*addScheduledTask*/(() -> load(profile, skin, textures.getValue()));
			}
		} catch (RuntimeException e) {
			Logger.warn("Can't find the skin of a mannequin: " + e);
		}
	}

	@Nullable
	private static UUID findId(String name) {
		if (repository == null) {
			repository = new YggdrasilAuthenticationService(Minecraft.getMinecraft().getProxy(), UUID.randomUUID().toString()).createProfileRepository();
		}
		UUID[] result = new UUID[1];
		repository.findProfilesByNames(new String[]{name}, Agent.MINECRAFT, new ProfileLookupCallback() {
			@Override
			public void onProfileLookupSucceeded(GameProfile profile) {
				result[0] = profile.getId();
			}

			@Override
			public void onProfileLookupFailed(GameProfile profile, Exception exception) {
			}
		});
		return result[0];
	}

	private static void load(MannequinProfile profile, Skin skin, String textures) {
		JsonObject all;
		try {
			all = new JsonParser().parse(new String(Base64.decodeBase64(textures), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures");
		} catch (RuntimeException e) { //There are different ones for text that is not JSON and for JSON with something else in it
			return;
		}
		if (all == null) {
			return;
		}
		String body = getUrl(all, "SKIN");
		String cape = getUrl(all, "CAPE");
		if (body != null && profile.getBody() == null) {
			boolean isSlim = isSlim(all.getAsJsonObject("SKIN"));
			download(body, Type.SKIN, location -> {
				skin.body = location;
				skin.slim = profile.isSlim() == null ? isSlim : profile.isSlim();
			});
		}
		if (cape != null && profile.getCape() == null) {
			download(cape, Type.CAPE, location -> skin.cape = location);
		}
	}

	@Nullable
	private static String getUrl(JsonObject textures, String type) {
		JsonElement texture = textures.get(type);
		JsonElement url = texture != null && texture.isJsonObject() ? texture.getAsJsonObject().get("url") : null;
		return url != null && url.isJsonPrimitive() && URL.matcher(url.getAsString()).matches() ? url.getAsString() : null;
	}

	private static boolean isSlim(JsonObject texture) {
		JsonElement metadata = texture.get("metadata");
		JsonElement model = metadata != null && metadata.isJsonObject() ? metadata.getAsJsonObject().get("model") : null;
		return model != null && model.isJsonPrimitive() && model.getAsString().equals("slim");
	}

	private interface Receiver {

		void receive(ResourceLocation location);
	}

	private static void download(String url, Type type, Receiver receiver) {
		Minecraft mc = Minecraft.getMinecraft();
		if (skinManager == null) {
			skinManager = new NewSkinManager(mc.func_152342_ad/*getSkinManager*/(), mc.renderEngine, new File(mc.fileAssets, "skins"), mc.func_152347_ac/*getSessionService*/());
		}
		skinManager.func_152789_a/*loadSkin*/(new MinecraftProfileTexture(url, null), type, (ISkinDownloadCallback) (loadedType, location) -> receiver.receive(location));
	}
}
