package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/**
 * Gives blocks the hardness, blast resistance and preferred tools that they have in the newest version, from a list that is made by comparing both games.
 */
public class ModernBlockProperties {

	private static final String FILE = "/assets/etfuturum/modern_block_properties.txt";
	private static final String VANILLA = "minecraft:";
	private static final float RESISTANCE_SCALE = 5.0F;
	private static final float TOLERANCE = 0.001F;

	/** Blocks that drop without a tool, even though their material needs one. */
	private static final Set<Block> HARVESTED_BY_HAND = new HashSet<>();
	/** Blocks that no tool breaks faster. */
	private static final Set<Block> WITHOUT_TOOL = new HashSet<>();

	/** Blocks whose material is one that swords break faster, but which are not in newer versions. */
	private static final Set<Block> WITHOUT_SWORD = new HashSet<>();
	private static final int INFESTED_COBBLESTONE = 1;
	/** Infested cobblestone is harder than the other infested blocks, which have the same block here. */
	private static final float INFESTED_COBBLESTONE_HARDNESS = 4 / 3F;

	private ModernBlockProperties() {
	}

	public static void init() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (!line.isEmpty() && !line.startsWith("#")) {
					apply(line.split(" "));
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read " + FILE + ": " + e);
		}
		MinecraftForge.EVENT_BUS.register(new ModernBlockProperties());
	}

	private static void apply(String[] line) {
		String name = line[0];
		if (name.startsWith(VANILLA) && !ConfigFunctions.enableModernBlockProperties) {
			return;
		}
		Block block = GameData.getBlockRegistry().containsKey(name) ? GameData.getBlockRegistry().getObject(name) : null;
		if (block == null || block == Blocks.air) { // Turned off in the config
			return;
		}
		for (int i = 1; i < line.length; i++) {
			int split = line[i].indexOf('=');
			set(block, line[i].substring(0, split), line[i].substring(split + 1));
		}
	}

	private static void set(Block block, String property, String value) {
		switch (property) {
			case "hardness" -> {
				if (isUnchanged(value, block.blockHardness)) {
					float resistance = block.blockResistance;
					block.setHardness(getNewValue(value));
					block.blockResistance = resistance;
				}
			}
			case "resistance" -> {
				// The game divides the value by 5 when something explodes
				if (isUnchanged(value, block.blockResistance / RESISTANCE_SCALE)) {
					block.blockResistance = getNewValue(value) * RESISTANCE_SCALE;
				}
			}
			case "friction" -> block.slipperiness = getNewValue(value);
			case "tool" -> {
				String[] tool = value.split(":");
				block.setHarvestLevel(tool[0], Integer.parseInt(tool[1]));
			}
			case "notool" -> WITHOUT_TOOL.add(block);
			case "nosword" -> WITHOUT_SWORD.add(block);
			case "hand" -> HARVESTED_BY_HAND.add(block);
			default -> throw new IllegalArgumentException("Unknown block property " + property);
		}
	}

	/**
	 * Vanilla blocks have the value of 1.7.10 in front of the new one, and are left alone if another mod has already changed it.
	 */
	private static boolean isUnchanged(String value, float current) {
		int split = value.indexOf('>');
		return split < 0 || Math.abs(Float.parseFloat(value.substring(0, split)) - current) < TOLERANCE;
	}

	private static float getNewValue(String value) {
		return Float.parseFloat(value.substring(value.indexOf('>') + 1));
	}

	@SubscribeEvent
	public void onHarvestCheck(PlayerEvent.HarvestCheck event) {
		if (HARVESTED_BY_HAND.contains(event.block)) {
			event.success = true;
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		if (event.block == Blocks.monster_egg && event.metadata == INFESTED_COBBLESTONE && ConfigFunctions.enableModernBlockProperties) {
			event.newSpeed /= INFESTED_COBBLESTONE_HARDNESS;
		}
		ItemStack stack = event.entityPlayer.getHeldItem();
		if (WITHOUT_TOOL.contains(event.block) || stack != null && stack.getItem() instanceof ItemSword && WITHOUT_SWORD.contains(event.block)) {
			float toolSpeed = stack == null ? 1.0F : stack.getItem().getDigSpeed(stack, event.block, event.metadata);
			if (toolSpeed > 1.0F) {
				int efficiency = EnchantmentHelper.getEfficiencyModifier(event.entityPlayer);
				event.newSpeed /= toolSpeed + (efficiency > 0 ? efficiency * efficiency + 1 : 0);
			}
		}
	}
}
