package ganymedes01.etfuturum.items;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Holds as many items as a stack, of any kinds. The damage is 0 for the plain one, or 1 + the damage of the wool of its color.
 */
public class ItemBundle extends BaseSubtypesItem implements IChangesWhileUsed {

	private static final int USE_DURATION = 200;
	private static final int REPEAT_DELAY = 10;
	private static final int REPEAT_INTERVAL = 2;
	private static final int MAX_LINES = 8;

	@SideOnly(Side.CLIENT)
	private IIcon[] backIcons;
	@SideOnly(Side.CLIENT)
	private IIcon[] frontIcons;

	public ItemBundle() {
		super(getTypes());
		setUnlocalizedNameWithPrefix("bundle");
		setMaxStackSize(1);
	}

	private static String[] getTypes() {
		String[] types = new String[ModRecipes.dye_names.length + 1];
		types[0] = "bundle";
		for (int i = 1; i < types.length; i++) {
			types[i] = ModRecipes.dye_names[i - 1] + "_bundle";
		}
		return types;
	}

	public static boolean isBundle(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemBundle;
	}

	public static void playSound(EntityPlayer player, String sound) {
		player.playSound(Reference.MCAssetVer + ":item.bundle." + sound, sound.equals("insert_fail") ? 1 : 0.8F, sound.equals("insert_fail") ? 1 : 0.8F + player.worldObj.rand.nextFloat() * 0.4F);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		player.setItemInUse(stack, getMaxItemUseDuration(stack));
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	/**
	 * Throws one stack at once, and the others while the button is held.
	 */
	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int ticksLeft) {
		int ticks = USE_DURATION - ticksLeft;
		if (player.worldObj.isRemote || ticks != 0 && (ticks < REPEAT_DELAY || ticks % REPEAT_INTERVAL != 0)) {
			return;
		}
		BundleContents contents = new BundleContents(stack);
		ItemStack dropped = contents.removeOne();
		if (dropped != null) {
			contents.save();
			player.dropPlayerItemWithRandomChoice(dropped, true);
			player.worldObj.playSoundAtEntity(player, Reference.MCAssetVer + ":item.bundle.drop_contents", 0.8F, 0.8F + itemRand.nextFloat() * 0.4F);
		}
	}

	/**
	 * There is a picture of the contents under the name, but not if another mod draws the tooltips.
	 */
	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		if (!Loader.isModLoaded("NotEnoughItems")) {
			return;
		}
		BundleContents contents = new BundleContents(stack);
		tooltip.add(StatCollector.translateToLocalFormatted("item.etfuturum.bundle.fullness", (int) Math.round(contents.getWeight() * 64), 64));
		List<ItemStack> items = contents.getItems();
		for (int i = 0; i < items.size(); i++) {
			if (i == MAX_LINES && i < contents.getSelected() + 1) {
				tooltip.add(getLine(contents.getSelectedItem(), true));
			}
			if (i >= MAX_LINES) {
				tooltip.add(StatCollector.translateToLocalFormatted("item.etfuturum.bundle.more", items.size() - MAX_LINES));
				break;
			}
			tooltip.add(getLine(items.get(i), i == contents.getSelected()));
		}
	}

	private static String getLine(ItemStack stack, boolean selected) {
		return (selected ? EnumChatFormatting.WHITE + "> " : "") + stack.stackSize + " x " + stack.getDisplayName();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		super.registerIcons(reg);
		backIcons = new IIcon[types.length];
		frontIcons = new IIcon[types.length];
		for (int i = 0; i < types.length; i++) {
			backIcons[i] = reg.registerIcon(types[i] + "_open_back");
			frontIcons[i] = reg.registerIcon(types[i] + "_open_front");
		}
	}

	@SideOnly(Side.CLIENT)
	public IIcon getOpenIcon(ItemStack stack, boolean front) {
		return (front ? frontIcons : backIcons)[stack.getItemDamage() % types.length];
	}
}
