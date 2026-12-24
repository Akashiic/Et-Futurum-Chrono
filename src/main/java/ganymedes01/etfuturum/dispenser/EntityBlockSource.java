package ganymedes01.etfuturum.dispenser;

import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Lets an entity shoot down items like a dispenser.
 */
public class EntityBlockSource implements IBlockSource {

	/** How far from its center a dispenser shoots. */
	private static final double DISPENSER_OFFSET = 0.7D;

	private final Entity entity;

	public EntityBlockSource(Entity entity) {
		this.entity = entity;
	}

	@Override
	public World getWorld() {
		return entity.worldObj;
	}

	@Override
	public double getX() {
		return entity.posX;
	}

	@Override
	public double getY() {
		return entity.posY + DISPENSER_OFFSET;
	}

	@Override
	public double getZ() {
		return entity.posZ;
	}

	@Override
	public int getXInt() {
		return MathHelper.floor_double(entity.posX);
	}

	@Override
	public int getYInt() {
		return MathHelper.floor_double(entity.posY);
	}

	@Override
	public int getZInt() {
		return MathHelper.floor_double(entity.posZ);
	}

	@Override
	public int getBlockMetadata() {
		return EnumFacing.DOWN.ordinal();
	}

	@Override
	public TileEntity getBlockTileEntity() {
		return null;
	}
}
