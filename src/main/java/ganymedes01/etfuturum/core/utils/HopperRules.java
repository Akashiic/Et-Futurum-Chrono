package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.blocks.BlockBeeHive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * How hoppers find items in newer versions.
 */
public final class HopperRules {

	/** Where the inside of the hopper begins */
	private static final double BOTTOM = 0.6875D;

	private HopperRules() {
	}

	/**
	 * @return If these are the coordinates of a block, not of a minecart
	 */
	public static boolean isBlock(double x, double y, double z) {
		return x == Math.floor(x) && y == Math.floor(y) && z == Math.floor(z);
	}

	public static boolean isEmpty(IInventory inventory) {
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			if (inventory.getStackInSlot(slot) != null) {
				return false;
			}
		}
		return true;
	}

	/**
	 * @return If the hopper has taken all of an item that lies in it or up to one block above
	 */
	public static boolean takeItemAbove(IHopper hopper) {
		World world = hopper.getWorldObj();
		double x = hopper.getXPos();
		double y = hopper.getYPos();
		double z = hopper.getZPos();
		if (hopper instanceof TileEntity) {
			int blockX = MathHelper.floor_double(x);
			int blockY = MathHelper.floor_double(y) + 1;
			int blockZ = MathHelper.floor_double(z);
			if (world.func_147469_q/*isBlockFullCube*/(blockX, blockY, blockZ) && !(world.getBlock(blockX, blockY, blockZ) instanceof BlockBeeHive)) {
				return false;
			}
		} else {
			x -= 0.5D;
			z -= 0.5D;
			if (hopper instanceof Entity minecart) {
				y = minecart.boundingBox.minY;
			}
		}
		return takeItem(hopper, world, AxisAlignedBB.getBoundingBox(x, y + BOTTOM, z, x + 1, y + 2, z + 1));
	}

	/**
	 * @return If the hopper has taken all of an item in the area
	 */
	@SuppressWarnings("unchecked")
	public static boolean takeItem(IHopper hopper, World world, AxisAlignedBB area) {
		for (EntityItem item : (List<EntityItem>) world.getEntitiesWithinAABB(EntityItem.class, area)) {
			if (item.isEntityAlive() && TileEntityHopper.func_145898_a(hopper, item)) {
				return true;
			}
		}
		return false;
	}
}
