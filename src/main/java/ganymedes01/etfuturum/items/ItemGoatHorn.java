package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Can be heard from far away. The damage is the instrument, the first ones come from normal goats and the others from screaming ones.
 */
public class ItemGoatHorn extends BaseItem {

	public static final int REGULAR_INSTRUMENTS = 4;
	private static final String[] INSTRUMENTS = {"ponder", "sing", "seek", "feel", "admire", "call", "yearn", "dream"};

	private static final int DURATION = 140;
	/** Sounds are heard from 16 times as many blocks. */
	private static final float VOLUME = 16;

	public ItemGoatHorn() {
		super("goat_horn");
		setHasSubtypes(true);
		setMaxStackSize(1);
	}

	private static int getInstrument(ItemStack stack) {
		return Math.min(stack.getItemDamage(), INSTRUMENTS.length - 1);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!EtFuturumPlayer.get(player).startGoatHornCooldown(world.getTotalWorldTime(), DURATION)) {
			return stack;
		}
		player.setItemInUse(stack, getMaxItemUseDuration(stack));
		if (!world.isRemote) {
			world.playSoundAtEntity(player, Reference.MCAssetVer + ":item.goat_horn.sound." + getInstrument(stack), VOLUME, 1);
			VibrationManager.emit(VibrationEvent.INSTRUMENT_PLAY, player);
		}
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return DURATION;
	}

	@Override
	public EnumAction getItemUseAction(ItemStack stack) {
		return EnumAction.bow;
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.uncommon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
		for (int i = 0; i < INSTRUMENTS.length; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("instrument.etfuturum." + INSTRUMENTS[getInstrument(stack)] + "_goat_horn"));
	}
}
