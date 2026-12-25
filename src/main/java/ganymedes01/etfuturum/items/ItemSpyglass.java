package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemSpyglass extends BaseItem {

	private static final int USE_DURATION = 1200;

	public ItemSpyglass() {
		super("spyglass");
		setMaxStackSize(1);
		setFull3D();
	}

	public static boolean isSpyglass(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemSpyglass;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		player.setItemInUse(stack, getMaxItemUseDuration(stack));
		player.playSound(Reference.MCAssetVer + ":item.spyglass.use", 1, 1);
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	@Override
	public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int ticksLeft) {
		playStopSound(player);
	}

	@Override
	public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
		playStopSound(player);
		return stack;
	}

	private static void playStopSound(EntityPlayer player) {
		player.playSound(Reference.MCAssetVer + ":item.spyglass.stop_using", 1, 1);
	}
}
