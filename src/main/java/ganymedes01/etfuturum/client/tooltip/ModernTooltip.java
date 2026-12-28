package ganymedes01.etfuturum.client.tooltip;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.combat.ArmorRules;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Lines that the items of the game have in the newest version.
 */
public final class ModernTooltip {

	public static final ModernTooltip INSTANCE = new ModernTooltip();

	private static final String[] ARMOR_SLOTS = {"head", "chest", "legs", "feet"};
	private static final int MAX_BEES = 3;
	private static final int MAX_HONEY = 5;
	private static final int LAST_GENERATION = 3;
	/** The newest version shows this one with ten times its value */
	private static final int KNOCKBACK_RESISTANCE_SCALE = 10;

	private ModernTooltip() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.itemStack;
		if (stack == null || stack.getItem() == null || event.toolTip.isEmpty()) {
			return;
		}
		Item item = stack.getItem();
		List<String> lines = event.toolTip;
		if (item instanceof ItemArmor armor) {
			addArmor(stack, armor.armorType >= 0 && armor.armorType < ARMOR_SLOTS.length ? ARMOR_SLOTS[armor.armorType] : "body", armor.damageReduceAmount, lines, event.showAdvancedItemTooltips);
		} else if (ArmorRules.getAnimalArmor(stack) > 0) {
			addArmor(stack, "body", ArmorRules.getAnimalArmor(stack), lines, event.showAdvancedItemTooltips);
		} else if (item == Items.fireworks) {
			if (!stack.hasTagCompound() || !stack.getTagCompound().getCompoundTag("Fireworks").hasKey("Flight", Constants.NBT.TAG_ANY_NUMERIC)) {
				lines.add(1, EnumChatFormatting.GRAY + StatCollector.translateToLocal("item.fireworks.flight") + " 1");
			}
		} else if (item == Items.written_book && stack.hasTagCompound()) {
			int generation = Math.min(Math.max(stack.getTagCompound().getInteger("generation"), 0), LAST_GENERATION);
			lines.add(Math.min(2, lines.size()), translate("book.generation." + generation));
		} else if (item == Items.filled_map) {
			addMap(stack, event.entityPlayer == null ? null : event.entityPlayer.worldObj, lines, event.showAdvancedItemTooltips);
		} else {
			addBlock(stack, Block.getBlockFromItem(item), lines);
		}
	}

	private static void addArmor(ItemStack stack, String slot, int armor, List<String> lines, boolean advanced) {
		int toughness = ArmorRules.getToughness(stack);
		double knockbackResistance = ArmorRules.getKnockbackResistance(stack);
		List<String> added = new ArrayList<>();
		addModifier(added, armor, "armor");
		addModifier(added, ConfigFunctions.enableModernArmor ? toughness : 0, "armor_toughness");
		addModifier(added, ConfigFunctions.enableModernKnockback ? knockbackResistance * KNOCKBACK_RESISTANCE_SCALE : 0, "knockback_resistance");
		if (!added.isEmpty()) {
			added.add(0, "");
			added.add(1, translate("item.modifiers." + slot));
			lines.addAll(getModifierLine(stack, lines, advanced), added);
		}
	}

	private static void addModifier(List<String> lines, double amount, String attribute) {
		if (amount > 0) {
			lines.add(EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted("attribute.modifier.plus.0", ItemStack.field_111284_a/*DECIMALFORMAT*/.format(amount), StatCollector.translateToLocal("attribute.name." + attribute)));
		}
	}

	/**
	 * @return Where the lines about attributes go: before the last lines of the game
	 */
	private static int getModifierLine(ItemStack stack, List<String> lines, boolean advanced) {
		int line = lines.size();
		if (advanced && stack.isItemDamaged() && line > 1 && lines.get(line - 1).startsWith("Durability: ")) {
			line--;
		}
		if (line > 1 && stack.hasTagCompound() && stack.getTagCompound().getBoolean("Unbreakable") && lines.get(line - 1).equals(EnumChatFormatting.BLUE + StatCollector.translateToLocal("item.unbreakable"))) {
			line--;
		}
		return line;
	}

	private static void addMap(ItemStack stack, World world, List<String> lines, boolean advanced) {
		String number = " #" + stack.getItemDamage();
		if (!advanced && !stack.hasDisplayName() && lines.get(0).endsWith(number)) {
			lines.set(0, lines.get(0).substring(0, lines.get(0).length() - number.length()));
		}
		if (world != null && !advanced && ((ItemMap) stack.getItem()).getMapData(stack, world) == null) {
			lines.add(1, translate("filled_map.unknown"));
		}
	}

	private static void addBlock(ItemStack stack, Block block, List<String> lines) {
		if (block == null || block == Blocks.air) {
			return;
		}
		if (block == Blocks.mob_spawner || block == ModBlocks.TRIAL_SPAWNER.get()) {
			lines.add("");
			lines.add(translate("block.minecraft.spawner.desc1"));
			lines.add(" " + EnumChatFormatting.BLUE + StatCollector.translateToLocal("block.minecraft.spawner.desc2"));
		} else if (block == ModBlocks.BEEHIVE.get() || block == ModBlocks.BEE_NEST.get()) {
			NBTTagCompound hive = stack.hasTagCompound() ? stack.getTagCompound().getCompoundTag("BlockEntityTag") : new NBTTagCompound();
			int bees = hive.getTagList("Bees", Constants.NBT.TAG_COMPOUND).tagCount();
			lines.add(1, EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("container.beehive.bees", bees, MAX_BEES));
			lines.add(2, EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("container.beehive.honey", hive.getInteger("honeyLevel"), MAX_HONEY));
		}
	}

	private static String translate(String key) {
		return EnumChatFormatting.GRAY + StatCollector.translateToLocal(key);
	}

	/**
	 * @return The enchantments in the order that the newest version shows them in, with curses first. The list of the item stays as it is.
	 */
	public static NBTTagList sort(NBTTagList enchantments) {
		if (!ConfigFunctions.enableModernTooltips || enchantments == null || enchantments.tagCount() < 2) {
			return enchantments;
		}
		List<NBTTagCompound> tags = new ArrayList<>();
		for (int i = 0; i < enchantments.tagCount(); i++) {
			tags.add(enchantments.getCompoundTagAt(i));
		}
		List<Enchantment> order = Order.ENCHANTMENTS;
		tags.sort(Comparator.comparingInt(tag -> {
			int id = tag.getShort("id");
			int index = id >= 0 && id < Enchantment.enchantmentsList.length && Enchantment.enchantmentsList[id] != null ? order.indexOf(Enchantment.enchantmentsList[id]) : -1;
			return index < 0 ? order.size() : index;
		}));
		NBTTagList sorted = new NBTTagList();
		tags.forEach(sorted::appendTag);
		return sorted;
	}

	/** Only made when it is needed, after all enchantments are there. */
	private static final class Order {

		private static final List<Enchantment> ENCHANTMENTS = new ArrayList<>();

		static {
			Enchantment[] order = {ModEnchantments.bindingCurse, ModEnchantments.vanishingCurse, ModEnchantments.riptide, ModEnchantments.channeling, ModEnchantments.windBurst, ModEnchantments.frostWalker,
					ModEnchantments.lunge, Enchantment.sharpness, Enchantment.smite, Enchantment.baneOfArthropods, ModEnchantments.impaling, Enchantment.power, ModEnchantments.density, ModEnchantments.breach,
					ModEnchantments.piercing, ModEnchantments.sweepingEdge, ModEnchantments.multishot, Enchantment.fireAspect, Enchantment.flame, Enchantment.knockback, Enchantment.punch, Enchantment.protection,
					Enchantment.blastProtection, Enchantment.fireProtection, Enchantment.projectileProtection, Enchantment.featherFalling, Enchantment.fortune, Enchantment.looting, Enchantment.silkTouch,
					Enchantment.field_151370_z/*luckOfTheSea*/, Enchantment.efficiency, ModEnchantments.quickCharge, Enchantment.field_151369_A/*lure*/, Enchantment.respiration, Enchantment.aquaAffinity,
					ModEnchantments.soulSpeed, ModEnchantments.swiftSneak, ModEnchantments.depthStrider, Enchantment.thorns, ModEnchantments.loyalty, Enchantment.unbreaking, Enchantment.infinity,
					ModEnchantments.mending};
			for (Enchantment enchantment : order) {
				if (enchantment != null) {
					ENCHANTMENTS.add(enchantment);
				}
			}
		}
	}
}
