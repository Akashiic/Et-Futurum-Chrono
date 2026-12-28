package ganymedes01.etfuturum.client.gui.modern;

import com.google.common.collect.ImmutableMap;
import net.minecraft.util.StatCollector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Which arguments a command still needs. 1.7.10 only has a text for that, such as "/give &lt;player&gt; &lt;item&gt; [amount]", and the client
 * knows it for the commands of the game and of this mod.
 */
final class CommandUsage {

	private static final String[] PREFIXES = {"commands.etfuturum.", "commands."};
	private static final String SUFFIX = ".usage";
	/** The word between two ways to write the command, which is "OR" in English. */
	private static final Pattern ALTERNATIVE = Pattern.compile(" [^\\s<>\\[\\]|]+ (?=/)");
	private static final String REST = "...";
	private static final Pattern NOT_WORD = Pattern.compile("[<>\\[\\]|]+");
	/** Newer versions have only one argument for all three. */
	private static final Pattern LATER_COORDINATE = Pattern.compile("^[<\\[][yz]\\d*[>\\]]$");
	static final int WORD = -1;
	/** Commands whose text is not under their name. */
	private static final Map<String, String> KEYS = ImmutableMap.<String, String>builder()
			.put("toggledownfall", "downfall")
			.put("list", "players")
			.put("pardon", "unban")
			.put("ban-ip", "banip")
			.put("pardon-ip", "unbanip")
			.put("save-all", "save")
			.put("tell", "message")
			.put("msg", "message")
			.put("w", "message")
			.put("?", "help")
			.build();

	private static final CommandUsage NONE = new CommandUsage(Collections.emptyList(), 0);

	/** What can follow, each way on its own line */
	final List<String> lines;
	/** Where the argument that they begin with is in the text */
	final int position;

	private CommandUsage(List<String> lines, int position) {
		this.lines = lines;
		this.position = position;
	}

	/**
	 * @param text  Only what is before the cursor
	 * @param start Where the name of the command begins
	 */
	static CommandUsage find(String text, int start) {
		List<String> words = Arrays.asList(text.substring(start).split(" ", -1));
		int argument = words.size() - 1;
		String usage = argument < 1 ? null : getText(words);
		if (usage == null) {
			return NONE;
		}
		List<String> lines = new ArrayList<>();
		int position = getPosition(words, argument, start);
		for (String way : ALTERNATIVE.split(usage)) {
			List<String> parts = split(way);
			int part = Math.min(argument, parts.size() - 1);
			if (part < 1 || part < argument && !parts.get(part).contains(REST) || !fits(words, parts, part)) {
				continue;
			}
			String line = format(parts.subList(part, parts.size()));
			if (!lines.contains(line)) {
				lines.add(line);
				position = getPosition(words, part, start);
			}
		}
		return new CommandUsage(lines, position);
	}

	private static int getPosition(List<String> words, int index, int start) {
		int position = start;
		for (String word : words.subList(0, index)) {
			position += word.length() + 1;
		}
		return position;
	}

	/**
	 * @return Which argument each word of the text belongs to, starting at 0. The words that are part of the command have {@link #WORD}.
	 */
	static int[] getArguments(String text, int start) {
		List<String> words = Arrays.asList(text.substring(start).split(" ", -1));
		int[] arguments = new int[words.size()];
		arguments[0] = WORD;
		String usage = arguments.length < 2 ? null : getText(words);
		List<String> parts = Collections.emptyList();
		if (usage != null) {
			for (String way : ALTERNATIVE.split(usage)) {
				List<String> other = split(way);
				if (parts.isEmpty() || matches(words, other) && (!matches(words, parts) || parts.size() < words.size())) {
					parts = other;
				}
			}
		}
		int count = 0;
		for (int i = 1; i < arguments.length; i++) {
			String part = i < parts.size() ? parts.get(i) : "";
			if (part.isEmpty() && !parts.isEmpty() && parts.get(parts.size() - 1).contains(REST)) {
				arguments[i] = arguments[i - 1];
			} else if (!part.isEmpty() && isWord(part) && Arrays.asList(NOT_WORD.split(part)).contains(words.get(i))) {
				arguments[i] = WORD;
			} else if (i > 1 && LATER_COORDINATE.matcher(part).find()) {
				arguments[i] = arguments[i - 1];
			} else {
				arguments[i] = count++;
			}
		}
		return arguments;
	}

	private static boolean matches(List<String> words, List<String> parts) {
		for (int i = 1; i < Math.min(words.size(), parts.size()); i++) {
			if (isWord(parts.get(i)) && !Arrays.asList(NOT_WORD.split(parts.get(i))).contains(words.get(i))) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Commands like /scoreboard have a text for each of their parts.
	 */
	private static String getText(List<String> words) {
		String name = KEYS.getOrDefault(words.get(0), words.get(0));
		for (int length = words.size() - 1; length > 0; length--) {
			String key = String.join(".", words.subList(1, length));
			for (String prefix : PREFIXES) {
				String fullKey = prefix + name + (key.isEmpty() ? "" : "." + key) + SUFFIX;
				if (StatCollector.canTranslate(fullKey)) {
					return StatCollector.translateToLocal(fullKey);
				}
			}
		}
		return null;
	}

	/**
	 * Newer versions suggest the words that can be there, so they have no text for them.
	 */
	private static boolean isWord(String part) {
		char first = part.charAt(0);
		return first != '<' && first != '[' || part.indexOf('|') >= 0;
	}

	private static boolean fits(List<String> words, List<String> parts, int part) {
		for (int i = 1; i < part; i++) {
			char first = parts.get(i).charAt(0);
			if (first != '<' && first != '[' && !parts.get(i).equals(words.get(i))) {
				return false;
			}
		}
		return !isWord(parts.get(part));
	}

	private static String format(List<String> parts) {
		StringBuilder line = new StringBuilder();
		for (String part : parts) {
			if (part.startsWith(REST)) {
				continue;
			}
			part = part.replace(" " + REST, "").replace(REST, "");
			if (part.startsWith("<") && part.indexOf('|') >= 0) {
				part = "(" + part.substring(1, part.length() - 1) + ")";
			} else if (part.startsWith("[") && part.indexOf('|') < 0 && part.endsWith("]") && !part.startsWith("[<")) {
				part = "[<" + part.substring(1, part.length() - 1) + ">]";
			}
			line.append(line.length() == 0 ? "" : " ").append(part);
		}
		return line.toString();
	}

	/**
	 * The names of some arguments have spaces.
	 */
	private static List<String> split(String usage) {
		List<String> parts = new ArrayList<>();
		int depth = 0;
		int start = 0;
		for (int i = 0; i <= usage.length(); i++) {
			char character = i == usage.length() ? ' ' : usage.charAt(i);
			if (character == '<' || character == '[') {
				depth++;
			} else if (character == '>' || character == ']') {
				depth--;
			} else if (character == ' ' && (depth <= 0 || i == usage.length())) {
				if (i > start) {
					parts.add(usage.substring(start, i));
				}
				start = i + 1;
			}
		}
		return parts;
	}
}
