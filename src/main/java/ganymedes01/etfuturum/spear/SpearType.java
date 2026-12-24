package ganymedes01.etfuturum.spear;

import ganymedes01.etfuturum.ModMaterials;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Locale;

/**
 * All times are in ticks and all speeds in blocks per second.
 */
public enum SpearType {
	WOODEN(ToolMaterial.WOOD, "plankWood", 0.65F, 0.7F, 0.75F, 5, 14, 10, 15),
	STONE(ToolMaterial.STONE, "cobblestone", 0.75F, 0.82F, 0.7F, 4.5F, 13, 9, 13.75F),
	COPPER(ModMaterials.COPPER_TOOL, "ingotCopper", 0.85F, 0.82F, 0.65F, 4, 12, 8.25F, 12.5F),
	IRON(ToolMaterial.IRON, "ingotIron", 0.95F, 0.95F, 0.6F, 2.5F, 11, 6.75F, 11.25F),
	GOLDEN(ToolMaterial.GOLD, "ingotGold", 0.95F, 0.7F, 0.7F, 3.5F, 13, 8.5F, 13.75F),
	DIAMOND(ToolMaterial.EMERALD, "gemDiamond", 1.05F, 1.075F, 0.5F, 3, 10, 6.5F, 10),
	NETHERITE(ModMaterials.NETHERITE_TOOL, "ingotNetherite", 1.15F, 1.2F, 0.4F, 2.5F, 9, 5.5F, 8.75F);

	static final double KNOCKBACK_SPEED = 5.1D;
	static final double DAMAGE_SPEED = 4.6D;

	public final ToolMaterial material;
	public final String ore;
	/** Between two jabs, and how long one of them looks. */
	public final int attackTicks;
	/** Damage for each block per second. */
	public final float damageMultiplier;
	/** Until the spear is held forward. */
	public final int delayTicks;
	/** How long it can throw someone off a mount, counted from the end of the delay like the next two. */
	public final int dismountTicks;
	public final double dismountSpeed;
	public final int knockbackTicks;
	public final int damageTicks;

	SpearType(ToolMaterial material, String ore, float attackTime, float damageMultiplier, float delay, float dismountTime, double dismountSpeed, float knockbackTime, float damageTime) {
		this.material = material;
		this.ore = ore;
		this.attackTicks = (int) (attackTime * 20);
		this.damageMultiplier = damageMultiplier;
		this.delayTicks = (int) (delay * 20);
		this.dismountTicks = (int) (dismountTime * 20);
		this.dismountSpeed = dismountSpeed;
		this.knockbackTicks = (int) (knockbackTime * 20);
		this.damageTicks = (int) (damageTime * 20);
	}

	public String getName() {
		return name().toLowerCase(Locale.ROOT);
	}

	public boolean isRepairedWith(ItemStack stack) {
		if (stack != null) {
			int wanted = OreDictionary.getOreID(ore);
			for (int id : OreDictionary.getOreIDs(stack)) {
				if (id == wanted) {
					return true;
				}
			}
		}
		return false;
	}
}
