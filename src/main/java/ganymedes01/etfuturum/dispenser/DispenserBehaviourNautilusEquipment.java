package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;

/**
 * Puts a saddle or armor on the nautilus in front of the dispenser. Without one the item does what it did before.
 */
public class DispenserBehaviourNautilusEquipment implements IBehaviorDispenseItem {

	private final IBehaviorDispenseItem fallback;

	private DispenserBehaviourNautilusEquipment(IBehaviorDispenseItem fallback) {
		this.fallback = fallback;
	}

	public static void register(Item item) {
		IBehaviorDispenseItem fallback = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item);
		BlockDispenser.dispenseBehaviorRegistry.putObject(item, new DispenserBehaviourNautilusEquipment(fallback));
	}

	@Override
	public ItemStack dispense(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		for (Object nautilus : source.getWorld().getEntitiesWithinAABB(EntityAbstractNautilus.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
			if (((EntityAbstractNautilus) nautilus).equip(stack)) {
				stack.stackSize--;
				source.getWorld().playAuxSFX(1000, source.getXInt(), source.getYInt(), source.getZInt(), 0);
				return stack;
			}
		}
		return fallback.dispense(source, stack);
	}
}
