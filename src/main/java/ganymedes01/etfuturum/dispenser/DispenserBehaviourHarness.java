package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntityHappyGhast;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;

public class DispenserBehaviourHarness extends BehaviorDefaultDispenseItem {

	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		for (Object ghast : source.getWorld().getEntitiesWithinAABB(EntityHappyGhast.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
			if (((EntityHappyGhast) ghast).equipHarness(stack)) {
				stack.stackSize--;
				return stack;
			}
		}
		return super.dispenseStack(source, stack);
	}
}
