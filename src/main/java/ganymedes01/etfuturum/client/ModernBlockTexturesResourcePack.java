package ganymedes01.etfuturum.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import makamys.mclib.ext.assetdirector.ADConfig;
import makamys.mclib.ext.assetdirector.AssetDirector;
import makamys.mclib.ext.assetdirector.AssetFetcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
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
 * Takes textures from a newer Minecraft version, for two uses: to replace the old textures of blocks, items, mobs and effect icons, as
 * listed in assets/etfuturum/modern_block_textures.txt, modern_item_textures.txt, modern_mob_textures.txt, modern_effect_icons.txt, modern_other_textures.txt,
 * modern_repo_textures.txt and modern_gui_textures.txt, and for the blocks and mobs that were added by that version, as listed in assets/etfuturum/new_block_textures.txt and mob_textures.txt.
 * The particles that are shared by blocks, mobs and effects, and the frames of the effect icons, are in effect_textures.txt.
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
	private static final String MOB_OVERRIDES_FILE = "/assets/etfuturum/modern_mob_textures.txt";
	private static final String OTHER_OVERRIDES_FILE = "/assets/etfuturum/modern_other_textures.txt";
	private static final String REPO_OVERRIDES_FILE = "/assets/etfuturum/modern_repo_textures.txt";
	private static final String EFFECT_ICONS_FILE = "/assets/etfuturum/modern_effect_icons.txt";
	private static final String GUI_OVERRIDES_FILE = "/assets/etfuturum/modern_gui_textures.txt";
	private static final String NEW_BLOCKS_FILE = "/assets/etfuturum/new_block_textures.txt";
	private static final String MOBS_FILE = "/assets/etfuturum/mob_textures.txt";
	private static final String EFFECTS_FILE = "/assets/etfuturum/effect_textures.txt";
	private static final String TEXTURES_FOLDER = "textures/";
	private static final String VANILLA_FOLDER = "blocks/";
	private static final String MODERN_FOLDER = "block/";
	private static final String VANILLA_ITEM_FOLDER = "items/";
	private static final String MODERN_ITEM_FOLDER = "item/";
	private static final String ENTITY_FOLDER = "entity/";
	private static final String EFFECT_FOLDER = "mob_effect/";
	private static final String GUI_WITHOUT_OFFHAND_FILE = "/assets/etfuturum/modern_gui_without_offhand.txt";
	private static final String GUI_FOLDER = "gui/";
	private static final String SPRITES_FOLDER = "gui/sprites/";
	private static final String SIGNS_FOLDER = "gui/signs/";
	/** Textures that are not in the jar, but among the other files that the game downloads. The ones in the jar are only one pixel. */
	private static final String PANORAMA_PREFIX = "gui/title/background/panorama_";
	private static final String RAILWAY_PACK = "org.mtr.mapping.render.VanillaTextures";
	private static final String TEXTURE_SUFFIX = ".png";
	private static final String ANIMATION_SUFFIX = ".png.mcmeta";

	/** For the textures joined from many, which have no .mcmeta. It makes the game play all of their frames. */
	private static final byte[] JOINED_FRAMES_ANIMATION = "{\"animation\": {}}".getBytes(StandardCharsets.UTF_8);

	private static final Map<String, String> BLOCK_TEXTURE_NAMES = new HashMap<>();

	private final Map<String, List<Layer>> overrides;
	private static boolean modernJarFailed;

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
			if (!layer.isVanilla() && !modernExists((layer.frames > 0 ? layer.getFrame(0) : layer.texture) + TEXTURE_SUFFIX)) {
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
		return path.endsWith(suffix) ? getLayers(path.substring(TEXTURES_FOLDER.length(), path.length() - suffix.length())) : null;
	}

	private List<Layer> getLayers(String texture) {
		List<Layer> layers = overrides.get(texture);
		if (layers == null && ConfigFunctions.enableModernGuis && (texture.startsWith(SPRITES_FOLDER) || texture.startsWith(SIGNS_FOLDER))) {
			layers = ImmutableList.of(new Layer(new String[]{texture}, ""));
		}
		return layers;
	}

	private byte[] createTexture(ResourceLocation resLoc, List<Layer> layers) throws IOException {
		BufferedImage result = null;
		for (Layer layer : layers) {
			BufferedImage image;
			if (layer.isVanilla()) {
				image = readVanilla(resLoc);
			} else if (layer.frames > 0) {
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
			} else if (layer.position != null) {
				if (layer.covers) {
					ModernTextureImage.drawOver(result, image, layer.position[0], layer.position[1]);
				} else {
					ModernTextureImage.replaceAt(result, image, layer.position[0], layer.position[1]);
				}
			} else {
				ModernTextureImage.drawOver(result, image);
			}
		}
		return ModernTextureImage.write(result);
	}

	private byte[] readModern(String texture) throws IOException {
		try (InputStream stream = openModern(texture + TEXTURE_SUFFIX)) {
			return IOUtils.toByteArray(stream);
		}
	}

	private BufferedImage joinFrames(Layer layer) throws IOException {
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
				case "mooshroom_layout":
					image = ModernTextureImage.toOldMooshroomLayout(image);
					break;
				case "magma_cube_layout":
					image = ModernTextureImage.toOldMagmaCubeLayout(image);
					break;
				case "chest_layout":
					image = ModernTextureImage.toOldChestLayout(image);
					break;
				case "chest_right_half":
					image = ModernTextureImage.toOldDoubleChestLayout(image, true);
					break;
				case "chest_left_half":
					image = ModernTextureImage.toOldDoubleChestLayout(image, false);
					break;
				case "vanilla_shape":
					ModernTextureImage.clearOutside(image, readOld(resLoc));
					break;
				default:
					if (adaptation.startsWith(Layer.TINT_PREFIX)) {
						ModernTextureImage.tint(image, layer.tint);
					} else if (adaptation.startsWith(Layer.UNTINT_PREFIX)) {
						ModernTextureImage.untint(image, Integer.parseInt(adaptation.substring(Layer.UNTINT_PREFIX.length()), 16));
					} else if (adaptation.startsWith(Layer.OPACITY_PREFIX)) {
						ModernTextureImage.multiplyOpacity(image, Integer.parseInt(adaptation.substring(Layer.OPACITY_PREFIX.length())));
					} else if (adaptation.startsWith(Layer.CROP_PREFIX)) {
						int[] size = Layer.readNumbers(adaptation, Layer.CROP_PREFIX);
						image = size.length > 2 ? image.getSubimage(size[2], size[3], size[0], size[1]) : image.getSubimage(0, 0, size[0], size[1]);
					} else if (adaptation.startsWith(Layer.NINE_SLICE_PREFIX)) {
						int[] size = Layer.readNumbers(adaptation, Layer.NINE_SLICE_PREFIX);
						image = ModernTextureImage.resizeNineSlice(image, size[0], size[1], size[2]);
					}
			}
		}
		return image;
	}

	private boolean modernExists(String name) {
		try (InputStream ignored = openModern(name)) {
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	/**
	 * Opens a texture, or its .mcmeta, of the newer version. Only the resource packs that the player or the server chose can change it: the ones
	 * that mods add can have copies made from the old textures under the new names, like the one of Minecraft Transit Railway.
	 */
	private InputStream openModern(String name) throws IOException {
		if (!hasOldTexture(name)) {
			ResourceLocation resLoc = new ResourceLocation(TEXTURES_FOLDER + name);
			ResourcePackRepository repository = Minecraft.getMinecraft().getResourcePackRepository();
			IResourcePack serverPack = repository.func_148530_e();
			if (serverPack != null && serverPack.resourceExists(resLoc)) {
				return serverPack.getInputStream(resLoc);
			}
			for (Object entry : Lists.reverse(repository.getRepositoryEntries())) {
				IResourcePack pack = ((ResourcePackRepository.Entry) entry).getResourcePack();
				if (pack.resourceExists(resLoc)) {
					return pack.getInputStream(resLoc);
				}
			}
		}
		return openModernJar(name);
	}

	/**
	 * If there is an old texture with the same path, what a resource pack has there is made for the old one.
	 */
	private boolean hasOldTexture(String name) {
		return name.endsWith(TEXTURE_SUFFIX) && getLayers(name.substring(0, name.length() - TEXTURE_SUFFIX.length())) != null
				|| ModernBlockTexturesResourcePack.class.getResource("/assets/minecraft/" + TEXTURES_FOLDER + name) != null;
	}

	/**
	 * Opens a texture of the newer version without looking for it in the resource packs.
	 */
	private static InputStream openModernJar(String name) throws IOException {
		return openModernFile(TEXTURES_FOLDER + name);
	}

	/**
	 * @param name Name in the folder assets/minecraft, without the file extension
	 */
	public static InputStream openModernJson(String name) throws IOException {
		return openModernFile(name + ".json");
	}

	/**
	 * @param name Name in the folder assets/minecraft/texts
	 */
	public static InputStream openModernText(String name) throws IOException {
		return openModernFile("texts/" + name);
	}

	/**
	 * @return The names of the block textures of this version for the ones of the newer version that they are replaced with, both without the
	 * folder. The ones that are changed in any way are left out.
	 */
	public static Map<String, String> getBlockTextureNames() {
		return BLOCK_TEXTURE_NAMES;
	}

	private static void addBlockTextureNames(Map<String, List<Layer>> overrides) {
		overrides.forEach((name, layers) -> {
			Layer layer = layers.get(0);
			if (layers.size() == 1 && !layer.isVanilla() && !layer.changesImage() && layer.frames == 0 && name.startsWith(VANILLA_FOLDER) && layer.texture.startsWith(MODERN_FOLDER)) {
				BLOCK_TEXTURE_NAMES.merge(layer.texture.substring(MODERN_FOLDER.length()), name.substring(VANILLA_FOLDER.length()), (first, second) -> first.compareTo(second) < 0 ? first : second);
			}
		});
	}

	/**
	 * Opens the image that newer versions show for their own textures in the list of the resource packs.
	 */
	public static InputStream openModernIcon() throws IOException {
		return openModernJarFile("pack" + TEXTURE_SUFFIX);
	}

	private static InputStream openModernFile(String name) throws IOException {
		if (name.startsWith(TEXTURES_FOLDER + PANORAMA_PREFIX)) {
			return openModernObject("minecraft/" + name);
		}
		return openModernJarFile("assets/minecraft/" + name);
	}

	private static AssetFetcher getFetcher() {
		return ((AssetDirector) ReflectionHelper.getPrivateValue(AssetDirector.class, null, "instance")).getFetcher();
	}

	/**
	 * @param file Path in the jar of the newer version
	 */
	private static InputStream openModernJarFile(String file) throws IOException {
		if (!modernJarFailed) {
			try {
				AssetFetcher.VersionIndex version = getFetcher().versionIndexes.get(Reference.MODERN_TEXTURES_VERSION);
				if (version != null && version.jarContainsFile(file)) {
					return version.getJarFileStream(file);
				}
			} catch (RuntimeException | LinkageError e) {
				modernJarFailed = true;
				Logger.error("Could not open the jar of Minecraft " + Reference.MODERN_TEXTURES_VERSION + ", some textures will be the old ones: " + e);
			}
		}
		throw new FileNotFoundException(file);
	}

	private static InputStream openModernObject(String name) throws IOException {
		AssetFetcher fetcher;
		try {
			fetcher = getFetcher();
		} catch (RuntimeException | LinkageError e) {
			throw new FileNotFoundException(name);
		}
		String hash = fetcher.getAssetHash(Reference.MODERN_TEXTURES_VERSION, name);
		if (hash == null || !fetcher.hashExists(hash)) {
			throw new FileNotFoundException(name);
		}
		return fetcher.getAssetInputStream(hash);
	}

	private static BufferedImage readVanilla(ResourceLocation resLoc) throws IOException {
		try (InputStream stream = openVanilla(resLoc)) {
			return ModernTextureImage.read(IOUtils.toByteArray(stream));
		}
	}

	/**
	 * Reads the texture that is replaced: the one in this mod, or the one of 1.7.10 if there is none.
	 */
	private static BufferedImage readOld(ResourceLocation resLoc) throws IOException {
		try (InputStream stream = ModernBlockTexturesResourcePack.class.getResourceAsStream("/assets/minecraft/" + resLoc.getResourcePath())) {
			if (stream != null) {
				return ModernTextureImage.read(IOUtils.toByteArray(stream));
			}
		}
		return readVanilla(resLoc);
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

	/**
	 * The parts of the panorama have to be downloaded one by one, as they are not in the jar.
	 */
	public static void addPanorama(ADConfig config) {
		for (int i = 0; i < 6; i++) {
			config.addObject(Reference.MODERN_TEXTURES_VERSION, "minecraft/" + TEXTURES_FOLDER + PANORAMA_PREFIX + i + TEXTURE_SUFFIX);
		}
		config.addObject(Reference.MODERN_TEXTURES_VERSION, "minecraft/" + TEXTURES_FOLDER + PANORAMA_PREFIX + "overlay" + TEXTURE_SUFFIX);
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
				String[] nameAndLayers = line.split("\\s*\\+?=\\s*", 2);
				List<Layer> layers = new ArrayList<>();
				if (line.startsWith("+=", line.indexOf('=') - 1)) {
					layers = overrides.computeIfAbsent(withFolder(nameAndLayers[0], oldFolder), name -> new ArrayList<>(ImmutableList.of(Layer.VANILLA)));
				}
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
		if (ConfigFunctions.enableNewTextures || ConfigFunctions.needsModernTextures() || ConfigBlocksItems.needsModernTextures || needsMobTextures) {
			Map<String, List<Layer>> overrides = new HashMap<>();
			try {
				readOverrides(EFFECTS_FILE, VANILLA_FOLDER, MODERN_FOLDER, overrides);
				if (ConfigFunctions.enableNewTextures) {
					readOverrides(VANILLA_OVERRIDES_FILE, VANILLA_FOLDER, MODERN_FOLDER, overrides);
					readOverrides(ITEM_OVERRIDES_FILE, VANILLA_ITEM_FOLDER, MODERN_ITEM_FOLDER, overrides);
					readOverrides(MOB_OVERRIDES_FILE, ENTITY_FOLDER, ENTITY_FOLDER, overrides);
					readOverrides(OTHER_OVERRIDES_FILE, "", "", overrides);
					readOverrides(REPO_OVERRIDES_FILE, VANILLA_FOLDER, MODERN_FOLDER, overrides);
					readOverrides(EFFECT_ICONS_FILE, EFFECT_FOLDER, EFFECT_FOLDER, overrides);
				}
				if (ConfigFunctions.enableModernGuis) {
					readOverrides(GUI_OVERRIDES_FILE, GUI_FOLDER, GUI_FOLDER, overrides);
					if (!ConfigMechanics.enableOffhand) {
						readOverrides(GUI_WITHOUT_OFFHAND_FILE, GUI_FOLDER, GUI_FOLDER, overrides);
					}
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
			addBlockTextureNames(overrides);
			IResourcePack resourcePack = new ModernBlockTexturesResourcePack(overrides);
			Minecraft.getMinecraft().defaultResourcePacks.add(resourcePack);
			IResourceManager resMan = Minecraft.getMinecraft().getResourceManager();
			if (resMan instanceof SimpleReloadableResourceManager) {
				((SimpleReloadableResourceManager) resMan).reloadResourcePack(resourcePack);
			}
		}
	}

	/**
	 * Minecraft Transit Railway has a pack with boats made from the old planks, for when no other mod has them. It is added after this one, so
	 * they would go over the real ones. The game reads all packs again after this, in the new order.
	 */
	@SuppressWarnings("unchecked")
	public static void loadComplete() {
		List<IResourcePack> packs = Minecraft.getMinecraft().defaultResourcePacks;
		int index = -1;
		for (int i = 0; i < packs.size(); i++) {
			if (packs.get(i) instanceof ModernBlockTexturesResourcePack) {
				index = i;
			} else if (index >= 0 && packs.get(i).getClass().getName().equals(RAILWAY_PACK)) {
				packs.add(index, packs.remove(i));
				return;
			}
		}
	}

	private static class Layer {

		private static final String TINT_PREFIX = "tint=";
		private static final String UNTINT_PREFIX = "untint=";
		private static final String OPACITY_PREFIX = "opacity=";
		private static final String FRAMES_PREFIX = "frames=";
		private static final String POSITION_PREFIX = "at=";
		private static final String COVER_PREFIX = "over=";
		private static final String CROP_PREFIX = "crop=";
		private static final String NINE_SLICE_PREFIX = "nine_slice=";

		/** The 1.7.10 texture itself, for new textures to go over it. */
		static final Layer VANILLA = new Layer(new String[]{"/"}, "");

		final String texture;
		final List<String> adaptations;
		final int tint;
		/** Amount of textures to join, or 0 if this is only one texture. */
		final int frames;
		/** Where the texture replaces a part of the layers below, as x and y, or null if it covers them all. */
		final int[] position;
		/** Whether the layers below show through the texture at its position. */
		final boolean covers;

		Layer(String[] words, String defaultFolder) {
			texture = withFolder(words[0], defaultFolder);
			adaptations = Arrays.asList(words).subList(1, words.length);
			int tint = 0xFFFFFF;
			int frames = 0;
			int[] position = null;
			boolean covers = false;
			for (String adaptation : adaptations) {
				if (adaptation.startsWith(TINT_PREFIX)) {
					tint = Integer.parseInt(adaptation.substring(TINT_PREFIX.length()), 16);
				} else if (adaptation.startsWith(FRAMES_PREFIX)) {
					frames = Integer.parseInt(adaptation.substring(FRAMES_PREFIX.length()));
				} else if (adaptation.startsWith(POSITION_PREFIX)) {
					position = readNumbers(adaptation, POSITION_PREFIX);
				} else if (adaptation.startsWith(COVER_PREFIX)) {
					position = readNumbers(adaptation, COVER_PREFIX);
					covers = true;
				} else if (!adaptation.startsWith(CROP_PREFIX) && !adaptation.startsWith(NINE_SLICE_PREFIX) && !adaptation.startsWith(UNTINT_PREFIX)
						&& !adaptation.startsWith(OPACITY_PREFIX) && !KNOWN_ADAPTATIONS.contains(adaptation)) {
					throw new IllegalArgumentException("Unknown texture adaptation: " + adaptation);
				}
			}
			this.tint = tint;
			this.frames = frames;
			this.position = position;
			this.covers = covers;
		}

		static int[] readNumbers(String adaptation, String prefix) {
			return Arrays.stream(adaptation.substring(prefix.length()).split(",")).mapToInt(Integer::parseInt).toArray();
		}

		String getFrame(int index) {
			return texture + (index < 10 ? "0" : "") + index;
		}

		boolean isVanilla() {
			return this == VANILLA;
		}

		boolean has(String adaptation) {
			return adaptations.contains(adaptation);
		}

		boolean changesImage() {
			return adaptations.size() > (has("animated") ? 1 : 0);
		}
	}

	private static final Set<String> KNOWN_ADAPTATIONS = ImmutableSet.of("animated", "rotate_cw", "rotate_ccw", "fill_gaps", "sign_layout", "mooshroom_layout",
			"magma_cube_layout", "chest_layout", "chest_right_half", "chest_left_half", "vanilla_shape");
}
