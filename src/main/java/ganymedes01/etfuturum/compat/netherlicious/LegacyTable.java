package ganymedes01.etfuturum.compat.netherlicious;

import ganymedes01.etfuturum.lib.Reference;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads what each block and item of Netherlicious becomes. The format is explained in the file.
 */
final class LegacyTable {

	private static final String FILE = "/assets/etfuturum/migration/netherlicious.txt";

	/** The rules of the blocks by the name Netherlicious registered them with, without its mod id. */
	final Map<String, Rule> blocks = new LinkedHashMap<>();
	/** The rules of all items, including the ones of the blocks. */
	final Map<String, Rule> items = new LinkedHashMap<>();

	LegacyTable() {
		InputStream stream = LegacyTable.class.getResourceAsStream(FILE);
		if (stream == null) {
			throw new IllegalStateException("Missing " + FILE);
		}
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			boolean readingItems = false;
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				if (line.startsWith("[")) {
					readingItems = line.equals("[items]");
					if (readingItems) {
						items.putAll(blocks);
					}
					continue;
				}
				String[] words = line.split(" +");
				if (readingItems) {
					items.put(words[0], new Rule(0, Arrays.copyOfRange(words, 1, words.length)));
				} else {
					blocks.put(words[0], new Rule(Integer.parseInt(words[1]), Arrays.copyOfRange(words, 2, words.length)));
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + FILE, e);
		}
	}

	static final class Rule {

		private static final int BLOCK_METAS = 16;

		private final int copiedBits;
		private final int[] first;
		private final int[] last;
		private final Target[] targets;

		private Rule(int copiedBits, String[] cases) {
			this.copiedBits = copiedBits;
			first = new int[cases.length];
			last = new int[cases.length];
			targets = new Target[cases.length];
			for (int i = 0; i < cases.length; i++) {
				String[] parts = cases[i].split("=", 2);
				if (parts[0].equals("*")) {
					last[i] = Integer.MAX_VALUE;
				} else {
					String[] range = parts[0].split("-");
					first[i] = Integer.parseInt(range[0]);
					last[i] = Integer.parseInt(range[range.length - 1]);
				}
				targets[i] = new Target(parts[1]);
			}
			if (last[cases.length - 1] != Integer.MAX_VALUE) {
				throw new IllegalArgumentException("The last case has to be *: " + Arrays.toString(cases));
			}
		}

		Target[] getTargets() {
			return targets;
		}

		Target getTarget(int meta) {
			int compared = meta & ~copiedBits;
			for (int i = 0; ; i++) {
				if (compared >= first[i] && compared <= last[i]) {
					return targets[i];
				}
			}
		}

		int getMeta(Target target, int meta) {
			return target.copiesMeta ? meta : target.meta | meta & copiedBits;
		}

		/**
		 * @return if some metadata of this block or item is still the same after the migration
		 */
		boolean hasLegacy() {
			for (Target target : targets) {
				if (target.type == Type.LEGACY) {
					return true;
				}
			}
			return false;
		}

		static int limitMeta(int meta) {
			return meta & BLOCK_METAS - 1;
		}
	}

	enum Type {
		REGISTERED, EGG, LEGACY, NONE
	}

	static final class Target {

		final Type type;
		/** The registry name with the mod id, or the name of the mob of an egg. */
		final String name;
		final int meta;
		final boolean copiesMeta;

		private Target(String text) {
			if (text.equals("legacy") || text.equals("none")) {
				type = text.equals("none") ? Type.NONE : Type.LEGACY;
				name = "";
				meta = 0;
				copiesMeta = true;
			} else if (text.startsWith("egg:")) {
				type = Type.EGG;
				name = text.substring("egg:".length());
				meta = 0;
				copiesMeta = false;
			} else {
				type = Type.REGISTERED;
				String[] parts = text.split("#");
				name = parts[0].contains(":") ? parts[0] : Reference.MOD_ID + ":" + parts[0];
				copiesMeta = parts[1].equals("=");
				meta = copiesMeta ? 0 : Integer.parseInt(parts[1]);
			}
		}
	}
}
