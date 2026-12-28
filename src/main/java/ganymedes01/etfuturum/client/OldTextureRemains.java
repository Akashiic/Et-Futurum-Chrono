package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Other mods draw their ores over the stone, netherrack, etc. of 1.7.10, which look out of place next to the new ones. This changes the pixels
 * that are still the ones of the old block to the ones of the block as it looks now, and leaves the rest as the mod drew it.
 */
public final class OldTextureRemains {

	private static final int SIZE = 16;
	private static final int PIXELS = SIZE * SIZE;
	/** How much of a texture has to be the old block, in percent. */
	private static final int MIN_SHARED = 40;
	/** The same for planks. Machines and furniture use their colors, but not their pattern, so only whole copies are changed. */
	private static final int MIN_SHARED_PLANKS = 75;
	/** A texture that shares fewer colors than this with the old block is plain, and not a copy of it. */
	private static final int MIN_COLORS = 3;

	private static final String[] BLOCKS = {"stone", "netherrack", "end_stone", "gravel", "sand", "red_sand", "dirt", "cobblestone", "cobblestone_mossy",
			"furnace_top", "obsidian", "stonebrick", "nether_brick", "soul_sand", "clay",
			"planks_oak", "planks_spruce", "planks_birch", "planks_jungle", "planks_acacia", "planks_big_oak"};

	private static volatile List<Base> bases = new ArrayList<>();

	private OldTextureRemains() {
	}

	/**
	 * Has to be called before the textures of the blocks are read. The new texture is the one in use, even if it is from a resource pack.
	 */
	public static void loadBases(IResourceManager resources) {
		List<Base> loaded = new ArrayList<>();
		for (String block : BLOCKS) {
			ResourceLocation resLoc = new ResourceLocation("textures/blocks/" + block + ".png");
			try (InputStream used = resources.getResource(resLoc).getInputStream(); InputStream vanilla = ModernBlockTexturesResourcePack.openVanilla(resLoc)) {
				int[] oldPixels = readPixels(ModernTextureImage.read(IOUtils.toByteArray(vanilla)));
				int[] newPixels = readPixels(ModernTextureImage.read(IOUtils.toByteArray(used)));
				if (oldPixels != null && newPixels != null) {
					loaded.add(new Base(oldPixels, newPixels, block.startsWith("planks") ? MIN_SHARED_PLANKS : MIN_SHARED));
				}
			} catch (IOException | RuntimeException e) {
				Logger.warn("Could not compare the old and the new texture of " + block + ": " + e);
			}
		}
		bases = loaded;
	}

	/**
	 * @return The same image if there is nothing to change, or a changed copy
	 */
	public static BufferedImage replace(BufferedImage image) {
		if (image == null || image.getWidth() != SIZE || image.getHeight() % SIZE != 0) {
			return image;
		}
		BufferedImage result = image;
		int[] pixels = new int[PIXELS];
		for (int y = 0; y < image.getHeight(); y += SIZE) {
			image.getRGB(0, y, SIZE, SIZE, pixels, 0, SIZE);
			Base base = findBase(pixels);
			if (base == null) {
				continue;
			}
			if (result == image) {
				//The images of Angelica return null if they are not given an array to write to
				int[] all = new int[SIZE * image.getHeight()];
				image.getRGB(0, 0, SIZE, image.getHeight(), all, 0, SIZE);
				result = new BufferedImage(SIZE, image.getHeight(), BufferedImage.TYPE_INT_ARGB);
				result.setRGB(0, 0, SIZE, image.getHeight(), all, 0, SIZE);
			}
			for (int i = 0; i < PIXELS; i++) {
				if (pixels[i] == base.oldPixels[i]) {
					pixels[i] = base.newPixels[i];
				}
			}
			result.setRGB(0, y, SIZE, SIZE, pixels, 0, SIZE);
		}
		return result;
	}

	private static Base findBase(int[] pixels) {
		Base best = null;
		int bestShared = 0;
		for (Base base : bases) {
			int shared = 0;
			for (int i = 0; i < PIXELS; i++) {
				if (pixels[i] == base.oldPixels[i]) {
					shared++;
				}
			}
			if (shared > bestShared && shared * 100 >= base.minShared * PIXELS && base.sharesColors(pixels)) {
				best = base;
				bestShared = shared;
			}
		}
		return best;
	}

	/**
	 * The pixels of a texture of one frame of 16x16, or null if it is not like that.
	 */
	private static int[] readPixels(BufferedImage image) {
		return image.getWidth() == SIZE && image.getHeight() == SIZE ? image.getRGB(0, 0, SIZE, SIZE, null, 0, SIZE) : null;
	}

	private static final class Base {

		private final int[] oldPixels;
		private final int[] newPixels;
		private final int minShared;

		private Base(int[] oldPixels, int[] newPixels, int minShared) {
			this.oldPixels = oldPixels;
			this.newPixels = newPixels;
			this.minShared = minShared;
		}

		private boolean sharesColors(int[] pixels) {
			int[] colors = new int[MIN_COLORS];
			int count = 0;
			for (int i = 0; i < PIXELS && count < MIN_COLORS; i++) {
				boolean found = pixels[i] != oldPixels[i];
				for (int j = 0; j < count && !found; j++) {
					found = colors[j] == pixels[i];
				}
				if (!found) {
					colors[count++] = pixels[i];
				}
			}
			return count == MIN_COLORS;
		}
	}
}
