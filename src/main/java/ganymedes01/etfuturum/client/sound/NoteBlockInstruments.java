package ganymedes01.etfuturum.client.sound;

import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Which instrument a note block has above which block. In 1.7.10 only the material matters, and there are five of them.
 */
public final class NoteBlockInstruments {

	private static final String FILE = "/assets/etfuturum/note_block_instruments.txt";

	private static final Map<String, String> OLD_SOUNDS = new HashMap<>();

	static {
		OLD_SOUNDS.put("harp", "note.harp");
		OLD_SOUNDS.put("basedrum", "note.bd");
		OLD_SOUNDS.put("snare", "note.snare");
		OLD_SOUNDS.put("hat", "note.hat");
		OLD_SOUNDS.put("bass", "note.bassattack");
		OLD_SOUNDS.put("pling", "note.pling");
	}

	private static Map<Block, String[]> instruments;

	private NoteBlockInstruments() {
	}

	private static void load() {
		instruments = new IdentityHashMap<>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] parts = line.split(" = ");
				String[] key = parts[0].split(":");
				String name = key[0] + ":" + key[1];
				if (!GameData.getBlockRegistry().containsKey(name)) { // Turned off in the config
					continue;
				}
				String[] byMeta = instruments.computeIfAbsent(GameData.getBlockRegistry().getObject(name), block -> new String[16]);
				for (int meta = 0; meta < byMeta.length; meta++) {
					if (key.length == 2 || meta == Integer.parseInt(key[2])) {
						byMeta[meta] = parts[1];
					}
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read " + FILE + ": " + e);
		}
	}

	/**
	 * @return The sound of a note block above this block, or null if it stays the one of 1.7.10
	 */
	public static String getSound(World world, int x, int y, int z) {
		if (instruments == null) {
			load();
		}
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		String[] byMeta = instruments.get(block);
		String instrument;
		if (byMeta == null) {
			instrument = guess(block, meta);
		} else {
			int dropped = block.damageDropped(meta);
			instrument = byMeta[meta] == null && dropped >= 0 && dropped < byMeta.length ? byMeta[dropped] : byMeta[meta];
		}
		if (instrument == null) {
			return null;
		}
		String oldSound = OLD_SOUNDS.get(instrument);
		return oldSound == null ? Reference.MCAssetVer + ":block.note_block." + instrument : oldSound;
	}

	/**
	 * For the blocks of other mods.
	 */
	private static String guess(Block block, int meta) {
		String name = getName(block, meta);
		if (name.contains("hay")) {
			return "banjo";
		}
		if (EtFuturum.hasDictTag(block, "blockGold")) {
			return "bell";
		}
		if (EtFuturum.hasDictTag(block, "blockEmerald")) {
			return "bit";
		}
		if (name.contains("packed") && name.contains("ice")) {
			return "chime";
		}
		if (name.contains("pumpkin") && block.getMaterial().isSolid()) { //Not the stem
			return "didgeridoo";
		}
		if (block.getMaterial() == Material.clay) {
			return "flute";
		}
		if (EtFuturum.hasDictTag(block, "blockIron")) {
			return "iron_xylophone";
		}
		if (block.getMaterial() == Material.cloth) {
			return "guitar";
		}
		return name.contains("bone") || name.contains("ivory") ? "xylophone" : null;
	}

	private static String getName(Block block, int meta) {
		Item item = Item.getItemFromBlock(block);
		if (item != null && item.getHasSubtypes()) {
			try {
				return item.getUnlocalizedName(new ItemStack(item, 1, meta)).toLowerCase(Locale.ROOT);
			} catch (RuntimeException e) {
				//The items of some mods don't expect all metadata
			}
		}
		return block.getUnlocalizedName().toLowerCase(Locale.ROOT);
	}
}
