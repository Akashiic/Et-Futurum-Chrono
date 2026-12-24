package ganymedes01.etfuturum.client;

import com.google.common.collect.ImmutableSet;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Takes textures from a newer Minecraft version, for two uses: to replace the old block and item textures, as listed in
 * assets/etfuturum/modern_block_textures.txt and modern_item_textures.txt, and for the blocks that were added by that version, as listed in
 * assets/etfuturum/new_block_textures.txt.
 *
 * <p>The new textures are not in the mod: AssetDirector downloads the game jar from Mojang, and they are read from it. To get them from
 * somewhere else, only {@link #openModern(String)} has to change. While they are not available (such as when the first launch is offline)
 * this pack is empty, so the old textures are used.
 *
 * <p>This is one of the default resource packs, so the resource packs chosen by the player go over it.
 */
public class ModernBlockTexturesResourcePack implements IResourcePack {

	private static final String VANILLA_OVERRIDES_FILE = "/assets/etfuturum/modern_block_textures.txt";
	private static final String ITEM_OVERRIDES_FILE = "/assets/etfuturum/modern_item_textures.txt";
	private static final String NEW_BLOCKS_FILE = "/assets/etfuturum/new_block_textures.txt";
	private static final String MOBS_FILE = "/assets/etfuturum/mob_textures.txt";
	private static final String TEXTURES_FOLDER = "textures/";
	// A texture must never have the same path in both versions. AssetDirector looks for the path it is given in the other packs as well, this
	// one included.
	private static final String VANILLA_FOLDER = "blocks/";
	private static final String MODERN_FOLDER = "block/";
	private static final String VANILLA_ITEM_FOLDER = "items/";
	private static final String MODERN_ITEM_FOLDER = "item/";
	private static final String TEXTURE_SUFFIX = ".png";
	private static final String ANIMATION_SUFFIX = ".png.mcmeta";

	/** For the textures joined from many, which have no .mcmeta. It makes the game play all of their frames. */
	private static final byte[] JOINED_FRAMES_ANIMATION = "{\"animation\": {}}".getBytes(StandardCharsets.UTF_8);

	private final Map<String, List<Layer>> overrides;

	private ModernBlockTexturesResourcePack(Map<String, List<Layer>> overrides) {
		this.overrides = overrides;
	}

	@Override
	public Set<String> getResourceDomains() {
		return ImmutableSet.of("minecraft");
	}

	@Override
	public boolean resourceExists(ResourceLocation resLoc) {
		List<Layer> layers = getLayers(resLoc);
		if (layers == null) {
			return false;
		}
		if (resLoc.getResourcePath().endsWith(ANIMATION_SUFFIX)) {
			Layer layer = layers.get(0);
			return layer.frames > 0 ? modernExists(layer.getFrame(0) + TEXTURE_SUFFIX)
					: layer.has("animated") && modernExists(layer.texture + ANIMATION_SUFFIX);
		}
		for (Layer layer : layers) {
			if (!modernExists((layer.frames > 0 ? layer.getFrame(0) : layer.texture) + TEXTURE_SUFFIX)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public InputStream getInputStream(ResourceLocation resLoc) throws IOException {
		List<Layer> layers = getLayers(resLoc);
		if (layers == null) {
			throw new FileNotFoundException(resLoc.toString());
		}
		if (resLoc.getResourcePath().endsWith(ANIMATION_SUFFIX)) {
			Layer layer = layers.get(0);
			return layer.frames > 0 ? new ByteArrayInputStream(JOINED_FRAMES_ANIMATION) : openModern(layer.texture + ANIMATION_SUFFIX);
		}
		return new ByteArrayInputStream(createTexture(resLoc, layers));
	}

	private List<Layer> getLayers(ResourceLocation resLoc) {
		String path = resLoc.getResourcePath();
		if (!resLoc.getResourceDomain().equals("minecraft") || !path.startsWith(TEXTURES_FOLDER)) {
			return null;
		}
		String suffix = path.endsWith(ANIMATION_SUFFIX) ? ANIMATION_SUFFIX : TEXTURE_SUFFIX;
		return path.endsWith(suffix) ? overrides.get(path.substring(TEXTURES_FOLDER.length(), path.length() - suffix.length())) : null;
	}

	private static byte[] createTexture(ResourceLocation resLoc, List<Layer> layers) throws IOException {
		BufferedImage result = null;
		for (Layer layer : layers) {
			BufferedImage image;
			if (layer.frames > 0) {
				image = joinFrames(layer);
			} else {
				byte[] data = readModern(layer.texture);
				if (layers.size() == 1 && !layer.changesImage() && !ModernTextureImage.isGrayscale(data)) {
					return data;
				}
				image = ModernTextureImage.read(data);
			}
			image = adapt(resLoc, layer, image);
			if (result == null) {
				result = image;
			} else {
				ModernTextureImage.drawOver(result, image);
			}
		}
		return ModernTextureImage.write(result);
	}

	private static byte[] readModern(String texture) throws IOException {
		try (InputStream stream = openModern(texture + TEXTURE_SUFFIX)) {
			return IOUtils.toByteArray(stream);
		}
	}

	private static BufferedImage joinFrames(Layer layer) throws IOException {
		List<BufferedImage> frames = new ArrayList<>();
		for (int i = 0; i < layer.frames; i++) {
			frames.add(ModernTextureImage.read(readModern(layer.getFrame(i))));
		}
		return ModernTextureImage.joinVertically(frames);
	}

	private static BufferedImage adapt(ResourceLocation resLoc, Layer layer, BufferedImage image) throws IOException {
		for (String adaptation : layer.adaptations) {
			switch (adaptation) {
				case "animated":
					break;
				case "rotate_cw":
					image = ModernTextureImage.rotate(image, true);
					break;
				case "rotate_ccw":
					image = ModernTextureImage.rotate(image, false);
					break;
				case "fill_gaps":
					ModernTextureImage.fillGaps(image);
					break;
				case "sign_layout":
					image = ModernTextureImage.toOldSignLayout(image);
					break;
				case "vanilla_shape":
					ModernTextureImage.clearOutside(image, readVanilla(resLoc));
					break;
				default:
					if (adaptation.startsWith(Layer.TINT_PREFIX)) {
						ModernTextureImage.tint(image, layer.tint);
					}
			}
		}
		return image;
	}

	private static boolean modernExists(String name) {
		try (InputStream ignored = openModern(name)) {
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	/**
	 * Opens a texture, or its .mcmeta, of the newer version.
	 */
	private static InputStream openModern(String name) throws IOException {
		ResourceLocation resLoc = new ResourceLocation("minecraft_" + Reference.MODERN_TEXTURES_VERSION, TEXTURES_FOLDER + name);
		return Minecraft.getMinecraft().getResourceManager().getResource(resLoc).getInputStream();
	}

	private static BufferedImage readVanilla(ResourceLocation resLoc) throws IOException {
		try (InputStream stream = openVanilla(resLoc)) {
			return ModernTextureImage.read(IOUtils.toByteArray(stream));
		}
	}

	/**
	 * Opens a resource of 1.7.10 itself, even if a resource pack replaces it.
	 */
	static InputStream openVanilla(ResourceLocation resLoc) throws IOException {
		for (Object pack : Minecraft.getMinecraft().defaultResourcePacks) {
			if (pack instanceof DefaultResourcePack) {
				return ((DefaultResourcePack) pack).getInputStream(resLoc);
			}
		}
		throw new FileNotFoundException(resLoc.toString());
	}

	private static String withFolder(String name, String defaultFolder) {
		return name.contains("/") ? name : defaultFolder + name;
	}

	private static void readOverrides(String file, String oldFolder, String modernFolder, Map<String, List<Layer>> overrides) throws IOException {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(
				ModernBlockTexturesResourcePack.class.getResourceAsStream(file), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] nameAndLayers = line.split("\\s*=\\s*", 2);
				List<Layer> layers = new ArrayList<>();
				for (String layer : nameAndLayers[1].split("\\s*\\+\\s*")) {
					layers.add(new Layer(layer.split("\\s+"), modernFolder));
				}
				overrides.put(withFolder(nameAndLayers[0], oldFolder), layers);
			}
		}
	}

	@Override
	public IMetadataSection getPackMetadata(IMetadataSerializer serializer, String section) {
		return null;
	}

	@Override
	public BufferedImage getPackImage() {
		return null;
	}

	@Override
	public String getPackName() {
		return "Et Futurum Requiem textures from Minecraft " + Reference.MODERN_TEXTURES_VERSION;
	}

	@SuppressWarnings("unchecked")
	public static void inject() {
		//Maces need the particles of wind
		boolean needsMobTextures = ConfigEntities.needsModernTextures || ConfigBlocksItems.enableMace;
		if (ConfigFunctions.enableNewTextures || ConfigBlocksItems.needsModernTextures || needsMobTextures) {
			Map<String, List<Layer>> overrides = new HashMap<>();
			try {
				if (ConfigFunctions.enableNewTextures) {
					readOverrides(VANILLA_OVERRIDES_FILE, VANILLA_FOLDER, MODERN_FOLDER, overrides);
					readOverrides(ITEM_OVERRIDES_FILE, VANILLA_ITEM_FOLDER, MODERN_ITEM_FOLDER, overrides);
				}
				if (ConfigBlocksItems.needsModernTextures) {
					readOverrides(NEW_BLOCKS_FILE, VANILLA_FOLDER, MODERN_FOLDER, overrides);
				}
				if (needsMobTextures) {
					readOverrides(MOBS_FILE, VANILLA_ITEM_FOLDER, MODERN_ITEM_FOLDER, overrides);
				}
			} catch (IOException e) {
				Logger.error("Could not read the lists of textures, the old ones will be used and the new blocks will have none: " + e);
				return;
			}
			IResourcePack resourcePack = new ModernBlockTexturesResourcePack(overrides);
			Minecraft.getMinecraft().defaultResourcePacks.add(resourcePack);
			IResourceManager resMan = Minecraft.getMinecraft().getResourceManager();
			if (resMan instanceof SimpleReloadableResourceManager) {
				((SimpleReloadableResourceManager) resMan).reloadResourcePack(resourcePack);
			}
		}
	}

	private static class Layer {

		private static final String TINT_PREFIX = "tint=";
		private static final String FRAMES_PREFIX = "frames=";

		final String texture;
		final List<String> adaptations;
		final int tint;
		/** Amount of textures to join, or 0 if this is only one texture. */
		final int frames;

		Layer(String[] words, String defaultFolder) {
			texture = withFolder(words[0], defaultFolder);
			adaptations = Arrays.asList(words).subList(1, words.length);
			int tint = 0xFFFFFF;
			int frames = 0;
			for (String adaptation : adaptations) {
				if (adaptation.startsWith(TINT_PREFIX)) {
					tint = Integer.parseInt(adaptation.substring(TINT_PREFIX.length()), 16);
				} else if (adaptation.startsWith(FRAMES_PREFIX)) {
					frames = Integer.parseInt(adaptation.substring(FRAMES_PREFIX.length()));
				} else if (!KNOWN_ADAPTATIONS.contains(adaptation)) {
					throw new IllegalArgumentException("Unknown texture adaptation: " + adaptation);
				}
			}
			this.tint = tint;
			this.frames = frames;
		}

		String getFrame(int index) {
			return texture + (index < 10 ? "0" : "") + index;
		}

		boolean has(String adaptation) {
			return adaptations.contains(adaptation);
		}

		boolean changesImage() {
			return adaptations.size() > (has("animated") ? 1 : 0);
		}
	}

	private static final Set<String> KNOWN_ADAPTATIONS = ImmutableSet.of("animated", "rotate_cw", "rotate_ccw", "fill_gaps", "sign_layout", "vanilla_shape");
}
