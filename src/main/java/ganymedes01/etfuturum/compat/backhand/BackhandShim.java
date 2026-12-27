package ganymedes01.etfuturum.compat.backhand;

import cpw.mods.fml.relauncher.FMLInjectionData;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.launchwrapper.Launch;
import org.apache.commons.io.IOUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Lets mods that support Backhand work with the off hand of this mod. They call classes of Backhand, which can't be in the jar of this mod:
 * If both mods are installed, those of the real one could be hidden. So they are here under other names, and only get the right ones if
 * Backhand is missing.
 */
public final class BackhandShim {

	private static final String SHIM_PACKAGE = "ganymedes01/etfuturum/compat/backhand/shim/";
	private static final String BACKHAND_PACKAGE = "xonin/backhand/";
	private static final String[] CLASSES = {"Backhand", "api/core/BackhandUtils", "api/core/IBackhandPlayer", "client/hooks/ItemRendererHooks"};

	static final List<String> PACKAGES = Collections.unmodifiableList(Arrays.asList("xonin.backhand", "xonin.backhand.api.core", "xonin.backhand.client.hooks"));

	private static final int CLASS_HEADER_SIZE = 8;

	private BackhandShim() {
	}

	/**
	 * To be called before any mod is found.
	 *
	 * @return If the classes are there now
	 */
	public static boolean install() {
		try {
			File jar = File.createTempFile("etfuturum-offhand", ".jar");
			jar.deleteOnExit();
			try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(jar))) {
				for (String name : CLASSES) {
					zip.putNextEntry(new ZipEntry(BACKHAND_PACKAGE + name + ".class"));
					zip.write(rename(read(SHIM_PACKAGE + name + ".class")));
					zip.closeEntry();
				}
			}
			Launch.classLoader.addURL(jar.toURI().toURL());
			FMLInjectionData.containers.add(BackhandContainer.class.getName());
			return true;
		} catch (IOException e) {
			Logger.error("Mods that support Backhand won't know about the off hand: " + e);
			return false;
		}
	}

	private static byte[] read(String path) throws IOException {
		try (InputStream in = BackhandShim.class.getClassLoader().getResourceAsStream(path)) {
			if (in == null) {
				throw new FileNotFoundException(path);
			}
			return IOUtils.toByteArray(in);
		}
	}

	/**
	 * Changes the package in all texts of the constant pool, where class names and descriptors are. Nothing else in a class file depends on
	 * how long those are.
	 */
	private static byte[] rename(byte[] classFile) throws IOException {
		DataInputStream in = new DataInputStream(new ByteArrayInputStream(classFile));
		ByteArrayOutputStream bytes = new ByteArrayOutputStream(classFile.length);
		DataOutputStream out = new DataOutputStream(bytes);
		copy(in, out, CLASS_HEADER_SIZE);
		int count = in.readUnsignedShort();
		out.writeShort(count);
		for (int i = 1; i < count; i++) {
			int tag = in.readUnsignedByte();
			out.writeByte(tag);
			switch (tag) {
				case 1 -> out.writeUTF(in.readUTF().replace(SHIM_PACKAGE, BACKHAND_PACKAGE));
				case 3, 4, 9, 10, 11, 12, 17, 18 -> copy(in, out, 4);
				case 5, 6 -> {
					copy(in, out, 8);
					//Long and double take two entries
					i++;
				}
				case 7, 8, 16, 19, 20 -> copy(in, out, 2);
				case 15 -> copy(in, out, 3);
				default -> throw new IOException("Unknown constant " + tag);
			}
		}
		IOUtils.copy(in, out);
		return bytes.toByteArray();
	}

	private static void copy(DataInputStream in, DataOutputStream out, int length) throws IOException {
		byte[] bytes = new byte[length];
		in.readFully(bytes);
		out.write(bytes);
	}
}
