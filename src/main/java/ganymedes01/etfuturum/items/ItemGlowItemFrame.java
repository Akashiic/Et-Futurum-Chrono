package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.entities.EntityGlowItemFrame;
import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

/**
 * Vanilla's item for hanging entities only knows its own two.
 */
public class ItemGlowItemFrame extends BaseItem {

	public ItemGlowItemFrame() {
		super("glow_item_frame");
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (side < 2 && !ConfigFunctions.enableModernItemFrames || !player.canPlayerEdit(x, y, z, side, stack)) {
			return false;
		}
		EntityGlowItemFrame frame = new EntityGlowItemFrame(world, x, y, z, side == 1 ? ItemFrames.UP : side == 0 ? ItemFrames.DOWN : Direction.facingToDirection[side]);
		if (frame.onValidSurface()) {
			if (!world.isRemote) {
				world.spawnEntityInWorld(frame);
			}
			stack.stackSize--;
		}
		return true;
	}
}
