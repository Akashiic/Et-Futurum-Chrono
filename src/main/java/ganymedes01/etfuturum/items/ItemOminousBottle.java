package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.tooltip.PotionTooltip;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Gives bad omen. The damage is the level of the effect, from 0 to 4.
 */
public class ItemOminousBottle extends BaseItem {

	private static final int LEVELS = 5;
	private static final int DRINK_TIME = 32;
	private static final int EFFECT_DURATION = 120000;

	public ItemOminousBottle() {
		super("ominous_bottle");
		setHasSubtypes(true);
	}

	private static PotionEffect createEffect(ItemStack stack) {
		return new PotionEffect(ModPotions.badOmen.id, EFFECT_DURATION, Math.min(stack.getItemDamage(), LEVELS - 1), true);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		player.setItemInUse(stack, getMaxItemUseDuration(stack));
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return DRINK_TIME;
	}

	@Override
	public EnumAction getItemUseAction(ItemStack stack) {
		return EnumAction.drink;
	}

	/**
	 * The bottle breaks, so nothing is left.
	 */
	@Override
	public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		if (!world.isRemote) {
			player.addPotionEffect(createEffect(stack));
			world.playSoundAtEntity(player, Reference.MCAssetVer + ":item.ominous_bottle.dispose", 1, 1);
		}
		return stack;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
		for (int i = 0; i < LEVELS; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		PotionEffect effect = createEffect(stack);
		if (ConfigFunctions.enableModernTooltips) {
			tooltip.add(PotionTooltip.getLine(effect));
			return;
		}
		String name = StatCollector.translateToLocal(effect.getEffectName()).trim();
		if (effect.getAmplifier() > 0) {
			name += " " + StatCollector.translateToLocal("potion.potency." + effect.getAmplifier()).trim();
		}
		tooltip.add(EnumChatFormatting.BLUE + name + " (" + Potion.getDurationString(effect) + ")");
	}
}
