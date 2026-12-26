package ganymedes01.etfuturum.compat.netherlicious;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.compat.netherlicious.LegacyItems.LegacyMaterial;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Rule;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.EnumHelper;

/**
 * The blocks and items of Netherlicious that are worth something and have no equivalent. They keep working, but there is no way to get more.
 * They use the textures of similar vanilla items in another color.
 */
final class LegacyContent {

	private static final int EFRINE_COLOR = 0x7FA872;
	private static final int BLAZE_COLOR = 0x7A4A33;

	private static final int EFRINE_LEVEL = 2;

	private static final ToolMaterial EFRINE_TOOL = EnumHelper.addToolMaterial("ETFUTURUM_LEGACY_EFRINE", EFRINE_LEVEL, 250, 12, 2, 22);
	private static final ArmorMaterial EFRINE_ARMOR = EnumHelper.addArmorMaterial("ETFUTURUM_LEGACY_EFRINE", 12, new int[]{2, 5, 3, 1}, 25);
	private static final ArmorMaterial BLAZE_ARMOR = EnumHelper.addArmorMaterial("ETFUTURUM_LEGACY_HEAVY_BLAZE", 20, new int[]{3, 9, 7, 3}, 15);
	private static final ArmorMaterial GLASSES = EnumHelper.addArmorMaterial("ETFUTURUM_LEGACY_GLASSES", 500, new int[]{1, 0, 0, 0}, 0);

	private LegacyContent() {
	}

	/**
	 * What the tools and armors are repaired with in an anvil.
	 */
	static void setRepairItems(Item ingot, Item materials) {
		EFRINE_TOOL.setRepairItem(new ItemStack(ingot));
		EFRINE_ARMOR.customCraftingMaterial = ingot;
		BLAZE_ARMOR.customCraftingMaterial = materials;
	}

	static Block createBlock(String name) {
		switch (name) {
			case "EfrineOre":
				return new TintedBlock("minecraft:quartz_ore", 3, 5);
			case "EfrineBlock":
				return new TintedBlock("minecraft:iron_block", 5, 10);
			default:
				throw new IllegalArgumentException(name);
		}
	}

	static Item createItem(String name, Rule rule) {
		switch (name) {
			case "Nugget":
				return new LegacyMaterial(rule, new String[]{null, "efrine_nugget"}, new String[]{"minecraft:gold_nugget", "minecraft:gold_nugget"}, 0xFFFFFF, EFRINE_COLOR);
			case "Ingot":
				return new LegacyMaterial(rule, new String[]{"efrine_ingot"}, new String[]{"minecraft:iron_ingot"}, EFRINE_COLOR);
			case "Materials":
				return new LegacyMaterial(rule, new String[]{"shield_scrap", "spore_membrane"}, new String[]{"minecraft:flint", "minecraft:leather"}, BLAZE_COLOR, 0xA9AEDC);
			case "Rubedo":
			case "SoBelow":
			case "Chrisopoeia":
			case "InfiniteAmethyst":
				return new LegacyRecord(getRecordName(name));
			case "EfrineShovel":
				return new Shovel().setTextureName("minecraft:iron_shovel");
			case "EfrinePickaxe":
				return new Pickaxe().setTextureName("minecraft:iron_pickaxe");
			case "EfrineAxe":
				return new Axe().setTextureName("minecraft:iron_axe");
			case "EfrineHoe":
				return new Hoe().setTextureName("minecraft:iron_hoe");
			case "EfrineSword":
				return new Sword().setTextureName("minecraft:iron_sword");
			default:
				return createArmor(name);
		}
	}

	private static String getRecordName(String name) {
		switch (name) {
			case "Rubedo":
				return "rubedo";
			case "SoBelow":
				return "so_below";
			case "Chrisopoeia":
				return "chrysopoeia";
			default:
				return "infinite_amethyst";
		}
	}

	private static Item createArmor(String name) {
		if (name.startsWith("Glasses")) {
			return new Armor(GLASSES, 0, getGlassesColor(name)).setTextureName("minecraft:iron_helmet");
		}
		boolean efrine = name.startsWith("Efrine");
		String[] pieces = {"Helmet", "ChestPlate", "Leggings", "Boots"};
		String[] textures = {"minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots"};
		for (int i = 0; i < pieces.length; i++) {
			if (name.endsWith(pieces[i])) {
				return new Armor(efrine ? EFRINE_ARMOR : BLAZE_ARMOR, i, efrine ? EFRINE_COLOR : BLAZE_COLOR).setTextureName(textures[i]);
			}
		}
		throw new IllegalArgumentException(name);
	}

	private static int getGlassesColor(String name) {
		switch (name) {
			case "GlassesBlue":
				return 0x6FA6D2;
			case "GlassesGreen":
				return 0x55AD83;
			case "GlassesYellow":
				return 0xD9C54B;
			case "GlassesMagenta":
				return 0xCB5A90;
			case "GlassesDealmaker":
				return 0xD08C6E;
			default:
				return 0xE8E8E8;
		}
	}

	private static class TintedBlock extends Block {

		TintedBlock(String texture, float hardness, float resistance) {
			super(Material.rock);
			setHardness(hardness);
			setResistance(resistance);
			setStepSound(soundTypePiston);
			setBlockTextureName(texture);
			setHarvestLevel("pickaxe", EFRINE_LEVEL);
		}

		@Override
		public MapColor getMapColor(int meta) {
			return MapColor.greenColor;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getBlockColor() {
			return EFRINE_COLOR;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getRenderColor(int meta) {
			return EFRINE_COLOR;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
			return EFRINE_COLOR;
		}
	}

	private static class Shovel extends ItemSpade {

		Shovel() {
			super(EFRINE_TOOL);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getColorFromItemStack(ItemStack stack, int pass) {
			return EFRINE_COLOR;
		}
	}

	private static class Pickaxe extends ItemPickaxe {

		Pickaxe() {
			super(EFRINE_TOOL);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getColorFromItemStack(ItemStack stack, int pass) {
			return EFRINE_COLOR;
		}
	}

	private static class Axe extends ItemAxe {

		Axe() {
			super(EFRINE_TOOL);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getColorFromItemStack(ItemStack stack, int pass) {
			return EFRINE_COLOR;
		}
	}

	private static class Hoe extends ItemHoe {

		Hoe() {
			super(EFRINE_TOOL);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getColorFromItemStack(ItemStack stack, int pass) {
			return EFRINE_COLOR;
		}
	}

	private static class Sword extends ItemSword {

		Sword() {
			super(EFRINE_TOOL);
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getColorFromItemStack(ItemStack stack, int pass) {
			return EFRINE_COLOR;
		}
	}

	/**
	 * Leather armor is the only one that has a color, so this looks like it when it is worn.
	 */
	private static class Armor extends ItemArmor {

		private static final int LEGGINGS = 2;

		private final int color;

		Armor(ArmorMaterial material, int piece, int color) {
			super(material, 0, piece);
			this.color = color;
		}

		@Override
		public int getColor(ItemStack stack) {
			return color;
		}

		@Override
		public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
			return "minecraft:textures/models/armor/leather_layer_" + (armorType == LEGGINGS ? 2 : 1) + (type == null ? "" : "_" + type) + ".png";
		}
	}

	private static class LegacyRecord extends ItemRecord {

		LegacyRecord(String name) {
			super("netherlicious." + name);
			setTextureName("minecraft:record_wait");
		}

		@Override
		public ResourceLocation getRecordResource(String name) {
			return new ResourceLocation(Reference.MOD_ID, "music_disc." + recordName);
		}
	}
}
