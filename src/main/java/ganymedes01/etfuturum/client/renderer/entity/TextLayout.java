package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * A text in lines. The game has something like it, but that one never ends if a line is not wide enough for a letter.
 */
class TextLayout {

	private static final char FORMAT = '\u00a7';
	private static final String COLORS = "0123456789abcdef";
	private static final String STYLES = "klmno";

	final List<String> lines = new ArrayList<>();
	final int[] widths;
	final int width;

	TextLayout(FontRenderer font, String text, int maxWidth) {
		split(font, text, maxWidth);
		widths = new int[lines.size()];
		int longest = 0;
		for (int i = 0; i < widths.length; i++) {
			widths[i] = font.getStringWidth(lines.get(i));
			longest = Math.max(longest, widths[i]);
		}
		width = longest;
	}

	private void split(FontRenderer font, String text, int maxWidth) {
		StringBuilder line = new StringBuilder();
		String format = "";
		String formatAtSpace = "";
		int space = -1;
		int lineWidth = 0;
		int letters = 0;
		int i = 0;
		while (i < text.length()) {
			char c = text.charAt(i);
			if (c == FORMAT) {
				if (i + 1 < text.length()) {
					format = addFormat(format, Character.toLowerCase(text.charAt(i + 1)));
					line.append(c).append(text.charAt(i + 1));
				}
				i += 2;
				continue;
			}
			if (c == '\n') {
				lines.add(line.toString());
				line = new StringBuilder(format);
				space = -1;
				lineWidth = 0;
				letters = 0;
				i++;
				continue;
			}
			int letterWidth = Math.max(0, font.getCharWidth(c)) + (format.indexOf('l') >= 0 ? 1 : 0);
			if (letters > 0 && lineWidth + letterWidth > maxWidth) {
				if (c == ' ') {
					lines.add(line.toString());
					line = new StringBuilder(format);
					i++;
				} else if (space >= 0) {
					lines.add(line.substring(0, space));
					line = new StringBuilder(formatAtSpace).append(line.substring(space + 1));
				} else {
					lines.add(line.toString());
					line = new StringBuilder(format);
				}
				space = -1;
				lineWidth = font.getStringWidth(line.toString());
				letters = lineWidth > 0 ? 1 : 0;
				continue;
			}
			if (c == ' ') {
				space = line.length();
				formatAtSpace = format;
			}
			line.append(c);
			lineWidth += letterWidth;
			letters++;
			i++;
		}
		if (letters > 0 || !lines.isEmpty()) {
			lines.add(line.toString());
		}
	}

	private static String addFormat(String format, char code) {
		if (code == 'r') {
			return "";
		} else if (COLORS.indexOf(code) >= 0) {
			return "" + FORMAT + code;
		} else if (STYLES.indexOf(code) >= 0 && format.indexOf(code) < 0) {
			return format + FORMAT + code;
		}
		return format;
	}
}
