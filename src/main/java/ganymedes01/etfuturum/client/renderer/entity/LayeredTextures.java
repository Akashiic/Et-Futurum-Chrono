package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Textures of entities that are drawn over each other once, instead of each time the entity is drawn.
 */
final class LayeredTextures {

	private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

	private LayeredTextures() {
	}

	/**
	 * @param second null for none
	 */
	static ResourceLocation get(String first, String second) {
		return create(first + (second == null ? "" : "+" + second), () -> new LayeredTexture(getPath(first), second == null ? null : getPath(second)));
	}

	/**
	 * @param name    What makes this texture different from all others
	 * @param creator Only used the first time
	 */
	static ResourceLocation create(String name, Supplier<ITextureObject> creator) {
		ResourceLocation texture = TEXTURES.get(name);
		if (texture == null) {
			texture = new ResourceLocation(Reference.MOD_ID, "layered/" + name);
			Minecraft.getMinecraft().getTextureManager().loadTexture(texture, creator.get());
			TEXTURES.put(name, texture);
		}
		return texture;
	}

	static String getPath(String name) {
		return "textures/entity/" + name + ".png";
	}
}
