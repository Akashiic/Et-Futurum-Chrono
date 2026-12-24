package ganymedes01.etfuturum.trim;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * A pattern and its material, which the smithing table puts on armor. It is only for show.
 */
public final class ArmorTrim {

	private static final String TAG = "Trim";
	private static final String PATTERN = "pattern";
	private static final String MATERIAL = "material";
	private static final String PREFIX = "minecraft:";

	public final TrimPattern pattern;
	public final TrimMaterial material;

	public ArmorTrim(TrimPattern pattern, TrimMaterial material) {
		this.pattern = pattern;
		this.material = material;
	}

	/**
	 * Armor of other mods can have a model of its own, where the patterns don't fit.
	 */
	public static boolean canHaveTrim(ItemStack stack) {
		if (!(stack.getItem() instanceof ItemArmor) || ((ItemArmor) stack.getItem()).armorType > 3) {
			return false;
		}
		if (ConfigBlocksItems.trimModdedArmor) {
			return true;
		}
		UniqueIdentifier id = GameRegistry.findUniqueIdentifierFor(stack.getItem());
		return id != null && (id.modId.equals("minecraft") || id.modId.equals(Reference.MOD_ID));
	}

	/**
	 * @return The trim of the item, or null
	 */
	public static ArmorTrim get(ItemStack stack) {
		if (stack == null || !stack.hasTagCompound() || !stack.getTagCompound().hasKey(TAG, 10) || !(stack.getItem() instanceof ItemArmor)) {
			return null;
		}
		NBTTagCompound nbt = stack.getTagCompound().getCompoundTag(TAG);
		TrimPattern pattern = TrimPattern.byName(withoutPrefix(nbt.getString(PATTERN)));
		TrimMaterial material = TrimMaterial.byName(withoutPrefix(nbt.getString(MATERIAL)));
		return pattern == null || material == null ? null : new ArmorTrim(pattern, material);
	}

	private static String withoutPrefix(String name) {
		return name.startsWith(PREFIX) ? name.substring(PREFIX.length()) : name;
	}

	public void set(ItemStack stack) {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setString(PATTERN, PREFIX + pattern.name);
		nbt.setString(MATERIAL, PREFIX + material.name);
		stack.setTagInfo(TAG, nbt);
	}

	public boolean isSame(ArmorTrim other) {
		return other != null && pattern == other.pattern && material == other.material;
	}
}
