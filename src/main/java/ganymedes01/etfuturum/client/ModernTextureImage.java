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

	/** Size of the sign texture before and after signs became blocks with a normal model. */
	private static final int OLD_SIGN_WIDTH = 64;
	private static final int NEW_SIGN_WIDTH = 32;
	/** Parts of the sign texture, as x and y in the new layout, x and y in the old layout, width and height. */
	private static final int[][] SIGN_PARTS = {
			//Board: top, bottom, west, front, east, back
			{0, 0, 2, 0, 24, 2}, {0, 28, 26, 0, 24, 2}, {24, 16, 0, 2, 2, 12}, {0, 2, 2, 2, 24, 12}, {24, 2, 26, 2, 2, 12}, {0, 16, 28, 2, 24, 12},
			//Stick: top, bottom, west, front, east, back
			{28, 0, 2, 14, 2, 2}, {28, 30, 4, 14, 2, 2}, {30, 16, 0, 16, 2, 14}, {28, 0, 2, 16, 2, 14}, {30, 0, 4, 16, 2, 14}, {28, 16, 6, 16, 2, 14}
	};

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
		int scale = Math.max(1, image.getWidth() / NEW_SIGN_WIDTH);
		BufferedImage result = new BufferedImage(OLD_SIGN_WIDTH * scale, OLD_SIGN_WIDTH / 2 * scale, BufferedImage.TYPE_INT_ARGB);
		for (int[] part : SIGN_PARTS) {
			for (int y = 0; y < part[5] * scale; y++) {
				for (int x = 0; x < part[4] * scale; x++) {
					result.setRGB(part[2] * scale + x, part[3] * scale + y, image.getRGB(part[0] * scale + x, part[1] * scale + y));
				}
			}
		}
		return result;
	}

	static void drawOver(BufferedImage base, BufferedImage image) {
		Graphics2D graphics = base.createGraphics();
		graphics.drawImage(image, 0, 0, base.getWidth(), base.getHeight(), null);
		graphics.dispose();
	}
}
