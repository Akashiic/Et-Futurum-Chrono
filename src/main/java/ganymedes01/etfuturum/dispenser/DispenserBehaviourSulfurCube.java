package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntitySulfurCube;
import ganymedes01.etfuturum.entities.SulfurCubeArchetype;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;

/**
 * Lets the sulfur cube in front of the dispenser absorb a block, shears it off, or lights it. Without one the item does what it did before.
 */
public class DispenserBehaviourSulfurCube implements IBehaviorDispenseItem {

	private static final int SUBTYPES = 16;

	private final IBehaviorDispenseItem fallback;

	private DispenserBehaviourSulfurCube(IBehaviorDispenseItem fallback) {
		this.fallback = fallback;
	}

	/**
	 * Call it after all mods have added their blocks.
	 */
	public static void registerAll() {
		register(Items.shears);
		register(Items.flint_and_steel);
		for (Object item : Item.itemRegistry) {
			if (item instanceof ItemBlock && isAbsorbed((ItemBlock) item)) {
				register((ItemBlock) item);
			}
		}
	}

	private static boolean isAbsorbed(ItemBlock item) {
		for (int meta = 0; meta < (item.getHasSubtypes() ? SUBTYPES : 1); meta++) {
			if (SulfurCubeArchetype.of(new ItemStack(item, 1, meta)) != null) {
				return true;
			}
		}
		return false;
	}

	private static void register(Item item) {
		IBehaviorDispenseItem fallback = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item);
		BlockDispenser.dispenseBehaviorRegistry.putObject(item, new DispenserBehaviourSulfurCube(fallback));
	}

	@Override
	public ItemStack dispense(IBlockSource source, ItemStack stack) {
		EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
		int x = source.getXInt() + facing.getFrontOffsetX();
		int y = source.getYInt() + facing.getFrontOffsetY();
		int z = source.getZInt() + facing.getFrontOffsetZ();
		for (Object cube : source.getWorld().getEntitiesWithinAABB(EntitySulfurCube.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
			if (use((EntitySulfurCube) cube, stack)) {
				source.getWorld().playAuxSFX(1000, source.getXInt(), source.getYInt(), source.getZInt(), 0);
				return stack;
			}
		}
		return fallback.dispense(source, stack);
	}

	private static boolean use(EntitySulfurCube cube, ItemStack stack) {
		if (stack.getItem() == Items.shears) {
			if (!cube.canBeSheared()) {
				return false;
			}
			cube.shear();
			damage(cube, stack);
			return true;
		}
		if (stack.getItem() == Items.flint_and_steel) {
			if (!cube.canExplode()) {
				return false;
			}
			cube.prime(false);
			damage(cube, stack);
			return true;
		}
		if (!cube.absorb(stack)) {
			return false;
		}
		stack.stackSize--;
		return true;
	}

	private static void damage(EntitySulfurCube cube, ItemStack stack) {
		if (stack.attemptDamageItem(1, cube.getRNG())) {
			stack.stackSize--;
		}
	}
}
