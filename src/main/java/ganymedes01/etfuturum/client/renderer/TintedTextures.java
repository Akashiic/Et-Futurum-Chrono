package ganymedes01.etfuturum.client.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.IntBuffer;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Newer versions limit the light of a mob to the color of its texture before they dye it. The light of 1.7.10 is
 * only limited after that, so faces that get light from both sides, mostly the ones on top, are too bright when they
 * are dyed with {@link GL11#glColor3f}. The dye is part of the texture here, and the color stays white.
 */
@SideOnly(Side.CLIENT)
public final class TintedTextures implements IResourceManagerReloadListener {

	public static final TintedTextures INSTANCE = new TintedTextures();

	/** Of the textures that are kept, about 16 MB. */
	private static final int MAX_PIXELS = 1 << 22;
	/** Bigger ones, like the ones of some resource packs, are dyed with the color. */
	private static final int MAX_SIZE = 1 << 18;
	private static final int MAX_SOURCES = 64;
	private static final int WHITE = 0xFFFFFF;

	/** The ones that were used the longest ago come first. */
	private final Map<Long, Tinted> textures = new LinkedHashMap<>(64, 0.75F, true);
	private final Map<Integer, Source> sources = new LinkedHashMap<Integer, Source>(64, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Integer, Source> eldest) {
			return size() > MAX_SOURCES;
		}
	};
	private int pixels;

	private TintedTextures() {
	}

	/**
	 * Use it after the texture of an entity was bound, instead of setting the color.
	 */
	public static void dye(float red, float green, float blue) {
		dye(toByte(red) << 16 | toByte(green) << 8 | toByte(blue));
	}

	public static void dye(int color) {
		color &= WHITE;
		if (color != WHITE && INSTANCE.bind(color)) {
			color = WHITE;
		}
		GL11.glColor3f((color >> 16) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
	}

	private static int toByte(float value) {
		return Math.max(0, Math.min(255, Math.round(value * 255)));
	}

	/**
	 * @return If the texture was replaced with one that has the color
	 */
	private boolean bind(int color) {
		int base = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		long key = (long) base << 24 | color;
		Tinted texture = textures.get(key);
		if (texture == null) {
			Source source = sources.get(base);
			if (source == null) {
				source = Source.readBound();
				sources.put(base, source);
			}
			if (source.pixels == null) {
				return false;
			}
			texture = new Tinted(source, color);
			textures.put(key, texture);
			pixels += texture.size;
			removeOldest();
		}
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.id);
		return true;
	}

	private void removeOldest() {
		Iterator<Tinted> iterator = textures.values().iterator();
		while (pixels > MAX_PIXELS && textures.size() > 1) {
			Tinted oldest = iterator.next();
			iterator.remove();
			pixels -= oldest.size;
			TextureUtil.deleteTexture(oldest.id);
		}
	}

	@Override
	public void onResourceManagerReload(IResourceManager manager) {
		for (Tinted texture : textures.values()) {
			TextureUtil.deleteTexture(texture.id);
		}
		textures.clear();
		sources.clear();
		pixels = 0;
	}

	/**
	 * The pixels of a texture before it is dyed.
	 */
	private static final class Source {

		private final int width;
		private final int height;
		/** Null if they can't be used. */
		private final int[] pixels;

		private Source(int width, int height, int[] pixels) {
			this.width = width;
			this.height = height;
			this.pixels = pixels;
		}

		private static Source readBound() {
			int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
			int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
			if (width <= 0 || height <= 0 || (long) width * height > MAX_SIZE) {
				return new Source(width, height, null);
			}
			IntBuffer buffer = BufferUtils.createIntBuffer(width * height);
			GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, buffer);
			int[] pixels = new int[width * height];
			buffer.get(pixels);
			return new Source(width, height, pixels);
		}
	}

	private static final class Tinted {

		private final int id = TextureUtil.glGenTextures();
		private final int size;

		private Tinted(Source source, int color) {
			size = source.pixels.length;
			int[] dyed = new int[size];
			for (int i = 0; i < size; i++) {
				int pixel = source.pixels[i];
				dyed[i] = pixel & 0xFF000000 | multiply(pixel, color, 16) | multiply(pixel, color, 8) | multiply(pixel, color, 0);
			}
			TextureUtil.allocateTexture(id, source.width, source.height);
			TextureUtil.uploadTexture(id, dyed, source.width, source.height);
		}

		private static int multiply(int pixel, int color, int shift) {
			return ((pixel >> shift & 255) * (color >> shift & 255) + 127) / 255 << shift;
		}
	}
}
