package ganymedes01.etfuturum.client.model.quad;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraftforge.common.util.ForgeDirection;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads the block models of {@link ganymedes01.etfuturum.lib.Reference#MODERN_TEXTURES_VERSION}, from the same jar as the textures.
 */
@SideOnly(Side.CLIENT)
public final class ModernModels {

	private static final ForgeDirection[] SIDES = ForgeDirection.VALID_DIRECTIONS;

	private ModernModels() {
	}

	/**
	 * A model with the names of its textures. The number of an icon in the quads is the index in the textures. It is the name of the variable,
	 * such as #pane, if the model does not say which texture it is.
	 */
	public static class ModernModel {
		private final QuadModel quads;
		private final List<String> textures;
		private final Map<String, DisplayTransform> displays;

		private ModernModel(QuadModel quads, List<String> textures, Map<String, DisplayTransform> displays) {
			this.quads = quads;
			this.textures = textures;
			this.displays = displays;
		}

		public QuadModel getQuads() {
			return quads;
		}

		public List<String> getTextures() {
			return textures;
		}

		/**
		 * @return How the item of the block is turned, with the names of the places where it is shown. Empty if the model does not say it.
		 */
		public Map<String, DisplayTransform> getDisplays() {
			return displays;
		}
	}

	/**
	 * The rotation is in degrees and the translation in pixels. Everything is in the order x, y and z.
	 */
	public static class DisplayTransform {
		public final double[] rotation;
		public final double[] translation;
		public final double[] scale;

		public DisplayTransform(double[] rotation, double[] translation, double[] scale) {
			this.rotation = rotation;
			this.translation = translation;
			this.scale = scale;
		}

		private DisplayTransform(JsonObject json) {
			rotation = json.has("rotation") ? readNumbers(json.getAsJsonArray("rotation")) : new double[3];
			translation = json.has("translation") ? readNumbers(json.getAsJsonArray("translation")) : new double[3];
			scale = json.has("scale") ? readNumbers(json.getAsJsonArray("scale")) : new double[]{1, 1, 1};
		}
	}

	/**
	 * @param name      Name in the folder models/block
	 * @param rotationX Like in the files for the block states: 0, 90, 180 or 270
	 * @param rotationY The same
	 */
	public static ModernModel load(String name, int rotationX, int rotationY) throws IOException {
		return load(name, rotationX, rotationY, true);
	}

	/**
	 * @param culledFaces If it has the faces that are not rendered when something is in front of them
	 */
	public static ModernModel load(String name, int rotationX, int rotationY, boolean culledFaces) throws IOException {
		return loadFile("block/" + name, rotationX, rotationY, culledFaces);
	}

	/**
	 * Loads the model that an item has.
	 *
	 * @param name Name in the folder models
	 * @return null if the item is flat
	 */
	public static ModernModel loadItem(String name) throws IOException {
		return loadFile(name, 0, 0, true);
	}

	private static ModernModel loadFile(String name, int rotationX, int rotationY, boolean culledFaces) throws IOException {
		Map<String, String> variables = new HashMap<>();
		JsonArray elements = null;
		Map<String, DisplayTransform> displays = new HashMap<>();
		for (String file = name; file != null; ) {
			if (file.startsWith("builtin/")) {
				return null;
			}
			JsonObject json = read("models/" + file);
			if (json.has("textures")) {
				for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("textures").entrySet()) {
					JsonElement texture = entry.getValue();
					variables.putIfAbsent("#" + entry.getKey(), withoutDomain((texture.isJsonObject() ? texture.getAsJsonObject().get("sprite") : texture).getAsString()));
				}
			}
			if (elements == null && json.has("elements")) {
				elements = json.getAsJsonArray("elements");
			}
			readDisplays(json, displays);
			file = json.has("parent") ? withoutDomain(json.get("parent").getAsString()) : null;
		}
		if (elements == null) {
			throw new IOException("The model " + name + " has no elements");
		}

		QuadModel model = new QuadModel();
		List<String> textures = new ArrayList<>();
		for (JsonElement element : elements) {
			model.add(readElement(element.getAsJsonObject(), variables, textures, culledFaces));
		}
		if (rotationX != 0) {
			model.rotateX(-rotationX, 8, 8);
		}
		return new ModernModel(model.turned(rotationY / 90), textures, displays);
	}

	/**
	 * Reads only how an item is turned, for the ones that are not drawn with the model.
	 *
	 * @param name Name in the folder models
	 */
	public static Map<String, DisplayTransform> loadDisplays(String name) throws IOException {
		Map<String, DisplayTransform> displays = new HashMap<>();
		for (String file = name; file != null && !file.startsWith("builtin/"); ) {
			JsonObject json = read("models/" + file);
			readDisplays(json, displays);
			file = json.has("parent") ? withoutDomain(json.get("parent").getAsString()) : null;
		}
		return displays;
	}

	private static void readDisplays(JsonObject json, Map<String, DisplayTransform> displays) {
		if (json.has("display")) {
			JsonObject display = json.getAsJsonObject("display");
			for (Map.Entry<String, JsonElement> entry : display.entrySet()) {
				DisplayTransform transform = new DisplayTransform(entry.getValue().getAsJsonObject());
				displays.putIfAbsent(entry.getKey(), transform);
				//Without its own transform the left hand uses the one of the right hand, and not the one of the parent
				String leftHand = entry.getKey().replace("_righthand", "_lefthand");
				if (!display.has(leftHand)) {
					displays.putIfAbsent(leftHand, transform);
				}
			}
		}
	}

	/**
	 * @param file Name in the folder assets/minecraft, without the file extension
	 */
	public static JsonObject read(String file) throws IOException {
		try (Reader reader = new InputStreamReader(ModernBlockTexturesResourcePack.openModernJson(file), StandardCharsets.UTF_8)) {
			return new JsonParser().parse(reader).getAsJsonObject();
		} catch (RuntimeException e) {
			throw new IOException("Could not read " + file, e);
		}
	}

	public static String withoutDomain(String name) {
		return name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
	}

	private static QuadModel readElement(JsonObject element, Map<String, String> variables, List<String> textures, boolean culledFaces) {
		double[] from = readNumbers(element.getAsJsonArray("from"));
		double[] to = readNumbers(element.getAsJsonArray("to"));
		QuadModel model = new QuadModel();
		JsonObject faces = element.getAsJsonObject("faces");
		for (ForgeDirection side : SIDES) {
			JsonElement json = faces.get(side.name().toLowerCase(Locale.ROOT));
			if (json == null || !culledFaces && json.getAsJsonObject().has("cullface")) {
				continue;
			}
			JsonObject face = json.getAsJsonObject();
			String texture = face.get("texture").getAsString();
			if (variables.containsKey("#" + texture)) {
				texture = "#" + texture;
			}
			while (variables.containsKey(texture)) {
				texture = variables.get(texture);
			}
			if (!textures.contains(texture)) {
				textures.add(texture);
			}
			double[] uv = face.has("uv") ? readNumbers(face.getAsJsonArray("uv")) : getDefaultUV(side, from, to);
			int rotation = face.has("rotation") ? face.get("rotation").getAsInt() / 90 : 0;
			QuadModel quad = new QuadModel().face(side, from[0], from[1], from[2], to[0], to[1], to[2], textures.indexOf(texture), uv[0], uv[1], uv[2], uv[3], rotation);
			model.add(face.has("tintindex") ? quad.tinted() : quad);
		}
		if (element.has("rotation")) {
			rotate(model, element.getAsJsonObject("rotation"));
		}
		if (element.has("shade_direction_override")) {
			model.unshaded();
		}
		if (element.has("light_emission") && element.get("light_emission").getAsInt() > 0) {
			model.emissive();
		}
		return model;
	}

	private static void rotate(QuadModel model, JsonObject rotation) {
		double[] origin = readNumbers(rotation.getAsJsonArray("origin"));
		double angle = rotation.get("angle").getAsDouble();
		boolean rescale = rotation.has("rescale") && rotation.get("rescale").getAsBoolean();
		switch (rotation.get("axis").getAsString()) {
			case "x" -> {
				model.rotateX(angle, origin[1], origin[2]);
				if (rescale) {
					double scale = 1 / Math.cos(Math.toRadians(angle));
					model.stretch(1, scale, scale, origin[0], origin[1], origin[2]);
				}
			}
			case "y" -> model.rotateY(angle, origin[0], origin[2], rescale);
			default -> {
				model.rotateZ(angle, origin[0], origin[1]);
				if (rescale) {
					double scale = 1 / Math.cos(Math.toRadians(angle));
					model.stretch(scale, scale, 1, origin[0], origin[1], origin[2]);
				}
			}
		}
	}

	private static double[] getDefaultUV(ForgeDirection side, double[] from, double[] to) {
		return switch (side) {
			case DOWN -> new double[]{from[0], 16 - to[2], to[0], 16 - from[2]};
			case UP -> new double[]{from[0], from[2], to[0], to[2]};
			case NORTH -> new double[]{16 - to[0], 16 - to[1], 16 - from[0], 16 - from[1]};
			case SOUTH -> new double[]{from[0], 16 - to[1], to[0], 16 - from[1]};
			case WEST -> new double[]{from[2], 16 - to[1], to[2], 16 - from[1]};
			default -> new double[]{16 - to[2], 16 - to[1], 16 - from[2], 16 - from[1]};
		};
	}

	public static double[] readNumbers(JsonArray array) {
		double[] numbers = new double[array.size()];
		for (int i = 0; i < numbers.length; i++) {
			numbers[i] = array.get(i).getAsDouble();
		}
		return numbers;
	}

	public static void logFailure(Throwable e) {
		Logger.error("Could not read the block models of the newer version, some blocks will have the old shape: " + e);
	}
}
