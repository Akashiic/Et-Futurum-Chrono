package ganymedes01.etfuturum.client;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Image operations used to make textures of newer Minecraft versions work in 1.7.10.
 */
final class ModernTextureImage {

	private static final int PNG_COLOR_TYPE_OFFSET = 25;
	private static final int PNG_FIRST_CHUNK_OFFSET = 8;
	private static final int PNG_GRAYSCALE = 0;
	private static final int PNG_GRAYSCALE_ALPHA = 4;

	/** Color 1.7.10 uses for the gaps of most of its opaque leaves. */
	private static final int LEAVES_GAP_COLOR = 0xFF2C2C2C;

	/** Width of the textures with an old layout. They are half as high. */
	private static final int OLD_WIDTH = 64;
	private static final int MOB_WIDTH = 64;
	/** Width of the sign texture after signs became blocks with a normal model. */
	private static final int NEW_SIGN_WIDTH = 32;
	/** Parts of the sign texture, as x and y in the new layout, x and y in the old layout, width and height. */
	private static final int[][] SIGN_PARTS = {
			//Board: top, bottom, west, front, east, back
			{0, 0, 2, 0, 24, 2}, {0, 28, 26, 0, 24, 2}, {24, 16, 0, 2, 2, 12}, {0, 2, 2, 2, 24, 12}, {24, 2, 26, 2, 2, 12}, {0, 16, 28, 2, 24, 12},
			//Stick: top, bottom, west, front, east, back
			{28, 0, 2, 14, 2, 2}, {28, 30, 4, 14, 2, 2}, {30, 16, 0, 16, 2, 14}, {28, 0, 2, 16, 2, 14}, {30, 0, 4, 16, 2, 14}, {28, 16, 6, 16, 2, 14}
	};

	/** Same, for the mooshroom: the snout became a box, its front goes back to the face. The rest did not move. */
	private static final int[][] MOOSHROOM_PARTS = {{0, 0, 0, 0, 64, 32}, {2, 34, 7, 11, 6, 3}};

	/** Same, for the magma cube. Each of its 8 slices has its own place now, they were over each other. */
	private static final int[][] MAGMA_CUBE_PARTS = {
			//Bottom of the lowest slice, top of the highest one and of the two that have their own place
			{48, 27, 16, 7, 8, 8}, {8, 0, 8, 0, 8, 8}, {8, 18, 32, 10, 16, 8}, {8, 27, 32, 19, 16, 8},
			//Sides, from the highest slice to the lowest one
			{0, 8, 0, 8, 32, 1}, {0, 17, 0, 9, 32, 1}, {0, 26, 24, 18, 32, 1}, {0, 35, 24, 27, 32, 1},
			{32, 8, 0, 12, 32, 1}, {32, 17, 0, 13, 32, 1}, {32, 26, 0, 14, 32, 1}, {32, 35, 0, 15, 32, 1},
			//Inside
			{24, 40, 0, 16, 16, 8}
	};

	/** Parts of a chest (lid, base and knob), as x and y in the texture, width, height and depth. */
	private static final int[][] CHEST_BOXES = {{0, 0, 14, 5, 14}, {0, 19, 14, 10, 14}, {0, 0, 2, 4, 1}};

	/** The same for each half of a double chest. */
	private static final int[][] CHEST_HALF_BOXES = {{0, 0, 15, 5, 14}, {0, 19, 15, 10, 14}, {0, 0, 1, 4, 1}};

	private ModernTextureImage() {
	}

	/**
	 * Newer versions store some textures as grayscale PNGs, which the game can't load correctly in 1.7.10. See {@link #read(byte[])}.
	 */
	static boolean isGrayscale(byte[] png) {
		return png.length > PNG_COLOR_TYPE_OFFSET && (png[PNG_COLOR_TYPE_OFFSET] == PNG_GRAYSCALE || png[PNG_COLOR_TYPE_OFFSET] == PNG_GRAYSCALE_ALPHA);
	}

	/**
	 * Reads a PNG as ARGB. Grayscale images need special care: {@link BufferedImage#getRGB} assumes their values are linear and brightens
	 * them, and Java 8 ignores their transparent color (tRNS chunk), so their raw values are used instead.
	 */
	static BufferedImage read(byte[] png) throws IOException {
		BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
		if (image == null) {
			throw new IOException("Not a valid PNG image");
		}
		int width = image.getWidth();
		int height = image.getHeight();
		BufferedImage argb = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

		boolean rawGray = image.getColorModel().getColorSpace().getType() == ColorSpace.TYPE_GRAY
				&& !(image.getColorModel() instanceof IndexColorModel) && image.getSampleModel().getSampleSize(0) == 8;
		if (!rawGray) {
			//Grayscale images with less than 8 bits are read as a palette with the right colors, but they lose their transparent color too
			int transparentIndex = isGrayscale(png) && image.getColorModel() instanceof IndexColorModel ? findTransparentGray(png) : -1;
			for (int y = 0; y < height; y++) {
				for (int x = 0; x < width; x++) {
					boolean transparent = transparentIndex >= 0 && image.getRaster().getSample(x, y, 0) == transparentIndex;
					argb.setRGB(x, y, transparent ? 0 : image.getRGB(x, y));
				}
			}
			return argb;
		}

		Raster raster = image.getRaster();
		boolean hasAlpha = raster.getNumBands() > 1;
		int transparentGray = hasAlpha ? -1 : findTransparentGray(png);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int gray = raster.getSample(x, y, 0);
				int alpha = hasAlpha ? raster.getSample(x, y, 1) : gray == transparentGray ? 0 : 255;
				argb.setRGB(x, y, alpha << 24 | gray << 16 | gray << 8 | gray);
			}
		}
		return argb;
	}

	/**
	 * Returns the gray value the tRNS chunk of a grayscale PNG marks as transparent, or -1 if there isn't one.
	 */
	private static int findTransparentGray(byte[] png) {
		int offset = PNG_FIRST_CHUNK_OFFSET;
		while (offset + 10 <= png.length) {
			int length = readInt(png, offset);
			int type = readInt(png, offset + 4);
			if (type == 0x74524E53) { // tRNS
				return (png[offset + 8] & 0xFF) << 8 | png[offset + 9] & 0xFF;
			}
			if (type == 0x49444154 || length < 0) { // IDAT, tRNS can only be before it
				return -1;
			}
			offset += length + 12;
		}
		return -1;
	}

	private static int readInt(byte[] data, int offset) {
		return (data[offset] & 0xFF) << 24 | (data[offset + 1] & 0xFF) << 16 | (data[offset + 2] & 0xFF) << 8 | data[offset + 3] & 0xFF;
	}

	static byte[] write(BufferedImage image) throws IOException {
		try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
			ImageIO.write(image, "png", os);
			return os.toByteArray();
		}
	}

	static BufferedImage rotate(BufferedImage image, boolean clockwise) {
		int width = image.getWidth();
		int height = image.getHeight();
		BufferedImage rotated = new BufferedImage(height, width, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (clockwise) {
					rotated.setRGB(height - 1 - y, x, image.getRGB(x, y));
				} else {
					rotated.setRGB(y, width - 1 - x, image.getRGB(x, y));
				}
			}
		}
		return rotated;
	}

	/**
	 * Puts images of the same size one below the other, which is how the frames of an animated texture are stored.
	 */
	static BufferedImage joinVertically(List<BufferedImage> images) {
		int width = images.get(0).getWidth();
		int height = images.get(0).getHeight();
		BufferedImage joined = new BufferedImage(width, height * images.size(), BufferedImage.TYPE_INT_ARGB);
		for (int i = 0; i < images.size(); i++) {
			joined.setRGB(0, height * i, width, height, images.get(i).getRGB(0, 0, width, height, null, 0, width), 0, width);
		}
		return joined;
	}

	static void tint(BufferedImage image, int color) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int argb = image.getRGB(x, y);
				int r = (argb >> 16 & 0xFF) * (color >> 16 & 0xFF) / 255;
				int g = (argb >> 8 & 0xFF) * (color >> 8 & 0xFF) / 255;
				int b = (argb & 0xFF) * (color & 0xFF) / 255;
				image.setRGB(x, y, argb & 0xFF000000 | r << 16 | g << 8 | b);
			}
		}
	}

	/**
	 * The opposite of {@link #tint}, for textures that 1.7.10 multiplies by a color which is part of the new ones.
	 */
	static void untint(BufferedImage image, int color) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int argb = image.getRGB(x, y);
				int r = Math.min(255, (argb >> 16 & 0xFF) * 255 / (color >> 16 & 0xFF));
				int g = Math.min(255, (argb >> 8 & 0xFF) * 255 / (color >> 8 & 0xFF));
				int b = Math.min(255, (argb & 0xFF) * 255 / (color & 0xFF));
				image.setRGB(x, y, argb & 0xFF000000 | r << 16 | g << 8 | b);
			}
		}
	}

	static void multiplyOpacity(BufferedImage image, int percent) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int argb = image.getRGB(x, y);
				image.setRGB(x, y, (argb >>> 24) * percent / 100 << 24 | argb & 0xFFFFFF);
			}
		}
	}

	static void fillGaps(BufferedImage image) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int argb = image.getRGB(x, y);
				image.setRGB(x, y, argb >>> 24 == 0 ? LEAVES_GAP_COLOR : argb | 0xFF000000);
			}
		}
	}

	/**
	 * Clears the pixels which are fully transparent in the given shape. The images may have different sizes.
	 */
	static void clearOutside(BufferedImage image, BufferedImage shape) {
		int width = image.getWidth();
		int height = image.getHeight();
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				if (shape.getRGB(x * shape.getWidth() / width, y * shape.getHeight() / height) >>> 24 == 0) {
					image.setRGB(x, y, 0);
				}
			}
		}
	}

	/**
	 * Signs became blocks with a normal model, so their texture has a new layout. Rearranges it to the layout {@link net.minecraft.client.model.ModelSign} uses.
	 */
	static BufferedImage toOldSignLayout(BufferedImage image) {
		return rearrange(image, NEW_SIGN_WIDTH, SIGN_PARTS);
	}

	static BufferedImage toOldMooshroomLayout(BufferedImage image) {
		return rearrange(image, MOB_WIDTH, MOOSHROOM_PARTS);
	}

	static BufferedImage toOldMagmaCubeLayout(BufferedImage image) {
		return rearrange(image, MOB_WIDTH, MAGMA_CUBE_PARTS);
	}

	/**
	 * The model of chests was turned upside down, so in the new texture the top and the bottom of each part are swapped, and so are the front and
	 * the back.
	 */
	static BufferedImage toOldChestLayout(BufferedImage image) {
		int scale = Math.max(1, image.getWidth() / OLD_WIDTH);
		BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int[] box : CHEST_BOXES) {
			copyChestPart(image, result, box, box[2], 0, 0, scale);
			copyChestSide(image, result, box, 0, 0, scale);
			copyChestSide(image, result, box, box[4] + box[2], box[4] + box[2], scale);
		}
		return result;
	}

	/**
	 * Double chests have a texture for each half now. This is one half of the old one, which has the same height and is twice as wide.
	 *
	 * @param right Which half, the right one is the first in the old texture
	 */
	static BufferedImage toOldDoubleChestLayout(BufferedImage image, boolean right) {
		int scale = Math.max(1, image.getWidth() / OLD_WIDTH);
		BufferedImage result = new BufferedImage(image.getWidth() * 2, image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int[] box : CHEST_HALF_BOXES) {
			int width = box[2];
			int depth = box[4];
			copyChestPart(image, result, box, width * 2, right ? 0 : width, right ? width : 0, scale);
			if (right) {
				copyChestSide(image, result, box, 0, 0, scale);
			} else {
				copyChestSide(image, result, box, depth + width, depth + width * 2, scale);
			}
		}
		return result;
	}

	/**
	 * Moves the top, the bottom, the front and the back of a part of a chest.
	 *
	 * @param oldWidth   Width of the part in the old texture
	 * @param offset     How far to the right the image goes in the old top, bottom and front
	 * @param backOffset The same for the back
	 */
	private static void copyChestPart(BufferedImage from, BufferedImage to, int[] box, int oldWidth, int offset, int backOffset, int scale) {
		int x = box[0];
		int y = box[1];
		int width = box[2];
		int height = box[3];
		int depth = box[4];
		copyFlipped(from, x + depth + width, y, to, x + depth + offset, y, width, depth, false, scale);
		copyFlipped(from, x + depth, y, to, x + depth + oldWidth + offset, y, width, depth, false, scale);
		copyFlipped(from, x + depth * 2 + width, y + depth, to, x + depth + offset, y + depth, width, height, true, scale);
		copyFlipped(from, x + depth, y + depth, to, x + depth * 2 + oldWidth + backOffset, y + depth, width, height, true, scale);
	}

	private static void copyChestSide(BufferedImage from, BufferedImage to, int[] box, int newX, int oldX, int scale) {
		int y = box[1] + box[4];
		copyFlipped(from, box[0] + newX, y, to, box[0] + oldX, y, box[4], box[3], true, scale);
	}

	/**
	 * The patterns of banners were white on black, and now they are transparent and have the shades of the cloth.
	 */
	static void toOldBannerMask(BufferedImage image) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				image.setRGB(x, y, 0xFF000000 | (image.getRGB(x, y) >>> 24) * 0x10101);
			}
		}
	}

	/**
	 * Copies a part of an image upside down, and also mirrored if asked.
	 */
	private static void copyFlipped(BufferedImage from, int fromX, int fromY, BufferedImage to, int toX, int toY, int width, int height, boolean mirror,
			int scale) {
		for (int y = 0; y < height * scale; y++) {
			for (int x = 0; x < width * scale; x++) {
				int argb = from.getRGB(fromX * scale + (mirror ? width * scale - 1 - x : x), (fromY + height) * scale - 1 - y);
				to.setRGB(toX * scale + x, toY * scale + y, argb);
			}
		}
	}

	/**
	 * Moves the parts of an image to an old texture of 64x32.
	 */
	private static BufferedImage rearrange(BufferedImage image, int newWidth, int[][] parts) {
		int scale = Math.max(1, image.getWidth() / newWidth);
		BufferedImage result = new BufferedImage(OLD_WIDTH * scale, OLD_WIDTH / 2 * scale, BufferedImage.TYPE_INT_ARGB);
		for (int[] part : parts) {
			for (int y = 0; y < part[5] * scale; y++) {
				for (int x = 0; x < part[4] * scale; x++) {
					result.setRGB(part[2] * scale + x, part[3] * scale + y, image.getRGB(part[0] * scale + x, part[1] * scale + y));
				}
			}
		}
		return result;
	}

	/**
	 * Puts an image in a part of another one, instead of what was there.
	 */
	static void replaceAt(BufferedImage base, BufferedImage image, int x, int y) {
		int width = image.getWidth();
		int height = image.getHeight();
		base.setRGB(x, y, width, height, image.getRGB(0, 0, width, height, null, 0, width), 0, width);
	}

	/**
	 * Resizes an image like the game does with buttons: the corners stay the same, and what is between them is cut or repeated.
	 */
	static BufferedImage resizeNineSlice(BufferedImage image, int width, int height, int border) {
		BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				result.setRGB(x, y, image.getRGB(getSliceSource(x, width, image.getWidth(), border), getSliceSource(y, height, image.getHeight(), border)));
			}
		}
		return result;
	}

	private static int getSliceSource(int position, int size, int sourceSize, int border) {
		if (position < border) {
			return position;
		}
		return position >= size - border ? sourceSize - size + position : border + (position - border) % (sourceSize - border * 2);
	}

	static void drawOver(BufferedImage base, BufferedImage image, int x, int y) {
		Graphics2D graphics = base.createGraphics();
		graphics.drawImage(image, x, y, null);
		graphics.dispose();
	}

	static void drawOver(BufferedImage base, BufferedImage image) {
		Graphics2D graphics = base.createGraphics();
		graphics.drawImage(image, 0, 0, base.getWidth(), base.getHeight(), null);
		graphics.dispose();
	}
}
