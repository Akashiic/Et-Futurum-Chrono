package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.items.ItemMobSpawnEgg;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

/**
 * The same as the game does for its own spawn egg.
 */
public class DispenserBehaviourMobSpawnEgg extends BehaviorDefaultDispenseItem {

	@Override
	public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		double x = source.getX() + facing.getFrontOffsetX();
		double y = source.getYInt() + 0.2D;
		double z = source.getZ() + facing.getFrontOffsetZ();
		ItemMobSpawnEgg.spawn(source.getWorld(), stack, x, y, z);
		stack.splitStack(1);
		return stack;
	}
}
