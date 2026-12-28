package ganymedes01.etfuturum.compat;

import cpw.mods.fml.common.event.FMLInterModComms;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;

/**
 * Chisel has granite, diorite and andesite of its own. The ones from here can be carved into them and the other way around.
 */
public final class CompatChisel {

	private static final String[] STONES = {"granite", "diorite", "andesite"};

	private CompatChisel() {
	}

	public static void register() {
		if (!ModBlocks.STONE.isEnabled()) {
			return;
		}
		String name = Block.blockRegistry.getNameForObject(ModBlocks.STONE.get());
		for (int i = 0; i < STONES.length; i++) {
			FMLInterModComms.sendMessage("chisel", "variation:add", STONES[i] + "|" + name + "|" + (1 + 2 * i));
			FMLInterModComms.sendMessage("chisel", "variation:add", STONES[i] + "|" + name + "|" + (2 + 2 * i));
		}
	}
}
