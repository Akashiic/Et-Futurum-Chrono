package ganymedes01.etfuturum.core.utils.helpers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Text components that come from the NBT of an entity: either a text that is JSON, a text that is not, or the compounds and lists that newer versions use.
 * The result is safe to send to clients. It only has text, translate, with, extra and the styles, and can't become endless by translations inside of
 * translations.
 */
public final class TextComponents {

	public static final String EMPTY = "\"\"";

	private static final int MAX_LENGTH = 8192;
	private static final int MAX_DEPTH = 32;
	/** How many parts the text can have on the client. */
	private static final int MAX_PARTS = 4096;
	/** A translation can use the same argument several times. The server doesn't know the text, but there is none that does it more often. */
	private static final int ASSUMED_ARGUMENT_USES = 8;
	private static final String[] STYLES = {"bold", "italic", "underlined", "strikethrough", "obfuscated"};
	/** In the order of the formatting codes. */
	private static final int[] COLORS = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555,
			0xFF55FF, 0xFFFF55, 0xFFFFFF};

	private TextComponents() {
	}

	/**
	 * @return JSON, or null if it is not a valid text
	 */
	@Nullable
	public static String read(@Nullable NBTBase tag) {
		try {
			JsonElement json = tag instanceof NBTTagString string ? parse(string.func_150285_a_()) : fromNbt(tag, 0);
			JsonElement text = clean(json, 0);
			if (countParts(text) > MAX_PARTS) {
				return null;
			}
			String result = text.toString();
			return result.length() > MAX_LENGTH ? null : result;
		} catch (JsonParseException e) {
			return null;
		}
	}

	private static JsonElement parse(String text) {
		if (text.length() > MAX_LENGTH * 2) {
			throw new JsonParseException("Text is too long");
		}
		String trimmed = text.trim();
		if (trimmed.startsWith("{") || trimmed.startsWith("[") || trimmed.startsWith("\"")) {
			checkDepth(trimmed);
			try {
				return new JsonParser().parse(trimmed);
			} catch (JsonParseException e) {
				return new JsonPrimitive(text);
			}
		}
		return new JsonPrimitive(text);
	}

	private static void checkDepth(String json) {
		int depth = 0;
		for (int i = 0; i < json.length(); i++) {
			char c = json.charAt(i);
			if (c == '{' || c == '[') {
				depth++;
			} else if (c == '}' || c == ']') {
				depth--;
			}
			if (depth > MAX_DEPTH * 2) {
				throw new JsonParseException("Text is too deep");
			}
		}
	}

	private static JsonElement fromNbt(@Nullable NBTBase tag, int depth) {
		if (depth > MAX_DEPTH * 2) {
			throw new JsonParseException("Text is too deep");
		}
		if (tag instanceof NBTTagString string) {
			return new JsonPrimitive(string.func_150285_a_());
		} else if (tag instanceof NBTBase.NBTPrimitive number) {
			return new JsonPrimitive(number.func_150286_g());
		} else if (tag instanceof NBTTagCompound compound) {
			JsonObject object = new JsonObject();
			for (Object key : compound.func_150296_c()) {
				object.add((String) key, fromNbt(compound.getTag((String) key), depth + 1));
			}
			return object;
		} else if (tag instanceof NBTTagList list) {
			JsonArray array = new JsonArray();
			NBTTagList rest = (NBTTagList) list.copy();
			while (rest.tagCount() > 0) {
				array.add(fromNbt(rest.removeTag(0), depth + 1));
			}
			return array;
		}
		throw new JsonParseException("Not a text");
	}

	private static JsonElement clean(JsonElement json, int depth) {
		if (depth > MAX_DEPTH) {
			throw new JsonParseException("Text is too deep");
		}
		if (json.isJsonPrimitive()) {
			return new JsonPrimitive(json.getAsString());
		} else if (json.isJsonArray() && json.getAsJsonArray().size() > 0) {
			return cleanAll(json.getAsJsonArray(), depth);
		} else if (!json.isJsonObject()) {
			throw new JsonParseException("Not a text");
		}

		JsonObject source = json.getAsJsonObject();
		JsonObject result = new JsonObject();
		if (isPrimitive(source.get("text"))) {
			result.addProperty("text", source.get("text").getAsString());
		} else if (isPrimitive(source.get("translate"))) {
			result.addProperty("translate", source.get("translate").getAsString());
			JsonElement arguments = source.get("with");
			if (arguments != null && arguments.isJsonArray()) {
				result.add("with", cleanAll(arguments.getAsJsonArray(), depth));
			}
		} else {
			throw new JsonParseException("Neither a text nor a translation");
		}
		JsonElement extra = source.get("extra");
		if (extra != null && extra.isJsonArray() && extra.getAsJsonArray().size() > 0) {
			result.add("extra", cleanAll(extra.getAsJsonArray(), depth));
		}
		for (String style : STYLES) {
			if (isPrimitive(source.get(style))) {
				result.addProperty(style, isTrue(source.get(style).getAsJsonPrimitive()));
			}
		}
		if (isPrimitive(source.get("color"))) {
			EnumChatFormatting color = getColor(source.get("color").getAsString());
			if (color != null) {
				result.addProperty("color", color.getFriendlyName());
			}
		}
		return result;
	}

	private static JsonArray cleanAll(JsonArray source, int depth) {
		JsonArray result = new JsonArray();
		for (JsonElement element : source) {
			result.add(clean(element, depth + 1));
		}
		return result;
	}

	private static boolean isPrimitive(@Nullable JsonElement json) {
		return json != null && json.isJsonPrimitive();
	}

	private static boolean isTrue(JsonPrimitive value) {
		return value.isNumber() ? value.getAsDouble() != 0 : value.getAsBoolean();
	}

	/**
	 * This version only has 16 colors, so others become the one that is the most like them.
	 */
	@Nullable
	private static EnumChatFormatting getColor(String name) {
		if (!name.startsWith("#")) {
			EnumChatFormatting color = EnumChatFormatting.getValueByName(name);
			return color != null && color.isColor() ? color : null;
		}
		int rgb;
		try {
			rgb = Integer.parseInt(name.substring(1), 16);
		} catch (NumberFormatException e) {
			return null;
		}
		int best = 0;
		int bestDistance = Integer.MAX_VALUE;
		for (int i = 0; i < COLORS.length; i++) {
			int red = (rgb >> 16 & 255) - (COLORS[i] >> 16 & 255);
			int green = (rgb >> 8 & 255) - (COLORS[i] >> 8 & 255);
			int blue = (rgb & 255) - (COLORS[i] & 255);
			int distance = red * red + green * green + blue * blue;
			if (distance < bestDistance) {
				best = i;
				bestDistance = distance;
			}
		}
		return EnumChatFormatting.values()[best];
	}

	private static long countParts(JsonElement json) {
		long parts = 1;
		if (json.isJsonArray()) {
			for (JsonElement element : json.getAsJsonArray()) {
				parts += countParts(element);
			}
		} else if (json.isJsonObject()) {
			for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
				if (entry.getKey().equals("extra")) {
					parts += countParts(entry.getValue());
				} else if (entry.getKey().equals("with")) {
					String key = json.getAsJsonObject().get("translate").getAsString();
					parts += (key.chars().filter(c -> c == '%').count() + ASSUMED_ARGUMENT_USES) * countParts(entry.getValue());
				}
			}
		}
		return Math.min(parts, Integer.MAX_VALUE);
	}

	/**
	 * For clients, because it translates.
	 *
	 * @param json What {@link #read(NBTBase)} returned
	 * @return The text with formatting codes
	 */
	public static String format(String json) {
		StringBuilder text = new StringBuilder();
		try {
			IChatComponent component = IChatComponent.Serializer.func_150699_a/*jsonToComponent*/(json);
			int parts = 0;
			for (Object part : component) {
				if (++parts > MAX_PARTS || text.length() > MAX_LENGTH) {
					break;
				}
				String content = ((IChatComponent) part).getUnformattedTextForChat();
				if (!content.isEmpty()) {
					text.append(((IChatComponent) part).getChatStyle().getFormattingCode()).append(content).append(EnumChatFormatting.RESET);
				}
			}
		} catch (RuntimeException e) { //Translations with a wrong format throw this
			return text.toString();
		}
		return text.toString();
	}
}
