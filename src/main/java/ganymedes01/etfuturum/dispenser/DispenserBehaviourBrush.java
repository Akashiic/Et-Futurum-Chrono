package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntityArmadillo;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;

/**
 * Brushes the armadillo in front of it. If there is none, the brush stays in the dispenser.
 */
public class DispenserBehaviourBrush extends BehaviorDefaultDispenseItem {

	private boolean success;

	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		success = false;
		for (Object armadillo : source.getWorld().getEntitiesWithinAABB(EntityArmadillo.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
			if (((EntityArmadillo) armadillo).brushOffScute(null)) {
				success = true;
				if (stack.attemptDamageItem(EntityArmadillo.BRUSH_DAMAGE, source.getWorld().rand)) {
					stack.stackSize = 0;
				}
				break;
			}
		}
		return stack;
	}

	@Override
	protected void playDispenseSound(IBlockSource source) {
		source.getWorld().playAuxSFX(success ? 1000 : 1001, source.getXInt(), source.getYInt(), source.getZInt(), 0);
	}
}
