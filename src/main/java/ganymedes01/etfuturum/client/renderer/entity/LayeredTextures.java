package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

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
		String name = "layered/" + first + (second == null ? "" : "+" + second);
		ResourceLocation texture = TEXTURES.get(name);
		if (texture == null) {
			texture = new ResourceLocation(Reference.MOD_ID, name);
			Minecraft.getMinecraft().getTextureManager().loadTexture(texture, new LayeredTexture(getPath(first), second == null ? null : getPath(second)));
			TEXTURES.put(name, texture);
		}
		return texture;
	}

	private static String getPath(String name) {
		return "textures/entity/" + name + ".png";
	}
}
