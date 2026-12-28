package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.wither.WitherSpawnHelper;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockSkull;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

/**
 * Places wither skeleton skulls on the body of a wither.
 */
public class DispenserBehaviourWitherSpawning extends BehaviorDefaultDispenseItem {

	private static final int WITHER_SKELETON = 1;
	private static final int ON_FLOOR = 1;
	/** By facing. The rotation is in 16 steps. */
	private static final int[] ROTATION = {0, 0, 8, 0, 4, 12};

	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b/*getFacingDirection*/(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		if (stack.getItemDamage() != WITHER_SKELETON || !placeSkull(source.getWorld(), x, y, z, facing)) {
			return super.dispenseStack(source, stack);
		}
		stack.stackSize--;
		return stack;
	}

	/**
	 * @return If there is the body of a wither, and the skull is on it now. The last one brings the wither to life.
	 */
	static boolean placeSkull(World world, int x, int y, int z, EnumFacing facing) {
		if (world.difficultySetting == EnumDifficulty.PEACEFUL || y < CompatBelowCore.getMinY(world) + 2 || !world.isAirBlock(x, y, z) || !WitherSpawnHelper.checkWitherSpawnPotential(world, x, y, z)) {
			return false;
		}
		world.setBlock(x, y, z, Blocks.skull, ON_FLOOR, 3);
		if (world.getTileEntity(x, y, z) instanceof TileEntitySkull skull) {
			skull.func_152107_a/*setType*/(WITHER_SKELETON);
			skull.func_145903_a/*setRotation*/(ROTATION[facing.ordinal()]);
			((BlockSkull) Blocks.skull).func_149965_a/*trySpawnWither*/(world, x, y, z, skull);
		}
		return true;
	}
}
