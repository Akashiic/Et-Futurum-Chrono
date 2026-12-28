package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockBarrel;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockShulkerBox;
import ganymedes01.etfuturum.ducks.ISoulFireInfo;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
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
import java.util.function.BooleanSupplier;

/**
 * What piglins think about items and blocks, and what they give for gold.
 */
public final class PiglinItems {

	/** Other mods can change it like the loot of chests. */
	public static final String BARTERING = "etfuturum:piglinBartering";

	private static final int COMMON = 40;
	private static final int GOLD_RAW_ORE = 2;
	private static final double OLD_SWORD_DAMAGE = 4;
	private static final double OLD_AXE_DAMAGE = 3;
	private static final double SWORD_DAMAGE = 3;
	private static final double AXE_DAMAGE = 6;
	private static final double OLD_IRON_AXE_DAMAGE = 5;
	private static final double IRON_AXE_DAMAGE = 8;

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
		return LOVED.contains(item) || isGoldArmor(item) || isRawGold(stack) || isGoldNautilusArmor(stack);
	}

	private static boolean isGoldNautilusArmor(ItemStack stack) {
		return stack.getItem() instanceof ItemNautilusArmor && ItemNautilusArmor.Tier.byId(stack.getItemDamage()) == ItemNautilusArmor.Tier.GOLDEN;
	}

	private static boolean isRawGold(ItemStack stack) {
		return stack.getItemDamage() == GOLD_RAW_ORE && (ModItems.RAW_ORE.isEnabled() && stack.getItem() == ModItems.RAW_ORE.get()
				|| ModBlocks.RAW_ORE_BLOCK.isEnabled() && stack.getItem() == ModBlocks.RAW_ORE_BLOCK.getItem());
	}

	/**
	 * @return How much more attack damage a golden sword or axe, or an iron axe, has in newer versions. 0 if it already has that or if another mod has changed it.
	 */
	private static double getMissingDamage(ItemStack stack) {
		if (stack.getItem() == Items.golden_sword && getAttackDamage(stack) == OLD_SWORD_DAMAGE) {
			return SWORD_DAMAGE - OLD_SWORD_DAMAGE;
		}
		if (stack.getItem() == Items.iron_axe && getAttackDamage(stack) == OLD_IRON_AXE_DAMAGE) {
			return IRON_AXE_DAMAGE - OLD_IRON_AXE_DAMAGE;
		}
		return stack.getItem() == Items.golden_axe && getAttackDamage(stack) == OLD_AXE_DAMAGE ? AXE_DAMAGE - OLD_AXE_DAMAGE : 0;
	}

	private static double getAttackDamage(ItemStack stack) {
		double damage = 0;
		for (Object modifier : stack.getAttributeModifiers().get(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName())) {
			damage += ((AttributeModifier) modifier).getAmount();
		}
		return damage;
	}

	/**
	 * @return What it adds to the attack damage of piglins
	 */
	public static double getWeaponDamage(ItemStack stack) {
		return getAttackDamage(stack) + getMissingDamage(stack);
	}

	/**
	 * Lets it hit with the damage that its weapon has in newer versions, no matter what it is for players.
	 */
	public static boolean hitWithWeapon(EntityLivingBase mob, BooleanSupplier hit) {
		double missing = mob.getHeldItem() == null ? 0 : getMissingDamage(mob.getHeldItem());
		if (missing == 0) {
			return hit.getAsBoolean();
		}
		IAttributeInstance damage = mob.getEntityAttribute(SharedMonsterAttributes.attackDamage);
		AttributeModifier modifier = new AttributeModifier("Modern weapon damage", missing, 0).setSaved(false);
		damage.applyModifier(modifier);
		try {
			return hit.getAsBoolean();
		} finally {
			damage.removeModifier(modifier);
		}
	}

	/**
	 * @return If it is something that burns with soul fire
	 */
	public static boolean isRepellent(ItemStack stack) {
		return stack != null && REPELLENTS.contains(stack.getItem());
	}

	public static boolean isPiglinHead(ItemStack stack) {
		return stack != null && ModBlocks.PIGLIN_HEAD.isEnabled() && stack.getItem() == ModBlocks.PIGLIN_HEAD.getItem();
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

	/**
	 * @return If none of them spawn on it. The warped one is the same block with other metadata, and does not matter.
	 */
	public static boolean isNetherWartBlock(World world, int x, int y, int z) {
		return ModBlocks.NETHER_WART.isEnabled() && world.getBlock(x, y, z) == ModBlocks.NETHER_WART.get() && world.getBlockMetadata(x, y, z) == 0;
	}

	public static boolean isRepellent(Block block, World world, int x, int y, int z) {
		if (block == Blocks.netherrack) {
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
