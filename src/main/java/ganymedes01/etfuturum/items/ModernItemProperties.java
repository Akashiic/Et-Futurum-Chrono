package ganymedes01.etfuturum.items;

import com.google.common.collect.Maps;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.FuelBurnTimeEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Gives items the burn time and the rarity that they have in the newest version, from a list that is made by comparing both games.
 */
public class ModernItemProperties {

	private static final String FILE = "/assets/etfuturum/modern_item_properties.txt";
	private static final int ANY_META = -1;

	private static final Map<Item, Map<Integer, Integer>> BURN_TIMES = Maps.newIdentityHashMap();
	private static final Map<Item, Map<Integer, EnumRarity>> RARITIES = Maps.newIdentityHashMap();

	private ModernItemProperties() {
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
		MinecraftForge.EVENT_BUS.register(new ModernItemProperties());
	}

	private static void apply(String[] line) {
		int slash = line[0].indexOf('/');
		String name = slash < 0 ? line[0] : line[0].substring(0, slash);
		int meta = slash < 0 ? ANY_META : Integer.parseInt(line[0].substring(slash + 1));
		if (!GameData.getItemRegistry().containsKey(name)) { // Turned off in the config
			return;
		}
		Item item = GameData.getItemRegistry().getObject(name);
		for (int i = 1; i < line.length; i++) {
			String[] property = line[i].split("=");
			switch (property[0]) {
				case "fuel" -> BURN_TIMES.computeIfAbsent(item, key -> Maps.newHashMap()).put(meta, Integer.valueOf(property[1]));
				case "rarity" -> RARITIES.computeIfAbsent(item, key -> Maps.newHashMap()).put(meta, EnumRarity.valueOf(property[1]));
				default -> throw new IllegalArgumentException("Unknown item property " + property[0]);
			}
		}
	}

	private static <T> T get(Map<Item, Map<Integer, T>> values, ItemStack stack) {
		Map<Integer, T> byMeta = values.get(stack.getItem());
		if (byMeta == null) {
			return null;
		}
		T value = byMeta.get(stack.getItemDamage());
		return value == null ? byMeta.get(ANY_META) : value;
	}

	/**
	 * @return The rarity of the newest version, or null if it has not changed. Enchantments make it one or two steps higher.
	 */
	public static EnumRarity getRarity(ItemStack stack) {
		EnumRarity rarity = get(RARITIES, stack);
		if (rarity != null && stack.isItemEnchanted()) {
			return rarity == EnumRarity.common || rarity == EnumRarity.uncommon ? EnumRarity.rare : EnumRarity.epic;
		}
		return rarity;
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onFuelBurnTime(FuelBurnTimeEvent event) {
		if (event.getResult() == Event.Result.DEFAULT) {
			Integer burnTime = get(BURN_TIMES, event.fuel);
			if (burnTime != null && GameRegistry.getFuelValue(event.fuel) == 0) { // Otherwise another mod has set it
				event.burnTime = burnTime;
				event.setResult(Event.Result.ALLOW);
			}
		}
	}
}
