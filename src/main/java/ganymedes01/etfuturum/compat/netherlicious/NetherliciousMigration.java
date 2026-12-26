package ganymedes01.etfuturum.compat.netherlicious;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent.MissingMapping;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.compat.netherlicious.LegacyItems.LegacyItem;
import ganymedes01.etfuturum.compat.netherlicious.LegacyItems.LegacyItemBlock;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Rule;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Target;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Type;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Lets worlds that were played with Netherlicious continue without it, by turning its content into the one of this mod and of vanilla.
 * <p>
 * Forge can only give the ID of a missing block to one that has no ID in the world yet, and it can't change metadata. So every block and item of
 * Netherlicious gets a replacement of its own that keeps the ID and the metadata, and that is converted as soon as it is loaded:
 * blocks and tile entities with their chunk ({@link LegacyChunks}), mobs before they are created ({@link LegacyEntities}) and
 * items when their stack is read, no matter where it was stored ({@link LegacyItems}).
 */
public final class NetherliciousMigration {

	private static final String OLD_PREFIX = "netherlicious:";
	private static final String NEW_PREFIX = "netherlicious_";
	private static final String NEW_REGISTRY_PREFIX = Reference.MOD_ID + ":" + NEW_PREFIX;

	/** The blocks that have contents. */
	private static final String[] TILE_BLOCKS = {"Barrel", "Chest", "Sign", "NetherBeacon", "FurnaceBlackstone"};

	private static final Map<String, Block> BLOCKS = new HashMap<>();
	private static final Map<String, Item> ITEMS = new HashMap<>();
	private static final Map<Target, Block> TARGET_BLOCKS = new HashMap<>();
	private static final Map<Target, Item> TARGET_ITEMS = new HashMap<>();
	private static final Map<Target, Integer> EGGS = new HashMap<>();

	private static LegacyTable table;
	private static boolean resolved;
	private static final Set<String> missing = new TreeSet<>();
	private static boolean explained;

	private NetherliciousMigration() {
	}

	/**
	 * @return If the replacements exist. This depends on the config, because they need many IDs.
	 */
	public static boolean isActive() {
		return ConfigModCompat.netherliciousMigration == MigrationMode.CONVERT && !ModsList.NETHERLICIOUS.isLoaded();
	}

	/**
	 * @return If everything is known that the old content becomes. Nothing can be converted before that.
	 */
	static boolean isResolved() {
		return resolved;
	}

	public static void preInit() {
		if (!isActive()) {
			return;
		}
		table = new LegacyTable();
		for (Map.Entry<String, Rule> entry : table.blocks.entrySet()) {
			String name = entry.getKey();
			Rule itemRule = table.items.get(name);
			Block block;
			Class<? extends ItemBlock> itemBlock;
			if (entry.getValue().hasLegacy()) {
				block = LegacyContent.createBlock(name);
				itemBlock = ItemBlock.class;
			} else {
				block = new LegacyBlock(name, entry.getValue(), itemRule, hasTile(name));
				itemBlock = LegacyItemBlock.class;
			}
			String newName = getNewName(name);
			GameRegistry.registerBlock(block.setBlockName(Utils.getUnlocalisedName(newName)), itemBlock, newName);
			BLOCKS.put(name, block);
			ITEMS.put(name, Item.getItemFromBlock(block));
		}
		for (Map.Entry<String, Rule> entry : table.items.entrySet()) {
			String name = entry.getKey();
			if (ITEMS.containsKey(name)) {
				continue;
			}
			String newName = getNewName(name);
			Item item = entry.getValue().hasLegacy() ? LegacyContent.createItem(name, entry.getValue()) : new LegacyItem(entry.getValue());
			GameRegistry.registerItem(item.setUnlocalizedName(Utils.getUnlocalisedName(newName)), newName);
			ITEMS.put(name, item);
		}
		LegacyContent.setRepairItems(ITEMS.get("Ingot"), ITEMS.get("Materials"));

		LegacyChunks chunks = new LegacyChunks();
		MinecraftForge.EVENT_BUS.register(chunks);
		FMLCommonHandler.instance().bus().register(chunks);
	}

	private static String getNewName(String name) {
		return NEW_PREFIX + name.toLowerCase(Locale.ENGLISH).replace("netherlicious.", "");
	}

	private static boolean hasTile(String name) {
		for (String part : TILE_BLOCKS) {
			if (name.contains(part)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Has to run after all blocks, items and mobs are registered.
	 */
	public static void resolve() {
		if (!isActive()) {
			return;
		}
		for (Rule rule : table.blocks.values()) {
			for (Target target : rule.getTargets()) {
				if (target.type == Type.REGISTERED) {
					if (GameData.getBlockRegistry().containsKey(target.name)) {
						TARGET_BLOCKS.put(target, GameData.getBlockRegistry().getObject(target.name));
					} else {
						missing.add(target.name);
					}
				}
			}
		}
		for (Map.Entry<String, Rule> entry : table.items.entrySet()) {
			boolean isSeparate = entry.getValue() != table.blocks.get(entry.getKey());
			for (Target target : entry.getValue().getTargets()) {
				if (target.type == Type.EGG) {
					resolveEgg(target);
				} else if (target.type == Type.REGISTERED) {
					Item item = GameData.getItemRegistry().getObject(target.name);
					if (item != null) {
						TARGET_ITEMS.put(target, item);
					} else if (isSeparate) {
						missing.add(target.name);
					}
				}
			}
		}
		resolved = missing.isEmpty();
	}

	private static void resolveEgg(Target target) {
		Class<?> mob = (Class<?>) EntityList.stringToClassMapping.get(target.name);
		for (Object id : EntityList.entityEggs.keySet()) {
			if (mob != null && EntityList.getClassFromID((Integer) id) == mob) {
				EGGS.put(target, (Integer) id);
				TARGET_ITEMS.put(target, Items.spawn_egg);
				return;
			}
		}
		missing.add(target.name);
	}

	/**
	 * A world must not be loaded if a part of its blocks would have nothing to become.
	 */
	public static void checkBeforeWorldLoads() {
		if (isActive() && !resolved) {
			throw new IllegalStateException("The worlds of Netherlicious can't be converted, because these blocks, items and mobs are turned off in the config of "
					+ Reference.MOD_NAME + ": " + missing + ". Turn them on, or change netherliciousMigration in config/etfuturum/modcompat.cfg. The world was not loaded or changed.");
		}
	}

	static Block getBlock(Target target) {
		return TARGET_BLOCKS.get(target);
	}

	static Item getItem(Target target) {
		return TARGET_ITEMS.get(target);
	}

	static int getEggDamage(Target target) {
		return EGGS.get(target);
	}

	/**
	 * @return The items that recipe viewers should not show
	 */
	public static Collection<Item> getHiddenItems() {
		Collection<Item> hidden = new ArrayList<>();
		for (Map.Entry<String, Item> entry : ITEMS.entrySet()) {
			if (!table.items.get(entry.getKey()).hasLegacy()) {
				hidden.add(entry.getValue());
			}
		}
		return hidden;
	}

	/**
	 * @return If the mapping belongs to Netherlicious and was taken care of
	 */
	public static boolean onMissingMapping(MissingMapping mapping) {
		boolean isOld = mapping.name.startsWith(OLD_PREFIX) && !ModsList.NETHERLICIOUS.isLoaded();
		if (!isOld && !mapping.name.startsWith(NEW_REGISTRY_PREFIX)) {
			return false;
		}
		if (ConfigModCompat.netherliciousMigration == MigrationMode.REMOVE) {
			return true;
		}
		if (ConfigModCompat.netherliciousMigration == MigrationMode.REFUSE) {
			mapping.fail();
			explain();
			return true;
		}
		String name = mapping.name.substring(OLD_PREFIX.length());
		if (isOld && mapping.type == GameRegistry.Type.BLOCK && BLOCKS.containsKey(name)) {
			mapping.remap(BLOCKS.get(name));
		} else if (isOld && mapping.type == GameRegistry.Type.ITEM && ITEMS.containsKey(name)) {
			mapping.remap(ITEMS.get(name));
		} else {
			//It could not be converted, so it must not be removed without anyone knowing.
			Logger.fatal("There is nothing that " + mapping.name + " could become");
			mapping.fail();
		}
		return true;
	}

	private static void explain() {
		if (explained) {
			return;
		}
		explained = true;
		Logger.fatal("This world has blocks and items of Netherlicious, which is not installed. Loading it now would delete them, so it was stopped and nothing was changed.");
		Logger.fatal("To convert them, make a backup of the world and set netherliciousMigration=convert in config/etfuturum/modcompat.cfg, on the server and on every client.");
		Logger.fatal("To play it as before, install Netherlicious again. To delete them, set netherliciousMigration=remove.");
	}
}
