package ganymedes01.etfuturum.client.renderer.item;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.client.model.quad.ModernModels;
import ganymedes01.etfuturum.client.model.quad.ModernModels.GuiTransform;
import ganymedes01.etfuturum.client.model.quad.ModernModels.ModernModel;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.renderer.block.BlockQuadModelRenderer;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.world.ColorizerGrass;
import org.lwjgl.opengl.GL11;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws the blocks in inventories with the models that their items have in the newer version. Which item has which model is listed in
 * assets/etfuturum/modern_item_models.txt. The textures are the ones the blocks have in this version, so resource packs still change them.
 */
public final class ModernItemModels {

	private static final String LIST = "/assets/etfuturum/modern_item_models.txt";
	private static final String TEXTURE_PREFIX = "texture ";
	/** How large a block of one meter is in the matrix that vanilla prepares. */
	private static final double BLOCK_SCALE = 0.625D;
	private static final double PIXELS_PER_UNIT = 10;

	/** The names of the new items, by the name of the block and the damage. */
	private static final Map<String, String> ITEMS = new HashMap<>();
	private static final Map<String, String> TEXTURES = new HashMap<>();
	/** The models of each block by the damage. Null is stored for the ones that are drawn in the old way. */
	private static final Map<Block, Map<Integer, ItemModel>> MODELS = new HashMap<>();

	static {
		readList();
	}

	private ModernItemModels() {
	}

	private static void readList() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(ModernItemModels.class.getResourceAsStream(LIST), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] parts = line.split(" = ");
				if (line.startsWith(TEXTURE_PREFIX)) {
					TEXTURES.put(parts[0].substring(TEXTURE_PREFIX.length()), parts[1]);
				} else {
					ITEMS.put(parts[0], parts[1]);
				}
			}
		} catch (IOException e) {
			ModernModels.logFailure(e);
		}
	}

	/**
	 * Draws a block in the place where vanilla would, with its matrix and the texture of the blocks.
	 *
	 * @param useColor If the color of the block is used, or the one that is set already
	 * @return false if it has no new model, so that it has to be drawn in the old way
	 */
	public static boolean render(Block block, int damage, boolean useColor) {
		ItemModel model = getModel(block, damage);
		if (model == null) {
			return false;
		}
		TextureMap map = Minecraft.getMinecraft().getTextureMapBlocks();
		IIcon[] icons = new IIcon[model.textures.length];
		for (int i = 0; i < icons.length; i++) {
			icons[i] = map.getTextureExtry(model.textures[i]);
			if (icons[i] == null) {
				return false;
			}
		}

		GL11.glPushMatrix();
		//Undo the rotation for the old models
		GL11.glRotatef(45, 0, 1, 0);
		GL11.glRotatef(-30, 1, 0, 0);
		GuiTransform transform = model.transform;
		GL11.glTranslated(transform.translation[0] / PIXELS_PER_UNIT, transform.translation[1] / PIXELS_PER_UNIT, transform.translation[2] / PIXELS_PER_UNIT);
		GL11.glRotated(transform.rotation[0], 1, 0, 0);
		GL11.glRotated(transform.rotation[1], 0, 1, 0);
		GL11.glRotated(transform.rotation[2], 0, 0, 1);
		GL11.glScaled(transform.scale[0] / BLOCK_SCALE, transform.scale[1] / BLOCK_SCALE, transform.scale[2] / BLOCK_SCALE);
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		if (useColor) {
			boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
			GL11.glDisable(GL11.GL_LIGHTING);
			Tessellator tessellator = Tessellator.instance;
			tessellator.startDrawingQuads();
			for (ItemQuad quad : model.quads) {
				tessellator.setColorOpaque_I(quad.color);
				BlockQuadModelRenderer.addVertices(tessellator, quad.quad, icons[quad.quad.getIcon()], 0, 0, 0);
			}
			tessellator.draw();
			if (lighting) {
				GL11.glEnable(GL11.GL_LIGHTING);
			}
		} else {
			BlockQuadModelRenderer.drawModel(model.model, icon -> icons[icon]);
		}
		GL11.glPopMatrix();
		return true;
	}

	private static ItemModel getModel(Block block, int damage) {
		Map<Integer, ItemModel> models = MODELS.computeIfAbsent(block, key -> new HashMap<>());
		if (models.containsKey(damage)) {
			return models.get(damage);
		}
		ItemModel model = null;
		String item = ITEMS.get(Block.blockRegistry.getNameForObject(block) + " " + damage);
		if (item != null) {
			try {
				model = block instanceof BlockCopperGolemStatue statue ? loadStatue(statue) : load(item);
			} catch (IOException | RuntimeException e) {
				Logger.error("Could not read the model of the item " + item + ", it will have the old one: " + e);
			}
		}
		models.put(damage, model);
		return model;
	}

	/**
	 * It has no model file, and the game draws it with a part of the numbers in its code.
	 */
	private static ItemModel loadStatue(BlockCopperGolemStatue statue) {
		GuiTransform transform = new GuiTransform(new double[]{30, 45, 0}, new double[]{0, 2, 0}, new double[]{0.55D, 0.55D, 0.55D});
		return new ItemModel(statue.getItemModel().turned(0).translate(0, -8, 0), transform, new String[]{statue.getModelIcon(0, 0).getIconName()}, 0xFFFFFF);
	}

	private static ItemModel load(String item) throws IOException {
		JsonObject json = ModernModels.read("items/" + item).getAsJsonObject("model");
		if (!ModernModels.withoutDomain(json.get("type").getAsString()).equals("composite")) {
			return loadPart(json);
		}
		QuadModel quads = new QuadModel();
		ItemModel part = null;
		for (JsonElement element : json.getAsJsonArray("models")) {
			JsonObject partJson = element.getAsJsonObject();
			String[] textures = part == null ? null : part.textures;
			part = loadPart(partJson);
			if (part == null || textures != null && !Arrays.equals(textures, part.textures)) {
				return null;
			}
			if (partJson.has("transformation")) {
				transform(part.model, partJson.getAsJsonObject("transformation"));
			}
			quads.add(part.model);
		}
		return part == null ? null : new ItemModel(quads, part.transform, part.textures, 0xFFFFFF);
	}

	private static ItemModel loadPart(JsonObject json) throws IOException {
		ModernModel model = ModernModels.loadItem(ModernModels.withoutDomain(json.get("model").getAsString()));
		if (model == null || model.getGuiTransform() == null) {
			return null;
		}
		String[] textures = new String[model.getTextures().size()];
		TextureMap map = Minecraft.getMinecraft().getTextureMapBlocks();
		for (int i = 0; i < textures.length; i++) {
			textures[i] = findTexture(map, model.getTextures().get(i));
			if (textures[i] == null) {
				return null;
			}
		}
		int tint = 0xFFFFFF;
		if (json.has("tints")) {
			tint = readTint(json.getAsJsonArray("tints").get(0));
		}
		return new ItemModel(model.getQuads(), model.getGuiTransform(), textures, tint);
	}

	/**
	 * Only half a turn around the Y axis is known.
	 */
	private static void transform(QuadModel model, JsonObject json) {
		if (Math.abs(json.getAsJsonArray("left_rotation").get(1).getAsDouble()) == 1) {
			model.rotateY(180, 0, 0, false);
		}
		double[] translation = ModernModels.readNumbers(json.getAsJsonArray("translation"));
		model.translate(translation[0] * 16, translation[1] * 16, translation[2] * 16);
	}

	private static int readTint(JsonElement json) {
		JsonObject tint = json.getAsJsonObject();
		return switch (ModernModels.withoutDomain(tint.get("type").getAsString())) {
			case "constant" -> tint.get("value").getAsInt();
			case "grass" -> ColorizerGrass.getGrassColor(tint.get("temperature").getAsDouble(), tint.get("downfall").getAsDouble());
			default -> throw new IllegalArgumentException("Unknown tint: " + tint);
		};
	}

	private static String findTexture(TextureMap map, String modernName) {
		String name = modernName.startsWith("block/") ? modernName.substring("block/".length()) : modernName;
		String[] names = {ModernBlockTexturesResourcePack.getBlockTextureNames().get(name), TEXTURES.get(name), name};
		for (String candidate : names) {
			if (candidate != null && map.getTextureExtry(candidate) != null) {
				return candidate;
			}
		}
		Logger.debug("No block has the texture " + modernName);
		return null;
	}

	private static final class ItemModel {
		private final QuadModel model;
		/** Sorted from the back to the front, so that the ones in front are blended with the ones behind them. */
		private final List<ItemQuad> quads = new ArrayList<>();
		private final String[] textures;
		private final GuiTransform transform;

		private ItemModel(QuadModel model, GuiTransform transform, String[] textures, int tint) {
			this.model = model;
			this.textures = textures;
			this.transform = transform;
			for (QuadModel.Quad quad : this.model.getQuads()) {
				quads.add(new ItemQuad(quad, transform, quad.isTinted() ? tint : 0xFFFFFF));
			}
			quads.sort(Comparator.comparingDouble(quad -> quad.depth));
		}
	}

	private static final class ItemQuad {
		private final QuadModel.Quad quad;
		/** With the shade. OpenGL would make tinted sides too bright, because it limits the light only after it is multiplied by the color. */
		private final int color;
		private final double depth;

		private ItemQuad(QuadModel.Quad quad, GuiTransform transform, int tint) {
			this.quad = quad;
			//Turned sides are lit like the side that is closest to them
			double x = quad.getNormalX();
			double y = quad.getNormalY();
			double z = quad.getNormalZ();
			double largest = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) - 0.0001D;
			boolean isY = Math.abs(y) >= largest;
			boolean isZ = !isY && Math.abs(z) >= largest;
			double[] normal = rotate(isY || isZ ? 0 : x, isY ? y : 0, isZ ? z : 0, transform);
			float light = ItemLight.BLOCK.getShade(normal[0], -normal[1], normal[2]);
			color = shade(tint >> 16 & 255, light) << 16 | shade(tint >> 8 & 255, light) << 8 | shade(tint & 255, light);
			double depth = 0;
			for (int i = 0; i < 4; i++) {
				depth += rotate((quad.getX(i) - 8) * transform.scale[0], (quad.getY(i) - 8) * transform.scale[1], (quad.getZ(i) - 8) * transform.scale[2], transform)[2];
			}
			this.depth = depth;
		}

		private static int shade(int color, float light) {
			return (int) (color * light);
		}

		private static double[] rotate(double x, double y, double z, GuiTransform transform) {
			double[] position = rotate(x, y, transform.rotation[2]);
			x = position[0];
			y = position[1];
			position = rotate(z, x, transform.rotation[1]);
			z = position[0];
			x = position[1];
			position = rotate(y, z, transform.rotation[0]);
			return new double[]{x, position[0], position[1]};
		}

		private static double[] rotate(double first, double second, double degrees) {
			double sin = Math.sin(Math.toRadians(degrees));
			double cos = Math.cos(Math.toRadians(degrees));
			return new double[]{first * cos - second * sin, first * sin + second * cos};
		}
	}
}
