package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.List;

public class ItemSulfurCubeBucket extends ItemMobBucket {

	public ItemSulfurCubeBucket(boolean enabled) {
		super(enabled, "sulfur_cube_bucket", "sulfur_cube", false, EntitySulfurCube::new);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
		ItemStack block = stack.hasTagCompound() ? EntitySulfurCube.readContent(stack.getTagCompound()) : null;
		if (block != null) {
			lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("entity.etfuturum.sulfur_cube.content", block.getDisplayName()));
		}
	}
}
