package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.CompassNeedle;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/**
 * Points to where the player last died, in the same dimension.
 */
public class ItemRecoveryCompass extends BaseItem {

	private IIcon[] frames;

	public ItemRecoveryCompass() {
		super("recovery_compass");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		frames = new IIcon[CompassNeedle.FRAMES];
		for (int i = 0; i < frames.length; i++) {
			frames[i] = reg.registerIcon(String.format("recovery_compass_%02d", i));
		}
		itemIcon = frames[CompassNeedle.FRAMES / 2];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconIndex(ItemStack stack) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.theWorld == null || mc.thePlayer == null) {
			return itemIcon;
		}
		return frames[CompassNeedle.getFrame(stack, EtFuturumPlayer.get(mc.thePlayer).getDeathPosition(mc.theWorld.provider.dimensionId))];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(ItemStack stack, int pass) {
		return getIconIndex(stack);
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.uncommon;
	}
}
