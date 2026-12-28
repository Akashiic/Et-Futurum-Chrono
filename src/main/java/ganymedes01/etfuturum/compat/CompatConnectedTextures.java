package ganymedes01.etfuturum.compat;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Angelica comes with glass, bookshelves and sandstone that have the old look and join with the ones next to them, and draws them over the new
 * ones. They are left out, unless a resource pack of the player has them too.
 */
@SideOnly(Side.CLIENT)
public final class CompatConnectedTextures {

	private static final String[] FOLDERS = {"mcpatcher/ctm/glass/", "mcpatcher/ctm/stained_glass/", "mcpatcher/ctm/bookshelf/", "mcpatcher/ctm/sandstone/"};

	/** If not, all panes are left to the mod */
	private static volatile boolean known;
	private static volatile Set<Block> blocks = Collections.emptySet();
	private static volatile Set<String> textures = Collections.emptySet();

	private CompatConnectedTextures() {
	}

	/**
	 * Has to be called before the textures are loaded.
	 */
	public static void register() {
		if (!ModsList.MC_PATCHER_FORGE.isLoaded() || !ConfigFunctions.enableNewTextures) {
			return;
		}
		try {
			Class<?> utils = Class.forName("com.prupe.mcpatcher.ctm.CTMUtils");
			Consumer<Object> listener = CompatConnectedTextures::update;
			utils.getMethod("addCtmRegistrationCallback", Consumer.class).invoke(null, listener);
			known = true;
		} catch (ReflectiveOperationException | LinkageError e) {
			Logger.warn("The connected textures of MCPatcher Forge have changed, its own glass and bookshelves are drawn over the new ones: " + e);
		}
	}

	/**
	 * @return If the panes of this block are joined by a resource pack, so MCPatcher has to draw them
	 */
	public static boolean isConnected(Block block) {
		if (!ModsList.MC_PATCHER_FORGE.isLoaded()) {
			return false;
		}
		if (!known) {
			return true;
		}
		if (blocks.contains(block)) {
			return true;
		}
		if (textures.isEmpty()) {
			return false;
		}
		IIcon icon = block.getIcon(2, 0);
		return icon != null && textures.contains(getTextureName(icon.getIconName()));
	}

	private static void update(Object overrides) {
		try {
			Collection<?> all = (Collection<?>) call(overrides, "getAll");
			Map<?, ?> byBlock = (Map<?, ?>) call(overrides, "getBlock");
			Map<?, ?> byTexture = (Map<?, ?>) call(overrides, "getTile");
			Set<Object> builtIn = Collections.newSetFromMap(new IdentityHashMap<>());
			for (Object override : all) {
				if (isBuiltIn(getLocation(override))) {
					builtIn.add(override);
				}
			}
			all.removeAll(builtIn);
			for (Object matchers : byBlock.values()) {
				for (Object matcher : ((List<?>) matchers).toArray()) {
					if (builtIn.contains(call(matcher, "getData"))) {
						((List<?>) matchers).remove(matcher);
					}
				}
			}
			byTexture.values().forEach(list -> ((List<?>) list).removeAll(builtIn));
			byBlock.values().removeIf(list -> ((List<?>) list).isEmpty());
			byTexture.values().removeIf(list -> ((List<?>) list).isEmpty());

			Set<Block> newBlocks = Collections.newSetFromMap(new IdentityHashMap<>());
			byBlock.keySet().forEach(block -> newBlocks.add((Block) block));
			Set<String> newTextures = new HashSet<>();
			byTexture.keySet().forEach(name -> newTextures.add(getTextureName((String) name)));
			blocks = newBlocks;
			textures = newTextures;
			known = true;
		} catch (ReflectiveOperationException | RuntimeException e) {
			known = false;
			Logger.warn("The connected textures of MCPatcher Forge have changed, its own glass and bookshelves are drawn over the new ones: " + e);
		}
	}

	private static boolean isBuiltIn(ResourceLocation location) {
		if (!location.getResourceDomain().equals("minecraft")) {
			return false;
		}
		for (String folder : FOLDERS) {
			if (location.getResourcePath().startsWith(folder)) {
				return !isInResourcePack(new ResourceLocation(location.getResourceDomain(), location.getResourcePath()));
			}
		}
		return false;
	}

	private static boolean isInResourcePack(ResourceLocation location) {
		ResourcePackRepository repository = Minecraft.getMinecraft().getResourcePackRepository();
		for (Object entry : repository.getRepositoryEntries()) {
			if (((ResourcePackRepository.Entry) entry).getResourcePack().resourceExists(location)) {
				return true;
			}
		}
		return repository.func_148530_e() != null && repository.func_148530_e().resourceExists(location);
	}

	private static ResourceLocation getLocation(Object override) throws ReflectiveOperationException {
		for (Class<?> type = override.getClass(); type != null; type = type.getSuperclass()) {
			for (Field field : type.getDeclaredFields()) {
				if (field.getType().getSimpleName().equals("PropertiesFile")) {
					field.setAccessible(true);
					return (ResourceLocation) call(field.get(override), "getResource");
				}
			}
		}
		throw new NoSuchFieldException("PropertiesFile");
	}

	private static Object call(Object owner, String name) throws ReflectiveOperationException {
		Method method = owner.getClass().getMethod(name);
		method.setAccessible(true);
		return method.invoke(owner);
	}

	/**
	 * @return Without the mod and the folder
	 */
	private static String getTextureName(String name) {
		String shortName = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf(':')) + 1);
		return shortName.endsWith(".png") ? shortName.substring(0, shortName.length() - 4) : shortName;
	}
}
