package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.core.handlers.WolfArmorHandler;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;

public class DispenserBehaviourWolfArmor extends BehaviorDefaultDispenseItem {

	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		for (Object wolf : source.getWorld().getEntitiesWithinAABB(EntityWolf.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
			if (WolfArmorHandler.canWearArmor((EntityWolf) wolf)) {
				WolfArmorHandler.equip((EntityWolf) wolf, stack);
				stack.stackSize--;
				return stack;
			}
		}
		return super.dispenseStack(source, stack);
	}
}
