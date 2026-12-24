package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.items.ItemTadpoleBucket;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

public class DispenserBehaviourTadpoleBucket extends BehaviorDefaultDispenseItem {

	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		return ((ItemTadpoleBucket) stack.getItem()).empty(source.getWorld(), x, y, z, stack) ? new ItemStack(Items.bucket) : super.dispenseStack(source, stack);
	}
}
