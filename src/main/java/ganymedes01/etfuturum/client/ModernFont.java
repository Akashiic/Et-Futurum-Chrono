package ganymedes01.etfuturum.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The letters with accents, Greek and Cyrillic letters and symbols that newer versions have in their own textures. 1.7.10 has an old drawing of some
 * of them, without room for the accent of capital letters, and draws the others with the thin letters of the Unicode pages.
 *
 * <p>Angelica has the same letters in its own font renderer, so nothing is done here if that is on.
 */
public class ModernFont {

	private static final ResourceLocation ASCII = new ResourceLocation("textures/font/ascii.png");
	private static final String DEFINITION = "font/include/default";
	private static final int DEFAULT_HEIGHT = 8;
	private static final int BASELINE = 7;
	private static final int PAGE = 256;

	/** By the first and the last 8 bits of the character. */
	private static Glyph[][] glyphs = new Glyph[PAGE][];
	private static boolean isLoaded;
	/** The characters that obfuscated text can use, by width. */
	private static Map<Integer, List<Character>> byWidth;

	private ModernFont() {
	}

	public static void load(IResourceManager resources) {
		isLoaded = false;
		byWidth = null;
		glyphs = new Glyph[PAGE][];
		if (hasOwnFontRenderer() || isInChosenPack(ASCII)) {
			return;
		}
		Glyph[][] loaded = new Glyph[PAGE][];
		try {
			//While the newer textures are not there, such as in the first load of the game, there is nothing to read
			resources.getResource(new ResourceLocation("textures/font/accented.png")).getInputStream().close();
			try (Reader reader = new InputStreamReader(ModernBlockTexturesResourcePack.openModernJson(DEFINITION), StandardCharsets.UTF_8)) {
				for (JsonElement element : new JsonParser().parse(reader).getAsJsonObject().getAsJsonArray("providers")) {
					JsonObject provider = element.getAsJsonObject();
					ResourceLocation file = new ResourceLocation(provider.get("file").getAsString());
					ResourceLocation texture = new ResourceLocation(file.getResourceDomain(), "textures/" + file.getResourcePath());
					//The game draws these by itself
					if (provider.get("type").getAsString().equals("bitmap") && !texture.equals(ASCII)) {
						addGlyphs(resources, provider, texture, loaded);
					}
				}
			}
		} catch (FileNotFoundException e) {
			return;
		} catch (IOException | RuntimeException e) {
			Logger.error("Could not read the letters of the newer version, the old ones will be used: " + e);
			return;
		}
		glyphs = loaded;
		isLoaded = true;
	}

	private static void addGlyphs(IResourceManager resources, JsonObject provider, ResourceLocation texture, Glyph[][] loaded) throws IOException {
		BufferedImage image;
		try (InputStream stream = resources.getResource(texture).getInputStream()) {
			image = ModernTextureImage.read(IOUtils.toByteArray(stream));
		}
		int height = provider.has("height") ? provider.get("height").getAsInt() : DEFAULT_HEIGHT;
		int ascent = provider.get("ascent").getAsInt();
		JsonArray rows = provider.getAsJsonArray("chars");
		int columns = rows.get(0).getAsString().codePoints().toArray().length;
		int cellWidth = image.getWidth() / columns;
		int cellHeight = image.getHeight() / rows.size();
		float scale = (float) height / cellHeight;
		for (int row = 0; row < rows.size(); row++) {
			int[] characters = rows.get(row).getAsString().codePoints().toArray();
			for (int column = 0; column < characters.length; column++) {
				int character = characters[column];
				//1.7.10 draws the two halves of the characters over 65535 one by one
				if (character == 0 || character > Character.MAX_VALUE) {
					continue;
				}
				Glyph[] page = loaded[character / PAGE];
				if (page != null && page[character % PAGE] != null) {
					continue;
				}
				if (page == null) {
					page = loaded[character / PAGE] = new Glyph[PAGE];
				}
				int width = getUsedWidth(image, column * cellWidth, row * cellHeight, cellWidth, cellHeight);
				page[character % PAGE] = new Glyph(texture, (float) column / columns, (float) row / rows.size(), 1F / columns, 1F / rows.size(),
						cellWidth * scale, height, BASELINE - ascent, (int) (0.5D + width * scale) + 1);
			}
		}
	}

	private static int getUsedWidth(BufferedImage image, int x, int y, int width, int height) {
		for (int column = width - 1; column >= 0; column--) {
			for (int row = 0; row < height; row++) {
				if (image.getRGB(x + column, y + row) >>> 24 != 0) {
					return column + 1;
				}
			}
		}
		return 0;
	}

	/**
	 * A resource pack that changes the letters was made with the old accents, which would not match the new ones.
	 */
	private static boolean isInChosenPack(ResourceLocation resLoc) {
		ResourcePackRepository repository = Minecraft.getMinecraft().getResourcePackRepository();
		if (repository == null) {
			return false;
		}
		IResourcePack serverPack = repository.func_148530_e();
		if (serverPack != null && serverPack.resourceExists(resLoc)) {
			return true;
		}
		for (Object entry : repository.getRepositoryEntries()) {
			if (((ResourcePackRepository.Entry) entry).getResourcePack().resourceExists(resLoc)) {
				return true;
			}
		}
		return false;
	}

	private static boolean hasOwnFontRenderer() {
		if (!ModsList.ANGELICA.isLoaded()) {
			return false;
		}
		try {
			return Class.forName("com.gtnewhorizons.angelica.config.AngelicaConfig").getField("enableFontRenderer").getBoolean(null);
		} catch (ReflectiveOperationException | LinkageError e) {
			return false;
		}
	}

	public static boolean isLoaded() {
		return isLoaded;
	}

	/**
	 * @return null if the game draws the character by itself
	 */
	public static Glyph get(char character) {
		Glyph[] page = glyphs[character / PAGE];
		return page == null ? null : page[character % PAGE];
	}

	/**
	 * Obfuscated text uses any character of the font that is as wide as the real one.
	 *
	 * @param oldCharacters The characters in the texture that the game has for the most used ones
	 */
	public static char getRandom(Random random, char character, String oldCharacters, int[] oldWidths, byte[] unicodeWidths) {
		if (byWidth == null) {
			Map<Integer, List<Character>> all = new HashMap<>();
			for (char c = ' ' + 1; c < Character.MAX_VALUE; c++) {
				int width = Character.isSurrogate(c) ? 0 : getWidth(c, oldCharacters, oldWidths, unicodeWidths);
				if (width > 0) {
					all.computeIfAbsent(width, key -> new ArrayList<>()).add(c);
				}
			}
			byWidth = all;
		}
		List<Character> characters = byWidth.get(getWidth(character, oldCharacters, oldWidths, unicodeWidths));
		return characters == null ? character : characters.get(random.nextInt(characters.size()));
	}

	private static int getWidth(char character, String oldCharacters, int[] oldWidths, byte[] unicodeWidths) {
		Glyph glyph = get(character);
		if (glyph != null) {
			return glyph.advance;
		}
		int index = oldCharacters.indexOf(character);
		if (index != -1) {
			return oldWidths[index];
		}
		byte unicode = unicodeWidths[character];
		//In newer versions half pixels are rounded up when looking for others
		return unicode == 0 ? 0 : (getUnicodeColumns(unicode) + 1) / 2 + 1;
	}

	/**
	 * @param columns The first and the last column that the character uses, as the game has them
	 * @return How far the next character is
	 */
	public static int getUnicodeWidth(byte columns) {
		return columns == 0 ? 0 : (int) (getUnicodeColumns(columns) / 2F + 1F);
	}

	private static int getUnicodeColumns(byte columns) {
		return (columns & 15) + 1 - (columns >>> 4 & 15);
	}

	/**
	 * A character of the Unicode pages of the game, which are 16 by 16 characters with twice as many pixels.
	 */
	public static Glyph getUnicode(char character, byte columns) {
		int used = getUnicodeColumns(columns);
		return new Glyph(new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", character / PAGE)), (character % 16 * 16 + (columns >>> 4 & 15)) / 256F,
				character % PAGE / 16 / 16F, used / 256F, 1F / 16, used / 2F, DEFAULT_HEIGHT, 0F, getUnicodeWidth(columns));
	}

	public static class Glyph {
		public final ResourceLocation texture;
		public final float u;
		public final float v;
		public final float uSize;
		public final float vSize;
		public final float width;
		public final float height;
		/** From the top of the line. Negative if the letter goes over it. */
		public final float top;
		public final int advance;

		private Glyph(ResourceLocation texture, float u, float v, float uSize, float vSize, float width, float height, float top, int advance) {
			this.texture = texture;
			this.u = u;
			this.v = v;
			this.uSize = uSize;
			this.vSize = vSize;
			this.width = width;
			this.height = height;
			this.top = top;
			this.advance = advance;
		}
	}
}
