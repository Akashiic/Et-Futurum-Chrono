package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockBarrel;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockShulkerBox;
import ganymedes01.etfuturum.ducks.ISoulFireInfo;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * What piglins think about items and blocks, and what they give for gold.
 */
public final class PiglinItems {

	/** Other mods can change it like the loot of chests. */
	public static final String BARTERING = "etfuturum:piglinBartering";

	private static final int COMMON = 40;
	private static final int GOLD_RAW_ORE = 2;

	private static final Set<Item> LOVED = new HashSet<>();
	private static final Set<Item> REPELLENTS = new HashSet<>();

	private PiglinItems() {
	}

	/**
	 * Has to be called when all items exist.
	 */
	public static void init() {
		LOVED.addAll(Arrays.asList(Items.gold_ingot, Items.clock, Items.golden_carrot, Items.speckled_melon, Items.golden_apple, Items.golden_horse_armor,
				Items.golden_sword, Items.golden_pickaxe, Items.golden_shovel, Items.golden_axe, Items.golden_hoe, ModItems.GOLDEN_SPEAR.get()));
		addBlocks(LOVED, Blocks.gold_block, Blocks.gold_ore, Blocks.light_weighted_pressure_plate);
		addBlocks(LOVED, ModBlocks.GILDED_BLACKSTONE, ModBlocks.BELL, ModBlocks.NETHER_GOLD_ORE, ModBlocks.DEEPSLATE_GOLD_ORE, ModBlocks.GOLDEN_DANDELION);
		addBlocks(REPELLENTS, ModBlocks.SOUL_TORCH, ModBlocks.SOUL_LANTERN, ModBlocks.SOUL_CAMPFIRE);
		initBartering();
	}

	private static void addBlocks(Set<Item> items, Block... blocks) {
		for (Block block : blocks) {
			items.add(Item.getItemFromBlock(block));
		}
	}

	private static void addBlocks(Set<Item> items, ModBlocks... blocks) {
		for (ModBlocks block : blocks) {
			if (block.isEnabled()) {
				items.add(block.getItem());
			}
		}
	}

	private static void initBartering() {
		if (ModEnchantments.soulSpeed != null) {
			//They are enchanted in getBarter, because Forge would put any enchantment on the book
			addBarter(new ItemStack(Items.enchanted_book), 1, 1, 5);
			addBarter(new ItemStack(Items.iron_boots), 1, 1, 8);
		}
		addBarter(new ItemStack(Items.potionitem, 1, 8195), 1, 1, 8);
		addBarter(new ItemStack(Items.potionitem, 1, 16387), 1, 1, 8);
		addBarter(new ItemStack(Items.potionitem), 1, 1, 10);
		if (ModItems.NUGGET_IRON.isEnabled()) {
			addBarter(ModItems.NUGGET_IRON.newItemStack(), 10, 36, 10);
		}
		addBarter(new ItemStack(Items.ender_pearl), 2, 4, 10);
		if (ModBlocks.DRIED_GHAST.isEnabled()) {
			addBarter(ModBlocks.DRIED_GHAST.newItemStack(), 1, 1, 10);
		}
		addBarter(new ItemStack(Items.string), 3, 9, 20);
		addBarter(new ItemStack(Items.quartz), 5, 12, 20);
		addBarter(new ItemStack(Blocks.obsidian), 1, 1, COMMON);
		if (ModBlocks.CRYING_OBSIDIAN.isEnabled()) {
			addBarter(ModBlocks.CRYING_OBSIDIAN.newItemStack(), 1, 3, COMMON);
		}
		addBarter(new ItemStack(Items.fire_charge), 1, 1, COMMON);
		addBarter(new ItemStack(Items.leather), 2, 4, COMMON);
		addBarter(new ItemStack(Blocks.soul_sand), 2, 8, COMMON);
		addBarter(new ItemStack(Items.netherbrick), 2, 8, COMMON);
		addBarter(ModItems.SPECTRAL_ARROW.isEnabled() ? ModItems.SPECTRAL_ARROW.newItemStack() : new ItemStack(Items.arrow), 6, 12, COMMON);
		addBarter(new ItemStack(Blocks.gravel), 8, 16, COMMON);
		if (ModBlocks.BLACKSTONE.isEnabled()) {
			addBarter(ModBlocks.BLACKSTONE.newItemStack(), 8, 16, COMMON);
		}
	}

	private static void addBarter(ItemStack stack, int min, int max, int weight) {
		ChestGenHooks.addItem(BARTERING, new WeightedRandomChestContent(stack, min, max, weight));
	}

	/**
	 * @return What a piglin gives for one gold ingot, or null if there is nothing
	 */
	public static ItemStack getBarter(Random rand) {
		ItemStack stack = ChestGenHooks.getOneItem(BARTERING, rand);
		if (stack == null || ModEnchantments.soulSpeed == null) {
			return stack;
		}
		int level = 1 + rand.nextInt(ModEnchantments.soulSpeed.getMaxLevel());
		if (stack.getItem() == Items.enchanted_book) {
			return Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(ModEnchantments.soulSpeed, level));
		}
		if (stack.getItem() == Items.iron_boots && !stack.isItemEnchanted()) {
			stack.addEnchantment(ModEnchantments.soulSpeed, level);
		}
		return stack;
	}

	/**
	 * @return If they give something for it
	 */
	public static boolean isCurrency(ItemStack stack) {
		return stack != null && stack.getItem() == Items.gold_ingot;
	}

	public static boolean isLoved(ItemStack stack) {
		if (stack == null || stack.getItem() == null) {
			return false;
		}
		Item item = stack.getItem();
		return LOVED.contains(item) || isGoldArmor(item) || isRawGold(stack);
	}

	private static boolean isRawGold(ItemStack stack) {
		return stack.getItemDamage() == GOLD_RAW_ORE && (ModItems.RAW_ORE.isEnabled() && stack.getItem() == ModItems.RAW_ORE.get()
				|| ModBlocks.RAW_ORE_BLOCK.isEnabled() && stack.getItem() == ModBlocks.RAW_ORE_BLOCK.getItem());
	}

	/**
	 * @return If it is something that burns with soul fire
	 */
	public static boolean isRepellent(ItemStack stack) {
		return stack != null && REPELLENTS.contains(stack.getItem());
	}

	public static boolean isFood(ItemStack stack) {
		return stack != null && (stack.getItem() == Items.porkchop || stack.getItem() == Items.cooked_porkchop);
	}

	private static boolean isGoldArmor(Item item) {
		return item instanceof ItemArmor armor && armor.getArmorMaterial() == ItemArmor.ArmorMaterial.GOLD;
	}

	public static boolean isWearingGold(EntityLivingBase entity) {
		for (int slot = 1; slot < 5; slot++) {
			ItemStack stack = entity.getEquipmentInSlot(slot);
			if (stack != null && isGoldArmor(stack.getItem())) {
				return true;
			}
		}
		return false;
	}

	public static boolean isRepellent(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == Blocks.air || block == Blocks.netherrack) {
			return false;
		}
		return block == ModBlocks.SOUL_TORCH.get() || block == ModBlocks.SOUL_LANTERN.get()
				|| block == ModBlocks.SOUL_CAMPFIRE.get() && BlockCampfire.isLit(world.getBlockMetadata(x, y, z))
				|| block == Blocks.fire && block instanceof ISoulFireInfo info && info.isSoulFire(world, x, y, z);
	}

	/**
	 * @return If they don't want anyone to open it
	 */
	public static boolean isContainer(Block block) {
		return block instanceof BlockChest || block instanceof BlockEnderChest || block instanceof BlockBarrel || block instanceof BlockShulkerBox;
	}

	/**
	 * @return If they don't want anyone to break it
	 */
	public static boolean isGuarded(Block block, int meta) {
		return isContainer(block) || block == Blocks.gold_block || block == Blocks.gold_ore || block == ModBlocks.GILDED_BLACKSTONE.get()
				|| block == ModBlocks.NETHER_GOLD_ORE.get() || block == ModBlocks.DEEPSLATE_GOLD_ORE.get()
				|| block == ModBlocks.RAW_ORE_BLOCK.get() && meta == GOLD_RAW_ORE;
	}
}
