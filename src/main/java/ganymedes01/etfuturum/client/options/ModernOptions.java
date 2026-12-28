package ganymedes01.etfuturum.client.options;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * The file with the {@link ModernOption}s, which is next to the one of the game and looks like it.
 */
public final class ModernOptions {

	private static final String FILE = "optionsetfuturum.txt";

	private ModernOptions() {
	}

	private static File getFile() {
		return new File(Minecraft.getMinecraft().mcDataDir, FILE);
	}

	/**
	 * Without the menus that have the options, they stay as they are by default.
	 */
	public static void load() {
		ModernOption.SHOW_SUBTITLES.set(ConfigFunctions.enableSubtitles ? 1 : 0);
		File file = getFile();
		if (!ConfigFunctions.enableModernGuis || !file.isFile()) {
			return;
		}
		try {
			for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
				read(line);
			}
		} catch (IOException e) {
			Logger.warn("Could not read " + FILE + ": " + e);
		}
	}

	private static void read(String line) {
		int separator = line.indexOf(':');
		for (ModernOption option : ModernOption.values()) {
			if (separator > 0 && option.id.equals(line.substring(0, separator))) {
				try {
					option.set(Integer.parseInt(line.substring(separator + 1).trim()));
				} catch (NumberFormatException e) {
					Logger.warn("Skipping bad option: " + line);
				}
			}
		}
	}

	public static void save() {
		List<String> lines = new ArrayList<>();
		for (ModernOption option : ModernOption.values()) {
			lines.add(option.id + ":" + option.get());
		}
		try {
			Files.write(getFile().toPath(), lines, StandardCharsets.UTF_8);
		} catch (IOException e) {
			Logger.warn("Could not save " + FILE + ": " + e);
		}
	}
}
