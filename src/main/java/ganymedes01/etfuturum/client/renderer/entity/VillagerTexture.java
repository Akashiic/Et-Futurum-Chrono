package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * The skin of a villager with its clothes. What it wears on the head because of the biome is left out if the hat of its profession is there instead.
 */
class VillagerTexture extends AbstractTexture {

	private static final int SIZE = 64;
	/** Where the head, the hat and its rim are: x, y, width and height. */
	private static final int[][] HEAD_AREAS = {{0, 0, 64, 18}, {30, 47, 34, 17}};

	private final String skin;
	private final String biomeClothes;
	private final boolean isBiomeHatHidden;
	private final String[] professionClothes;

	VillagerTexture(String skin, String biomeClothes, boolean isBiomeHatHidden, String... professionClothes) {
		this.skin = skin;
		this.biomeClothes = biomeClothes;
		this.isBiomeHatHidden = isBiomeHatHidden;
		this.professionClothes = professionClothes;
	}

	@Override
	public void loadTexture(IResourceManager manager) throws IOException {
		deleteGlTexture();
		BufferedImage image = read(manager, skin);
		BufferedImage clothes = read(manager, biomeClothes);
		if (isBiomeHatHidden) {
			clearHead(clothes);
		}
		draw(clothes, image);
		for (String layer : professionClothes) {
			draw(read(manager, layer), image);
		}
		TextureUtil.uploadTextureImage(getGlTextureId(), image);
	}

	private static BufferedImage read(IResourceManager manager, String name) throws IOException {
		try (InputStream stream = manager.getResource(new ResourceLocation(LayeredTextures.getPath(name))).getInputStream()) {
			BufferedImage source = ImageIO.read(stream);
			BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
			draw(source, image);
			return image;
		}
	}

	/**
	 * Resource packs can have layers of different sizes.
	 */
	private static void draw(BufferedImage source, BufferedImage target) {
		Graphics2D graphics = target.createGraphics();
		graphics.drawImage(source, 0, 0, target.getWidth(), target.getHeight(), null);
		graphics.dispose();
	}

	private static void clearHead(BufferedImage image) {
		int scale = Math.max(image.getWidth() / SIZE, 1);
		Graphics2D graphics = image.createGraphics();
		graphics.setComposite(AlphaComposite.Clear);
		for (int[] area : HEAD_AREAS) {
			graphics.fillRect(area[0] * scale, area[1] * scale, area[2] * scale, area[3] * scale);
		}
		graphics.dispose();
	}
}
