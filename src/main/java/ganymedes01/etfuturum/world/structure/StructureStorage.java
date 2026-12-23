package ganymedes01.etfuturum.world.structure;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraftforge.common.DimensionManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.regex.Pattern;

/**
 * The structures that were saved in this world, in the folder {@code structures}.
 */
public final class StructureStorage {

	public static final int MAX_NAME_LENGTH = 128;
	private static final Pattern VALID_NAME = Pattern.compile("([a-z0-9_-]+:)?[a-z0-9_-]+(\\.[a-z0-9_-]+)*(/[a-z0-9_-]+(\\.[a-z0-9_-]+)*)*");

	private StructureStorage() {
	}

	/**
	 * The name becomes the name of a file, so it can not lead out of the folder.
	 */
	public static boolean isValidName(String name) {
		return name.length() <= MAX_NAME_LENGTH && VALID_NAME.matcher(name).matches();
	}

	private static File getFile(String name) {
		File root = DimensionManager.getCurrentSaveRootDirectory();
		return root == null || !isValidName(name) ? null : new File(new File(root, "structures"), name.replace(':', '/') + ".nbt");
	}

	/**
	 * @return The structure, or null if there is none with this name
	 */
	public static StructureTemplate load(String name) {
		File file = getFile(name);
		if (file == null || !file.isFile()) {
			return null;
		}
		try (InputStream stream = Files.newInputStream(file.toPath())) {
			return StructureTemplate.read(stream);
		} catch (IOException e) {
			Logger.error("Could not read the structure " + file + ": " + e);
			return null;
		}
	}

	/**
	 * @return If it was possible
	 */
	public static boolean save(String name, StructureTemplate template) {
		File file = getFile(name);
		if (file == null) {
			return false;
		}
		try {
			Files.createDirectories(file.toPath().getParent());
			try (OutputStream stream = Files.newOutputStream(file.toPath())) {
				template.write(stream);
			}
			return true;
		} catch (IOException e) {
			Logger.error("Could not save the structure " + file + ": " + e);
			return false;
		}
	}
}
