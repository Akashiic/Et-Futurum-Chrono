package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.advancement.NetherAdvancement;
import ganymedes01.etfuturum.entities.EntityStrider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemFungusOnAStick extends BaseItem {

	public ItemFungusOnAStick() {
		super("warped_fungus_on_a_stick");
		setMaxStackSize(1);
		setMaxDamage(100);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isFull3D() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldRotateAroundWhenRendering() {
		return true;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote && player.ridingEntity instanceof EntityStrider strider && strider.boost()) {
			NetherAdvancement.RIDE_STRIDER.award(player);
			stack.damageItem(1, player);
			if (stack.stackSize == 0) {
				ItemStack rod = new ItemStack(Items.fishing_rod);
				rod.setTagCompound(stack.getTagCompound());
				return rod;
			}
		}
		return stack;
	}
}
