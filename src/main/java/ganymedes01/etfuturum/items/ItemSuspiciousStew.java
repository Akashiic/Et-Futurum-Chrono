package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.tooltip.PotionTooltip;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class ItemSuspiciousStew extends ItemSoup {

	public static final String effectsList = "Effects";
	public static final String stewEffect = "EffectId";
	public static final String stewEffectDuration = "EffectDuration";
	public static final String stewEffectLevel = "EffectLevel";
	private static final int DEFAULT_DURATION = 160;
	//The potion ID should be set as a byte
	//The potion duration should be set as an int
	//The potion level should be set as a byte

	public ItemSuspiciousStew() {
		super(6);
		setTextureName("suspicious_stew");
		setUnlocalizedName(Utils.getUnlocalisedName("suspicious_stew"));
		setCreativeTab(null);
		setAlwaysEdible();
	}

	@Override
	public ItemStack onEaten(ItemStack p_77654_1_, World p_77654_2_, EntityPlayer p_77654_3_) {
		applyPotionEffects(p_77654_1_, p_77654_3_);
		return super.onEaten(p_77654_1_, p_77654_2_, p_77654_3_);
	}

	public void applyPotionEffects(ItemStack stack, EntityLivingBase eater) {
		if (hasPotion(stack) && eater != null) {
			NBTTagCompound nbtBase = stack.getTagCompound();
			if (nbtBase.hasKey(effectsList)) {
				NBTTagList list = (NBTTagList) nbtBase.getTag(effectsList);
				for (int i = 0; i < list.tagCount(); i++) {
					NBTTagCompound nbt = list.getCompoundTagAt(i);
					if (!nbt.hasKey(stewEffect) || nbt.getInteger(stewEffect) <= 0 || nbt.getInteger(stewEffect) >= Potion.potionTypes.length || Potion.potionTypes[nbt.getInteger(stewEffect)] == null)
						continue;
					int effectDuration = DEFAULT_DURATION;
					if (nbt.hasKey(stewEffectDuration)) {
						effectDuration = nbt.getInteger(stewEffectDuration);
					}
					effectDuration = effectDuration > 1 ? effectDuration : 1;
					eater.addPotionEffect(new PotionEffect(nbt.getInteger(stewEffect), effectDuration, nbt.getByte(stewEffectLevel)));
				}
			}
		}
	}

	/**
	 * What is in it can only be read in creative mode.
	 */
	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
		if (!ConfigFunctions.enableModernTooltips || player == null || !player.capabilities.isCreativeMode || !hasPotion(stack)) {
			return;
		}
		NBTTagList list = stack.getTagCompound().getTagList(effectsList, 10);
		List<PotionEffect> effects = new ArrayList<>();
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound nbt = list.getCompoundTagAt(i);
			int id = nbt.getInteger(stewEffect);
			if (id > 0 && id < Potion.potionTypes.length && Potion.potionTypes[id] != null) {
				effects.add(new PotionEffect(id, nbt.hasKey(stewEffectDuration) ? nbt.getInteger(stewEffectDuration) : DEFAULT_DURATION, nbt.getByte(stewEffectLevel)));
			}
		}
		if (!effects.isEmpty()) {
			PotionTooltip.add(effects, lines);
		}
	}

	public boolean hasPotion(ItemStack stack) {
		if (!stack.hasTagCompound())
			return false;
		return stack.getTagCompound().hasKey(effectsList);
	}

	@Override
	public boolean getShareTag() {
		return true;
	}
}
