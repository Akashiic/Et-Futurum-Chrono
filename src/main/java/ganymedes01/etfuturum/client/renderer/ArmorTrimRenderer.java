package ganymedes01.etfuturum.client.renderer;

import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.trim.ArmorTrim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Draws the trims over the armor and over its icon. Their textures have the colors of a palette, which are replaced with the ones of the material.
 */
public final class ArmorTrimRenderer implements IResourceManagerReloadListener {

	private static final String PALETTES = "textures/palettes/";
	private static final String TRIMS = "textures/trims/";
	private static final String[] ICONS = {"helmet", "chestplate", "leggings", "boots"};
	private static final int LEGGINGS = 2;
	/** Null if the texture couldn't be made. */
	private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

	/**
	 * @param pass The render pass of the armor, 0 is the helmet
	 * @return If there is a trim to draw, of which the texture is now bound
	 */
	public static boolean bindTexture(EntityLivingBase entity, int pass) {
		ItemStack stack = pass < 4 ? entity.getEquipmentInSlot(4 - pass) : null;
		ArmorTrim trim = ArmorTrim.get(stack);
		if (trim == null) {
			return false;
		}
		String folder = pass == LEGGINGS ? "entity/humanoid_leggings/" : "entity/humanoid/";
		ResourceLocation texture = getTexture(folder + trim.pattern.name, trim, stack.getItem());
		if (texture == null) {
			return false;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		GL11.glColor4f(1, 1, 1, 1);
		return true;
	}

	public static void renderIcon(ItemStack stack, int x, int y, float z) {
		ArmorTrim trim = ArmorTrim.get(stack);
		int type = trim == null ? 0 : ((ItemArmor) stack.getItem()).armorType;
		if (trim == null || type >= ICONS.length) {
			return;
		}
		ResourceLocation texture = getTexture("items/" + ICONS[type] + "_trim", trim, stack.getItem());
		if (texture == null) {
			return;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1, 1, 1, 1);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(x, y + 16, z, 0, 1);
		tessellator.addVertexWithUV(x + 16, y + 16, z, 1, 1);
		tessellator.addVertexWithUV(x + 16, y, z, 1, 0);
		tessellator.addVertexWithUV(x, y, z, 0, 0);
		tessellator.draw();
		GL11.glPopAttrib();
	}

	private static ResourceLocation getTexture(String name, ArmorTrim trim, Item armor) {
		String palette = trim.material.name + (trim.material.isDarkerOn(armor) ? "_darker" : "");
		String key = name + "/" + palette;
		if (!TEXTURES.containsKey(key)) {
			TEXTURES.put(key, createTexture(name, palette));
		}
		return TEXTURES.get(key);
	}

	private static ResourceLocation createTexture(String name, String palette) {
		try {
			BufferedImage image = read(TRIMS + name);
			BufferedImage from = read(PALETTES + "trim_base");
			BufferedImage to = read(PALETTES + "trim/" + palette);
			Map<Integer, Integer> colors = new HashMap<>();
			for (int i = 0; i < Math.min(from.getWidth(), to.getWidth()); i++) {
				colors.put(from.getRGB(i, 0) & 0xFFFFFF, to.getRGB(i, 0) & 0xFFFFFF);
			}
			BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
			for (int x = 0; x < image.getWidth(); x++) {
				for (int y = 0; y < image.getHeight(); y++) {
					int color = image.getRGB(x, y);
					result.setRGB(x, y, color & 0xFF000000 | colors.getOrDefault(color & 0xFFFFFF, color & 0xFFFFFF));
				}
			}
			return Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("etfuturum_trim", new DynamicTexture(result));
		} catch (IOException e) {
			Logger.error("Could not make the texture of an armor trim: " + e);
			return null;
		}
	}

	private static BufferedImage read(String name) throws IOException {
		try (InputStream stream = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(name + ".png")).getInputStream()) {
			return ImageIO.read(stream);
		}
	}

	@Override
	public void onResourceManagerReload(IResourceManager manager) {
		for (ResourceLocation texture : TEXTURES.values()) {
			if (texture != null) {
				Minecraft.getMinecraft().getTextureManager().deleteTexture(texture);
			}
		}
		TEXTURES.clear();
	}
}
