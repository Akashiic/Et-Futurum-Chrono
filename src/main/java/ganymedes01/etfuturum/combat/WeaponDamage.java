package ganymedes01.etfuturum.combat;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.ModMaterials;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/**
 * The attack damage that the tools and weapons of the game and of this mod have in newer versions. Those of other mods stay as they are, and so
 * does one that another mod has changed.
 */
public final class WeaponDamage {

	private static final float OLD_SWORD = 4;
	private static final float OLD_AXE = 3;
	private static final float OLD_PICKAXE = 2;
	private static final float OLD_SHOVEL = 1;
	private static final float SWORD = 3;
	private static final float PICKAXE = 1;
	private static final float SHOVEL = 1.5F;

	private WeaponDamage() {
	}

	/**
	 * @param modern False to give them the damage of this version back
	 */
	public static synchronized void apply(boolean modern) {
		for (Item item : new Item[]{
				Items.wooden_sword, Items.wooden_axe, Items.wooden_pickaxe, Items.wooden_shovel,
				Items.stone_sword, Items.stone_axe, Items.stone_pickaxe, Items.stone_shovel,
				Items.iron_sword, Items.iron_axe, Items.iron_pickaxe, Items.iron_shovel,
				Items.golden_sword, Items.golden_axe, Items.golden_pickaxe, Items.golden_shovel,
				Items.diamond_sword, Items.diamond_axe, Items.diamond_pickaxe, Items.diamond_shovel,
		}) {
			apply(item, modern);
		}
		for (ModItems item : new ModItems[]{
				ModItems.COPPER_SWORD, ModItems.COPPER_AXE, ModItems.COPPER_PICKAXE, ModItems.COPPER_SHOVEL,
				ModItems.NETHERITE_SWORD, ModItems.NETHERITE_AXE, ModItems.NETHERITE_PICKAXE, ModItems.NETHERITE_SPADE,
		}) {
			if (item.isEnabled()) {
				apply(item.get(), modern);
			}
		}
	}

	private static void apply(Item item, boolean modern) {
		if (item instanceof ItemSword sword) {
			sword.field_150934_a/*attackDamage*/ = change(sword.field_150934_a, sword.field_150933_b/*toolMaterial*/, OLD_SWORD, SWORD, modern);
		} else if (item instanceof ItemTool tool) {
			ToolMaterial material = tool.func_150913_i/*getToolMaterial*/();
			if (item instanceof ItemAxe) {
				tool.damageVsEntity = change(tool.damageVsEntity, material, OLD_AXE, getAxeDamage(material), modern);
			} else if (item instanceof ItemPickaxe) {
				tool.damageVsEntity = change(tool.damageVsEntity, material, OLD_PICKAXE, PICKAXE, modern);
			} else if (item instanceof ItemSpade) {
				tool.damageVsEntity = change(tool.damageVsEntity, material, OLD_SHOVEL, SHOVEL, modern);
			}
		}
	}

	private static float change(float damage, ToolMaterial material, float old, float modern, boolean toModern) {
		old += material.getDamageVsEntity();
		modern += material.getDamageVsEntity();
		return damage == (toModern ? old : modern) ? toModern ? modern : old : damage;
	}

	private static float getAxeDamage(ToolMaterial material) {
		if (material == ToolMaterial.STONE || material == ModMaterials.COPPER_TOOL) {
			return 7;
		}
		return material == ToolMaterial.EMERALD || material == ModMaterials.NETHERITE_TOOL ? 5 : 6;
	}
}
