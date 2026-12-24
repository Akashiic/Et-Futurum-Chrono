package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntityWindCharge;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.Random;

public class DispenserBehaviourWindCharge extends BehaviorDefaultDispenseItem {

	private static final double SPREAD = 0.11485D;

	@Override
	protected ItemStack dispenseStack(IBlockSource block, ItemStack stack) {
		World world = block.getWorld();
		EnumFacing facing = BlockDispenser.func_149937_b/*getFacing*/(block.getBlockMetadata());
		EntityWindCharge charge = new EntityWindCharge(world, block.getX() + facing.getFrontOffsetX(), block.getY() + facing.getFrontOffsetY(), block.getZ() + facing.getFrontOffsetZ());
		charge.setVelocity(getSpeed(world.rand, facing.getFrontOffsetX()), getSpeed(world.rand, facing.getFrontOffsetY()), getSpeed(world.rand, facing.getFrontOffsetZ()));
		world.spawnEntityInWorld(charge);
		stack.splitStack(1);
		return stack;
	}

	private static double getSpeed(Random random, int direction) {
		return direction + SPREAD * (random.nextDouble() - random.nextDouble());
	}

	@Override
	protected void playDispenseSound(IBlockSource block) {
		float pitch = 0.4F / (block.getWorld().rand.nextFloat() * 0.4F + 0.8F);
		block.getWorld().playSoundEffect(block.getX(), block.getY(), block.getZ(), Reference.MCAssetVer + ":entity.wind_charge.throw", 0.5F, pitch);
	}
}
