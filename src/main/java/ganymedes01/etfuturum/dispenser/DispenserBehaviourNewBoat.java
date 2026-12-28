package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.items.ItemNewBoat;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

/**
 * Puts the boat on the water in front of the dispenser, like it does with those of vanilla.
 */
public class DispenserBehaviourNewBoat extends BehaviorDefaultDispenseItem {

	private static final double WIDTH = 1.375D;

	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		World world = source.getWorld();
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		Material material = world.getBlock(x, y, z).getMaterial();
		boolean isInWater = material == Material.water;
		if (!isInWater && (material != Material.air || world.getBlock(x, y - 1, z).getMaterial() != Material.water)) {
			return super.dispenseStack(source, stack);
		}
		EntityNewBoat boat = stack.getItem() instanceof ItemNewBoat item ? item.createBoat(world, stack) : new EntityNewBoat(world);
		double distance = 0.5D + WIDTH / 2;
		float yaw = facing.getFrontOffsetX() != 0 ? -90 * facing.getFrontOffsetX() : facing.getFrontOffsetZ() < 0 ? 180 : 0;
		boat.setPositionAndRotation(source.getX() + facing.getFrontOffsetX() * distance, y + (isInWater ? 1 : 0), source.getZ() + facing.getFrontOffsetZ() * distance, yaw, 0);
		world.spawnEntityInWorld(boat);
		stack.splitStack(1);
		return stack;
	}
}
