package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.SaveFormatOld;
import org.lwjgl.Sys;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * The folders of the worlds and of their backups.
 */
public final class WorldFiles {

	private static final String LOCK_FILE = "session.lock";

	private WorldFiles() {
	}

	/**
	 * @return Null when the worlds are not in folders
	 */
	public static File getFolder(String world) {
		ISaveFormat saves = Minecraft.getMinecraft().getSaveLoader();
		return saves instanceof SaveFormatOld ? new File(((SaveFormatOld) saves).savesDirectory, world) : null;
	}

	public static File getBackupsFolder() {
		return new File(Minecraft.getMinecraft().mcDataDir, "backups");
	}

	/**
	 * Writes all the files of the world in a compressed one.
	 *
	 * @return The size of the backup, in bytes
	 */
	public static long backUp(File world) throws IOException {
		Path folder = world.toPath();
		Path backups = getBackupsFolder().toPath();
		Files.createDirectories(backups);
		String name = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date()) + "_" + world.getName();
		Path backup = backups.resolve(name + ".zip");
		for (int i = 1; Files.exists(backup); i++) {
			backup = backups.resolve(name + " (" + i + ").zip");
		}
		boolean isDone = false;
		try (ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(backup))) {
			Files.walkFileTree(folder, new SimpleFileVisitor<Path>() {
				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
					if (!file.endsWith(LOCK_FILE)) {
						output.putNextEntry(new ZipEntry(world.getName() + "/" + folder.relativize(file).toString().replace('\\', '/')));
						Files.copy(file, output);
						output.closeEntry();
					}
					return FileVisitResult.CONTINUE;
				}
			});
			isDone = true;
		} finally {
			if (!isDone) {
				//Half of a world is not a backup
				Files.deleteIfExists(backup);
			}
		}
		return Files.size(backup);
	}

	/**
	 * Shows it in the program of the system that does that.
	 */
	public static void open(File folder) {
		String path = folder.getAbsolutePath();
		try {
			if (Util.getOSType() == Util.EnumOS.OSX) {
				Runtime.getRuntime().exec(new String[] {"/usr/bin/open", path});
				return;
			}
			if (Util.getOSType() == Util.EnumOS.WINDOWS) {
				Runtime.getRuntime().exec(new String[] {"explorer.exe", path});
				return;
			}
			Desktop.getDesktop().browse(folder.toURI());
		} catch (Exception | LinkageError e) {
			Logger.error("Could not open the folder " + path + ": " + e);
			Sys.openURL("file://" + path);
		}
	}
}
