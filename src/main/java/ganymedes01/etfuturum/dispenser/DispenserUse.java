package ganymedes01.etfuturum.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.List;

/**
 * Uses an item on what is in front of a dispenser. If there is nothing to use it on, the item does what it did before.
 */
public abstract class DispenserUse implements IBehaviorDispenseItem {

	private static final int SUCCESS_SOUND = 1000;
	private static final int FAIL_SOUND = 1001;
	private static final int SMOKE = 2000;

	private IBehaviorDispenseItem fallback;

	/**
	 * Call it after all mods have added their items.
	 */
	public final void register(Item item) {
		fallback = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item);
		BlockDispenser.dispenseBehaviorRegistry.putObject(item, this);
	}

	/**
	 * @return If the item stays in the dispenser when it can't be used here
	 */
	protected boolean isKept(World world, int x, int y, int z, ItemStack stack) {
		return false;
	}

	/**
	 * @return If only the game itself had a use for the item before, which is to drop it
	 */
	protected final boolean hasDefaultFallback() {
		return fallback == BlockDispenser.dispenseBehaviorRegistry.getObject(null);
	}

	/**
	 * @return What is left of the stack, or null if the item can't be used here
	 */
	protected abstract ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack);

	@Override
	public final ItemStack dispense(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b/*getFacingDirection*/(source.getBlockMetadata());
		World world = source.getWorld();
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		ItemStack left = use(world, x, y, z, source, stack);
		if (left == null && !isKept(world, x, y, z, stack)) {
			return fallback.dispense(source, stack);
		}
		if (left == null) {
			world.playAuxSFX(FAIL_SOUND, source.getXInt(), source.getYInt(), source.getZInt(), 0);
		} else {
			playSuccessSound(world, x, y, z, source);
		}
		world.playAuxSFX(SMOKE, source.getXInt(), source.getYInt(), source.getZInt(), facing.getFrontOffsetX() + 1 + (facing.getFrontOffsetZ() + 1) * 3);
		return left == null ? stack : left;
	}

	/**
	 * @param x Where the block in front of the dispenser is
	 */
	protected void playSuccessSound(World world, int x, int y, int z, IBlockSource source) {
		world.playAuxSFX(SUCCESS_SOUND, source.getXInt(), source.getYInt(), source.getZInt(), 0);
	}

	protected static ItemStack takeOne(ItemStack stack) {
		stack.stackSize--;
		return stack;
	}

	protected static ItemStack damage(World world, ItemStack stack) {
		if (stack.attemptDamageItem(1, world.rand)) {
			stack.stackSize--;
			stack.setItemDamage(0);
		}
		return stack;
	}

	/**
	 * Puts the new item where the used one was, or somewhere else if there are more of them.
	 */
	protected static ItemStack replaceOne(IBlockSource source, ItemStack stack, ItemStack result) {
		if (--stack.stackSize <= 0) {
			return result;
		}
		if (((TileEntityDispenser) source.getBlockTileEntity()).func_146019_a/*addItemStack*/(result.copy()) < 0) {
			EnumFacing facing = BlockDispenser.func_149937_b/*getFacingDirection*/(source.getBlockMetadata());
			BehaviorDefaultDispenseItem.doDispense(source.getWorld(), result, 6, facing, BlockDispenser.func_149939_a/*getDispensePosition*/(source));
		}
		return stack;
	}

	@SuppressWarnings("unchecked")
	protected static <T> List<T> getEntities(World world, int x, int y, int z, Class<T> type) {
		return world.getEntitiesWithinAABB(type, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
	}
}
