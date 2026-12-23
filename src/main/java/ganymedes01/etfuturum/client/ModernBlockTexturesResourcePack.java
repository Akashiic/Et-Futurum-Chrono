package ganymedes01.etfuturum.client;

import com.google.common.collect.ImmutableSet;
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
 * Replaces the vanilla block textures with the ones of a newer Minecraft version. The textures which are replaced, and by what, are listed in
 * assets/etfuturum/modern_block_textures.txt.
 *
 * <p>The new textures are not in the mod: AssetDirector downloads the game jar from Mojang, and they are read from it. To get them from
 * somewhere else, only {@link #openModern(String)} has to change. While they are not available (such as when the first launch is offline)
 * this pack is empty, so the old textures are used.
 *
 * <p>This is one of the default resource packs, so the resource packs chosen by the player go over it.
 */
public class ModernBlockTexturesResourcePack implements IResourcePack {

	private static final String OVERRIDES_FILE = "/assets/etfuturum/modern_block_textures.txt";
	private static final String VANILLA_FOLDER = "textures/blocks/";
	// Must stay different from VANILLA_FOLDER. AssetDirector looks for the path it is given in the other packs as well, this one included.
	private static final String MODERN_FOLDER = "textures/block/";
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
		if (!resLoc.getResourceDomain().equals("minecraft") || !path.startsWith(VANILLA_FOLDER)) {
			return null;
		}
		String suffix = path.endsWith(ANIMATION_SUFFIX) ? ANIMATION_SUFFIX : TEXTURE_SUFFIX;
		return path.endsWith(suffix) ? overrides.get(path.substring(VANILLA_FOLDER.length(), path.length() - suffix.length())) : null;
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
	 * Opens a block texture, or its .mcmeta, of the newer version.
	 */
	private static InputStream openModern(String name) throws IOException {
		ResourceLocation resLoc = new ResourceLocation("minecraft_" + Reference.MODERN_TEXTURES_VERSION, MODERN_FOLDER + name);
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

	private static Map<String, List<Layer>> readOverrides() throws IOException {
		Map<String, List<Layer>> overrides = new HashMap<>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(
				ModernBlockTexturesResourcePack.class.getResourceAsStream(OVERRIDES_FILE), StandardCharsets.UTF_8))) {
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
				overrides.put(nameAndLayers[0], layers);
			}
		}
		return overrides;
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
		if (ConfigFunctions.enableNewTextures) {
			IResourcePack resourcePack;
			try {
				resourcePack = new ModernBlockTexturesResourcePack(readOverrides());
			} catch (IOException e) {
				Logger.error("Could not read the list of block textures to replace, the old ones will be used: " + e);
				return;
			}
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
			texture = words[0];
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

	private static final Set<String> KNOWN_ADAPTATIONS = ImmutableSet.of("animated", "rotate_cw", "rotate_ccw", "fill_gaps", "vanilla_shape");
}
