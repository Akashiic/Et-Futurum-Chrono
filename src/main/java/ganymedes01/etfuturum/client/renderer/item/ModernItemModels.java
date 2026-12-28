package ganymedes01.etfuturum.client.renderer.item;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.model.quad.ModernModels;
import ganymedes01.etfuturum.client.model.quad.ModernModels.DisplayTransform;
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
import org.lwjgl.opengl.GL12;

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
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * Draws the blocks in inventories, hands and frames and on the ground with the models that their items have in the newer version. Which item has which model is listed in
 * assets/etfuturum/modern_item_models.txt. The textures are the ones the blocks have in this version, so resource packs still change them.
 */
public final class ModernItemModels {

	private static final String LIST = "/assets/etfuturum/modern_item_models.txt";
	private static final String TEXTURE_PREFIX = "texture ";
	/** How large a block of one meter is in the matrix that vanilla prepares. */
	private static final double BLOCK_SCALE = 0.625D;
	private static final double PIXELS_PER_UNIT = 10;
	private static final int RENDER_TYPE_CHEST = 22;
	private static final int CHEST_HEIGHT = 14;
	private static final DisplayTransform NO_TRANSFORM = new DisplayTransform(new double[3], new double[3], new double[]{1, 1, 1});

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
		IIcon[] icons = model == null || model.model == null ? null : model.getIcons();
		if (icons == null) {
			return false;
		}

		GL11.glPushMatrix();
		//Undo the rotation for the old models
		GL11.glRotatef(45, 0, 1, 0);
		GL11.glRotatef(-30, 1, 0, 0);
		DisplayTransform transform = model.transform;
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

	/**
	 * Where a block is shown, if it isn't in a slot.
	 */
	public enum Place {
		/** The matrix has all the transforms already, see HandPlacer. */
		FIRST_PERSON(null),
		THIRD_PERSON("thirdperson_righthand"),
		HEAD("head"),
		GROUND("ground"),
		FRAME("fixed");

		private final String display;

		Place(String display) {
			this.display = display;
		}

		/**
		 * Undoes what has been done to the block, up to where the newer version applies the transform of the model.
		 *
		 * @param scale How large dropped blocks and the ones in frames are
		 */
		private void moveFromOldPlace(ItemModel model, float scale) {
			switch (this) {
				case THIRD_PERSON -> HandTransforms.moveCenteredBlockToHand();
				case HEAD -> GL11.glRotatef(-90, 0, 1, 0);
				case GROUND -> {
					GL11.glScalef(1 / scale, 1 / scale, 1 / scale);
					GL11.glTranslated(0, 0.0625D - model.getFloor(), 0);
				}
				case FRAME -> HandTransforms.moveBlockToFrame(scale);
				default -> {
				}
			}
		}
	}

	/**
	 * @return How the newer version turns the block, or null if it has to be drawn in the old way
	 */
	public static Map<String, DisplayTransform> getDisplays(Block block, int damage) {
		ItemModel model = getModel(block, damage);
		return model == null ? null : model.displays;
	}

	/**
	 * Draws a block in the place where vanilla would, with its matrix and light and the texture of the blocks.
	 *
	 * @param scale    See {@link Place#moveFromOldPlace}
	 * @param original Draws the block in the old way
	 */
	public static void renderInWorld(Block block, int damage, Place place, float scale, Runnable original) {
		ItemModel model = getModel(block, damage);
		IIcon[] icons = model == null ? null : model.getIcons();
		if (icons == null) {
			original.run();
			return;
		}
		GL11.glPushMatrix();
		place.moveFromOldPlace(model, scale);
		if (place.display != null) {
			transform(model.displays.getOrDefault(place == Place.THIRD_PERSON && HandMirror.isMirrored() ? "thirdperson_lefthand" : place.display, NO_TRANSFORM), false);
		}
		draw(model, icons, original);
		GL11.glPopMatrix();
	}

	/**
	 * Draws a block around the origin.
	 *
	 * @param display  The name that the place has in the model file
	 * @param isLeft   If the numbers of the model are for the other hand
	 * @param original Draws the block in the old way
	 * @return false if it has no new model
	 */
	public static boolean renderDisplayed(Block block, int damage, String display, boolean isLeft, Runnable original) {
		ItemModel model = getModel(block, damage);
		IIcon[] icons = model == null ? null : model.getIcons();
		if (icons == null) {
			return false;
		}
		GL11.glPushMatrix();
		DisplayTransform transform = model.displays.getOrDefault(display, NO_TRANSFORM);
		if (display.equals("on_shelf")) {
			//They stand in the middle
			GL11.glTranslated(0, -model.shelfCenter, 0);
		}
		transform(transform, isLeft);
		draw(model, icons, original);
		GL11.glPopMatrix();
		return true;
	}

	private static void transform(DisplayTransform transform, boolean isLeft) {
		int side = isLeft ? -1 : 1;
		GL11.glTranslated(side * transform.translation[0] / 16, transform.translation[1] / 16, transform.translation[2] / 16);
		GL11.glRotated(transform.rotation[0], 1, 0, 0);
		GL11.glRotated(side * transform.rotation[1], 0, 1, 0);
		GL11.glRotated(side * transform.rotation[2], 0, 0, 1);
		GL11.glScaled(transform.scale[0], transform.scale[1], transform.scale[2]);
	}

	private static void draw(ItemModel model, IIcon[] icons, Runnable original) {
		if (model.model == null) {
			//The old model looks to another side
			GL11.glRotatef(-90, 0, 1, 0);
			original.run();
		} else {
			HandMirror.drawUnmirrored(() -> {
				boolean rescale = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
				GL11.glEnable(GL12.GL_RESCALE_NORMAL);
				GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
				for (ItemQuad quad : model.quads) {
					quad.limitLight();
				}
				Tessellator tessellator = Tessellator.instance;
				tessellator.startDrawingQuads();
				for (ItemQuad quad : model.quads) {
					tessellator.setColorOpaque_I(quad.limitedTint);
					tessellator.setNormal(quad.normalX, quad.normalY, quad.normalZ);
					BlockQuadModelRenderer.addVertices(tessellator, quad.quad, icons[quad.quad.getIcon()], 0, 0, 0);
				}
				tessellator.draw();
				GL11.glTranslatef(0.5F, 0.5F, 0.5F);
				GL11.glColor4f(1, 1, 1, 1);
				if (!rescale) {
					GL11.glDisable(GL12.GL_RESCALE_NORMAL);
				}
			});
		}
	}

	private static ItemModel getModel(Block block, int damage) {
		Map<Integer, ItemModel> models = MODELS.computeIfAbsent(block, key -> new HashMap<>());
		if (models.containsKey(damage)) {
			return models.get(damage);
		}
		ItemModel model = null;
		String item = ITEMS.get(Block.blockRegistry.getNameForObject(block) + " " + damage);
		if (item == null && block.getRenderType() == RENDER_TYPE_CHEST) {
			model = loadChest();
		} else if (item != null) {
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
	 * It has no block model, and is drawn in the old way.
	 */
	private static ItemModel loadChest() {
		try {
			return new ItemModel(null, ModernModels.loadDisplays("item/chest"), new String[0], 0xFFFFFF);
		} catch (IOException e) {
			ModernModels.logFailure(e);
			return null;
		}
	}

	/**
	 * Its model file says only how it is turned.
	 */
	private static ItemModel loadStatue(BlockCopperGolemStatue statue) throws IOException {
		return new ItemModel(statue.getItemModel().turned(2).translate(0, -8, 0).rotateZ(180, 8, 8), ModernModels.loadDisplays("item/template_copper_golem_statue"), new String[]{statue.getModelIcon(0, 0).getIconName()}, 0xFFFFFF);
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
		return part == null ? null : new ItemModel(quads, part.displays, part.textures, 0xFFFFFF);
	}

	private static ItemModel loadPart(JsonObject json) throws IOException {
		ModernModel model = ModernModels.loadItem(ModernModels.withoutDomain(json.get("model").getAsString()));
		if (model == null || model.getDisplays().isEmpty()) {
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
		return new ItemModel(model.getQuads(), model.getDisplays(), textures, tint);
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
		/** Null if it is drawn in the old way, but is turned like in the newer version. */
		private final QuadModel model;
		/** Sorted from the back to the front, so that the ones in front are blended with the ones behind them. */
		private final List<ItemQuad> quads = new ArrayList<>();
		private final String[] textures;
		private final double floor;
		private final double shelfCenter;
		private final DisplayTransform transform;
		private final Map<String, DisplayTransform> displays;

		private ItemModel(QuadModel model, Map<String, DisplayTransform> displays, String[] textures, int tint) {
			this.model = model;
			this.textures = textures;
			transform = displays.getOrDefault("gui", NO_TRANSFORM);
			this.displays = displays;
			if (model != null) {
				for (QuadModel.Quad quad : model.getQuads()) {
					quads.add(new ItemQuad(quad, transform, quad.isTinted() ? tint : 0xFFFFFF));
				}
				quads.sort(Comparator.comparingDouble(quad -> quad.depth));
			}
			floor = getLowest(displays.getOrDefault("ground", NO_TRANSFORM));
			DisplayTransform shelf = displays.getOrDefault("on_shelf", NO_TRANSFORM);
			shelfCenter = (getLowest(shelf) + getHighest(shelf)) / 2;
		}

		/**
		 * @return null if a texture is missing
		 */
		private IIcon[] getIcons() {
			TextureMap map = Minecraft.getMinecraft().getTextureMapBlocks();
			IIcon[] icons = new IIcon[textures.length];
			for (int i = 0; i < icons.length; i++) {
				icons[i] = map.getTextureExtry(textures[i]);
				if (icons[i] == null) {
					return null;
				}
			}
			return icons;
		}

		/**
		 * @return The height of the lowest point when it lies on the ground
		 */
		private double getFloor() {
			return floor;
		}

		private double getLowest(DisplayTransform transform) {
			return getHeights(transform).min().orElse(-8 * transform.scale[1] + transform.translation[1]) / 16;
		}

		private double getHighest(DisplayTransform transform) {
			return getHeights(transform).max().orElse((CHEST_HEIGHT - 8) * transform.scale[1] + transform.translation[1]) / 16;
		}

		private DoubleStream getHeights(DisplayTransform transform) {
			return quads.stream().flatMapToDouble(quad -> IntStream.range(0, 4).mapToDouble(i -> ItemQuad.rotate((quad.quad.getX(i) - 8) * transform.scale[0], (quad.quad.getY(i) - 8) * transform.scale[1],
					(quad.quad.getZ(i) - 8) * transform.scale[2], transform)[1] + transform.translation[1]));
		}
	}

	private static final class ItemQuad {
		private final QuadModel.Quad quad;
		/** With the shade. OpenGL would make tinted sides too bright, because it limits the light only after it is multiplied by the color. */
		private final int color;
		private final int tint;
		/** Changes with the matrix. */
		private int limitedTint;
		private final float normalX;
		private final float normalY;
		private final float normalZ;
		private final double depth;

		private ItemQuad(QuadModel.Quad quad, DisplayTransform transform, int tint) {
			this.quad = quad;
			//Turned sides are lit like the side that is closest to them
			double x = quad.getNormalX();
			double y = quad.getNormalY();
			double z = quad.getNormalZ();
			double largest = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) - 0.0001D;
			boolean isY = Math.abs(y) >= largest;
			boolean isZ = !isY && Math.abs(z) >= largest;
			normalX = isY || isZ ? 0 : (float) Math.signum(x);
			normalY = isY ? (float) Math.signum(y) : 0;
			normalZ = isZ ? (float) Math.signum(z) : 0;
			this.tint = tint;
			limitedTint = tint;
			double[] normal = rotate(normalX, normalY, normalZ, transform);
			float light = ItemLight.BLOCK.getShade(normal[0], -normal[1], normal[2]);
			color = shade(tint, light);
			double depth = 0;
			for (int i = 0; i < 4; i++) {
				depth += rotate((quad.getX(i) - 8) * transform.scale[0], (quad.getY(i) - 8) * transform.scale[1], (quad.getZ(i) - 8) * transform.scale[2], transform)[2];
			}
			this.depth = depth;
		}

		/**
		 * To be called in the matrix that is used to draw it, before the tessellator is started.
		 */
		private void limitLight() {
			if (tint != 0xFFFFFF) {
				limitedTint = shade(tint, ItemLight.getLimit(normalX, normalY, normalZ));
			}
		}

		private static int shade(int color, float light) {
			return (int) ((color >> 16 & 255) * light) << 16 | (int) ((color >> 8 & 255) * light) << 8 | (int) ((color & 255) * light);
		}

		private static double[] rotate(double x, double y, double z, DisplayTransform transform) {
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
