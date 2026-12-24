package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * What wandering traders buy and sell. Things that are disabled are left out.
 */
final class WanderingTraderOffers {

	private static final int BUYING_COUNT = 2;
	private static final int UNCOMMON_COUNT = 2;
	private static final int COMMON_COUNT = 5;

	/** How often most offers without a limit of their own can be used. */
	private static final int DEFAULT_USES = 4;
	private static final int VANILLA_USES = 7;
	private static final int MIN_LEVEL = 5;
	private static final int MAX_LEVEL = 19;
	private static final int LONG_INVISIBILITY_POTION = 8270;

	private final List<MerchantRecipe> offers = new ArrayList<>();

	private WanderingTraderOffers() {
	}

	static MerchantRecipeList create(Random random) {
		MerchantRecipeList list = new MerchantRecipeList();
		choose(list, createBuying(), BUYING_COUNT, random);
		choose(list, createUncommon(random), UNCOMMON_COUNT, random);
		choose(list, createCommon(), COMMON_COUNT, random);
		return list;
	}

	@SuppressWarnings("unchecked")
	private static void choose(MerchantRecipeList list, WanderingTraderOffers from, int count, Random random) {
		for (int i = 0; i < count && !from.offers.isEmpty(); i++) {
			list.add(from.offers.remove(random.nextInt(from.offers.size())));
		}
	}

	private static WanderingTraderOffers createBuying() {
		WanderingTraderOffers buying = new WanderingTraderOffers();
		buying.buy(new ItemStack(Items.potionitem), 1);
		buying.buy(new ItemStack(Items.water_bucket), 2);
		buying.buy(new ItemStack(Items.milk_bucket), 2);
		buying.buy(new ItemStack(Items.fermented_spider_eye), 3);
		buying.buy(new ItemStack(Items.baked_potato, 4), 1);
		buying.buy(new ItemStack(Blocks.hay_block), 1);
		return buying;
	}

	private static WanderingTraderOffers createUncommon(Random random) {
		WanderingTraderOffers uncommon = new WanderingTraderOffers();
		uncommon.sell(1, new ItemStack(Blocks.packed_ice), 6);
		uncommon.sell(6, ModBlocks.BLUE_ICE, 1, 0, 6);
		uncommon.sell(1, new ItemStack(Items.gunpowder, 4), 2);
		uncommon.sell(3, new ItemStack(Blocks.dirt, 3, 2), 6);
		for (int wood = 0; wood < 4; wood++) {
			uncommon.sell(1, new ItemStack(Blocks.log, 8, wood), DEFAULT_USES);
		}
		for (int wood = 0; wood < 2; wood++) {
			uncommon.sell(1, new ItemStack(Blocks.log2, 8, wood), DEFAULT_USES);
		}
		for (ModBlocks log : new ModBlocks[]{ModBlocks.CHERRY_LOG, ModBlocks.MANGROVE_LOG, ModBlocks.PALE_OAK_LOG, ModBlocks.POPLAR_LOG}) {
			uncommon.sell(1, log, 8, 0, DEFAULT_USES);
		}
		int level = MIN_LEVEL + random.nextInt(MAX_LEVEL - MIN_LEVEL + 1);
		ItemStack pickaxe = EnchantmentHelper.addRandomEnchantment(random, new ItemStack(Items.iron_pickaxe), level);
		if (pickaxe.isItemEnchanted()) {
			uncommon.sell(1 + level, pickaxe, 1);
		}
		uncommon.sell(5, new ItemStack(Items.potionitem, 1, LONG_INVISIBILITY_POTION), 1);
		return uncommon;
	}

	private static WanderingTraderOffers createCommon() {
		WanderingTraderOffers common = new WanderingTraderOffers();
		for (int color = 0; color < 16; color++) {
			common.sell(1, getDye(color), 12);
		}
		common.sell(3, ModItems.TROPICAL_FISH_BUCKET, DEFAULT_USES);
		common.sell(3, ModItems.PUFFERFISH_BUCKET, DEFAULT_USES);
		common.sell(2, ModBlocks.SEA_PICKLE, 1, 0, 5);
		common.sell(4, new ItemStack(Items.slime_ball), 5);
		common.sell(2, new ItemStack(Blocks.glowstone), 5);
		common.sell(5, ModItems.NAUTILUS_SHELL, 5);
		common.sell(1, new ItemStack(Blocks.tallgrass, 1, 2), 12);
		common.sell(1, new ItemStack(Items.reeds), 8);
		common.sell(1, new ItemStack(Blocks.pumpkin), DEFAULT_USES);
		common.sell(3, ModBlocks.KELP, 1, 0, 12);
		common.sell(3, new ItemStack(Blocks.cactus), 8);
		common.sell(1, new ItemStack(Blocks.yellow_flower), 12);
		for (int flower = 0; flower <= 8; flower++) {
			common.sell(1, new ItemStack(Blocks.red_flower, 1, flower), flower == 1 ? 8 : 12);
		}
		common.sell(1, ModBlocks.CORNFLOWER, 1, 0, 12);
		common.sell(1, ModBlocks.LILY_OF_THE_VALLEY, 1, 0, 7);
		common.sell(1, ModBlocks.OPEN_EYEBLOSSOM, 1, 0, 7);
		common.sell(1, new ItemStack(Items.wheat_seeds), 12);
		common.sell(1, ModItems.BEETROOT_SEEDS, 12);
		common.sell(1, new ItemStack(Items.pumpkin_seeds), 12);
		common.sell(1, new ItemStack(Items.melon_seeds), 12);
		for (int sapling = 0; sapling < 6; sapling++) {
			common.sell(5, new ItemStack(Blocks.sapling, 1, sapling), 8);
		}
		boolean[] saplings = {ConfigExperiments.enableMangroveBlocks, ConfigBlocksItems.enableCherryBlocks, ConfigBlocksItems.enablePaleOakBlocks, ConfigBlocksItems.enablePoplarBlocks};
		for (int sapling = 0; sapling < saplings.length; sapling++) {
			if (saplings[sapling]) {
				common.sell(5, ModBlocks.SAPLING, 1, sapling, 8);
			}
		}
		for (int coral = 0; coral < 5; coral++) {
			common.sell(3, ModBlocks.CORAL_BLOCK, 1, coral, 8);
		}
		common.sell(1, new ItemStack(Blocks.vine, 3), DEFAULT_USES);
		common.sell(1, ModBlocks.PALE_HANGING_MOSS, 3, 0, DEFAULT_USES);
		common.sell(1, new ItemStack(Blocks.brown_mushroom, 3), DEFAULT_USES);
		common.sell(1, new ItemStack(Blocks.red_mushroom, 3), DEFAULT_USES);
		common.sell(1, new ItemStack(Blocks.waterlily, 5), 2);
		common.sell(1, ModBlocks.SMALL_DRIPLEAF, 2, 0, 5);
		common.sell(1, new ItemStack(Blocks.sand, 8), 8);
		common.sell(1, new ItemStack(Blocks.sand, 4, 1), 6);
		common.sell(1, ModBlocks.POINTED_DRIPSTONE, 2, 0, 5);
		common.sell(1, ModBlocks.SULFUR_SPIKE, 2, 0, 5);
		common.sell(1, ModBlocks.ICICLE, 2, 0, 5);
		common.sell(1, ModBlocks.ROOTED_DIRT, 2, 0, 5);
		common.sell(1, ModBlocks.MOSS_BLOCK, 2, 0, 5);
		common.sell(1, ModBlocks.PALE_MOSS_BLOCK, 2, 0, 5);
		common.sell(1, ModBlocks.WILDFLOWERS, 1, 0, 12);
		common.sell(1, ModBlocks.TALL_DRY_GRASS, 1, 0, 12);
		common.sell(3, ModBlocks.FIREFLY_BUSH, 1, 0, 12);
		common.sell(2, ModBlocks.GOLDEN_DANDELION, 1, 0, 12);
		common.sell(1, new ItemStack(Items.name_tag), 5);
		common.sell(1, ModBlocks.SHELF_MUSHROOM, 3, 0, 12);
		common.sell(2, ModBlocks.ICE_CRYSTAL, 1, 0, 5);
		return common;
	}

	/**
	 * @param color In the order of wool
	 */
	private static ItemStack getDye(int color) {
		int newDye = switch (color) {
			case 0 -> 0;
			case 11 -> 1;
			case 12 -> 2;
			case 15 -> 3;
			default -> -1;
		};
		return newDye >= 0 && ModItems.DYE.isEnabled() ? ModItems.DYE.newItemStack(3, newDye) : new ItemStack(Items.dye, 3, 15 - color);
	}

	private void buy(ItemStack wanted, int emeralds) {
		add(wanted, new ItemStack(Items.emerald, emeralds), 2);
	}

	private void sell(int emeralds, ModItems item, int uses) {
		if (item.isEnabled()) {
			sell(emeralds, item.newItemStack(), uses);
		}
	}

	private void sell(int emeralds, ModBlocks block, int count, int meta, int uses) {
		if (block.isEnabled() && Item.getItemFromBlock(block.get()) != null) {
			sell(emeralds, block.newItemStack(count, meta), uses);
		}
	}

	private void sell(int emeralds, ItemStack stack, int uses) {
		add(new ItemStack(Items.emerald, emeralds), stack, uses);
	}

	private void add(ItemStack wanted, ItemStack sold, int uses) {
		MerchantRecipe offer = new MerchantRecipe(wanted, sold);
		offer.func_82783_a/*increaseMaxTradeUses*/(uses - VANILLA_USES);
		offers.add(offer);
	}
}
