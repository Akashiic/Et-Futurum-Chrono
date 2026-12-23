package ganymedes01.etfuturum.client;

import com.google.common.collect.ImmutableSet;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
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
 * Takes textures from a newer Minecraft version, for two uses: to replace the vanilla block textures, as listed in
 * assets/etfuturum/modern_block_textures.txt, and for the blocks that were added by that version, as listed in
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
	private static final String NEW_BLOCKS_FILE = "/assets/etfuturum/new_block_textures.txt";
	private static final String TEXTURES_FOLDER = "textures/";
	// A texture must never have the same path in both versions. AssetDirector looks for the path it is given in the other packs as well, this
	// one included.
	private static final String VANILLA_FOLDER = "blocks/";
	private static final String MODERN_FOLDER = "block/";
	private static final String TEXTURE_SUFFIX = ".png";
	private static final String ANIMATION_SUFFIX = ".png.mcmeta";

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
			return layers.get(0).has("animated") && modernExists(layers.get(0).texture + ANIMATION_SUFFIX);
		}
		for (Layer layer : layers) {
			if (!modernExists(layer.texture + TEXTURE_SUFFIX)) {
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
			return openModern(layers.get(0).texture + ANIMATION_SUFFIX);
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
			byte[] data;
			try (InputStream stream = openModern(layer.texture + TEXTURE_SUFFIX)) {
				data = IOUtils.toByteArray(stream);
			}
			if (layers.size() == 1 && !layer.changesImage() && !ModernTextureImage.isGrayscale(data)) {
				return data;
			}
			BufferedImage image = adapt(resLoc, layer, ModernTextureImage.read(data));
			if (result == null) {
				result = image;
			} else {
				ModernTextureImage.drawOver(result, image);
			}
		}
		return ModernTextureImage.write(result);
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
					ModernTextureImage.tint(image, layer.tint);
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
		for (Object pack : Minecraft.getMinecraft().defaultResourcePacks) {
			if (pack instanceof DefaultResourcePack) {
				try (InputStream stream = ((DefaultResourcePack) pack).getInputStream(resLoc)) {
					return ModernTextureImage.read(IOUtils.toByteArray(stream));
				}
			}
		}
		throw new FileNotFoundException(resLoc.toString());
	}

	private static String withFolder(String name, String defaultFolder) {
		return name.contains("/") ? name : defaultFolder + name;
	}

	private static void readOverrides(String file, Map<String, List<Layer>> overrides) throws IOException {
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
					layers.add(new Layer(layer.split("\\s+")));
				}
				overrides.put(withFolder(nameAndLayers[0], VANILLA_FOLDER), layers);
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
		return "Et Futurum Requiem block textures from Minecraft " + Reference.MODERN_TEXTURES_VERSION;
	}

	@SuppressWarnings("unchecked")
	public static void inject() {
		if (ConfigFunctions.enableNewTextures || ConfigBlocksItems.needsModernTextures) {
			Map<String, List<Layer>> overrides = new HashMap<>();
			try {
				if (ConfigFunctions.enableNewTextures) {
					readOverrides(VANILLA_OVERRIDES_FILE, overrides);
				}
				if (ConfigBlocksItems.needsModernTextures) {
					readOverrides(NEW_BLOCKS_FILE, overrides);
				}
			} catch (IOException e) {
				Logger.error("Could not read the lists of block textures, the old ones will be used and the new blocks will have none: " + e);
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

		final String texture;
		final List<String> adaptations;
		final int tint;

		Layer(String[] words) {
			texture = withFolder(words[0], MODERN_FOLDER);
			adaptations = Arrays.asList(words).subList(1, words.length);
			int tint = 0xFFFFFF;
			for (String adaptation : adaptations) {
				if (adaptation.startsWith(TINT_PREFIX)) {
					tint = Integer.parseInt(adaptation.substring(TINT_PREFIX.length()), 16);
				} else if (!KNOWN_ADAPTATIONS.contains(adaptation)) {
					throw new IllegalArgumentException("Unknown texture adaptation: " + adaptation);
				}
			}
			this.tint = tint;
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
