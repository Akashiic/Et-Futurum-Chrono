package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What villagers give to heroes.
 */
final class HeroGifts {

	private static final int ARROW_WEIGHT = 26;
	/** The metadata of the potions, from swiftness to poison. */
	private static final int[] ARROWS = {8194, 8202, 8201, 8197, 8204, 8203, 8193, 8195, 8205, 8206, 8198, 8200, 8196};

	private HeroGifts() {
	}

	/**
	 * @return The items to choose from, those that don't exist are left out
	 */
	static List<ItemStack> get(EntityVillager villager) {
		if (villager.isChild()) {
			return find("poppy");
		}
		VillagerData data = VillagerData.get(villager);
		return switch (data == null ? VillagerJob.NONE : data.getJob()) {
			case ARMORER -> find("chainmail_helmet", "chainmail_chestplate", "chainmail_leggings", "chainmail_boots");
			case BUTCHER -> find("cooked_rabbit", "cooked_chicken", "cooked_porkchop", "cooked_beef", "cooked_mutton");
			case CARTOGRAPHER -> find("map", "paper");
			case CLERIC -> find("redstone", "lapis_lazuli");
			case FARMER -> find("bread", "pumpkin_pie", "cookie");
			case FISHERMAN -> find("cod", "salmon");
			case FLETCHER -> getArrows();
			case LEATHERWORKER -> find("leather");
			case LIBRARIAN -> find("book");
			case MASON -> find("clay");
			case SHEPHERD -> {
				List<ItemStack> wool = new ArrayList<>();
				for (String color : TradeItems.COLORS) {
					wool.add(TradeItems.findColored(color, "wool"));
				}
				yield wool;
			}
			case TOOLSMITH -> find("stone_pickaxe", "stone_axe", "stone_hoe", "stone_shovel");
			case WEAPONSMITH -> find("stone_axe", "golden_axe", "iron_axe");
			default -> find("wheat_seeds");
		};
	}

	private static List<ItemStack> find(String... names) {
		List<ItemStack> items = new ArrayList<>();
		for (String name : names) {
			ItemStack stack = switch (name) {
				case "poppy" -> new ItemStack(Blocks.red_flower);
				case "cooked_rabbit" -> ModItems.RABBIT_COOKED.isEnabled() ? ModItems.RABBIT_COOKED.newItemStack() : null;
				case "cooked_mutton" -> ModItems.MUTTON_COOKED.isEnabled() ? ModItems.MUTTON_COOKED.newItemStack() : null;
				default -> TradeItems.find(name);
			};
			if (stack != null) {
				items.add(stack);
			}
		}
		return items;
	}

	private static List<ItemStack> getArrows() {
		List<ItemStack> arrows = new ArrayList<>(Collections.nCopies(ARROW_WEIGHT, new ItemStack(Items.arrow)));
		if (ModItems.TIPPED_ARROW.isEnabled()) {
			for (int meta : ARROWS) {
				arrows.add(ModItems.TIPPED_ARROW.newItemStack(1, meta));
			}
		}
		return arrows;
	}
}
