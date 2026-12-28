package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

/**
 * The metadata is the distance to the next scaffolding that stands on something, plus 8 if there is air below.
 */
public class BlockScaffolding extends BlockQuadModel {

	public static final int MAX_DISTANCE = 7;
	private static final int BOTTOM = 8;
	private static final double CLIMB_SPEED = 0.2D;
	private static final double MAX_FALL_SPEED = 0.15D;
	private static final float[][] STABLE_BOXES = {{0, 14, 0, 16, 16, 16}, {0, 0, 0, 2, 16, 2}, {14, 0, 0, 16, 16, 2}, {0, 0, 14, 2, 16, 16}, {14, 0, 14, 16, 16, 16}};
	private static final float[][] BOTTOM_BOXES = {{0, 0, 0, 16, 2, 16}};
	private static final float[][] UNSTABLE_BOXES = {{0, 14, 0, 16, 16, 16}, {0, 0, 0, 16, 2, 16}, {0, 2, 0, 2, 14, 2}, {14, 2, 0, 16, 14, 2}, {0, 2, 14, 2, 14, 16}, {14, 2, 14, 16, 14, 16}};

	public BlockScaffolding() {
		super(Material.circuits, "scaffolding", "scaffolding_top", "scaffolding_side", "scaffolding_bottom");
		setHardness(0);
		setBlockSound(ModSounds.soundScaffolding);
	}

	/**
	 * @return The distance a scaffolding at this position would have, {@link #MAX_DISTANCE} is too far
	 */
	public static int getDistance(IBlockAccess world, int x, int y, int z) {
		int distance = MAX_DISTANCE;
		Block below = world.getBlock(x, y - 1, z);
		if (below instanceof BlockScaffolding) {
			distance = world.getBlockMetadata(x, y - 1, z) & 7;
		} else if (below.isSideSolid(world, x, y - 1, z, ForgeDirection.UP)) {
			return 0;
		}
		for (int side = 2; side < 6; side++) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			if (world.getBlock(x + direction.offsetX, y, z + direction.offsetZ) instanceof BlockScaffolding) {
				distance = Math.min(distance, (world.getBlockMetadata(x + direction.offsetX, y, z + direction.offsetZ) & 7) + 1);
			}
		}
		return distance;
	}

	private int getMeta(World world, int x, int y, int z) {
		int distance = getDistance(world, x, y, z);
		return distance > 0 && world.getBlock(x, y - 1, z) != this ? distance | BOTTOM : distance;
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && getDistance(world, x, y, z) < MAX_DISTANCE;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return getMeta(world, x, y, z);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		world.scheduleBlockUpdate(x, y, z, this, 1);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		world.scheduleBlockUpdate(x, y, z, this, 1);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (world.isRemote) {
			return;
		}
		int oldMeta = world.getBlockMetadata(x, y, z);
		int meta = getMeta(world, x, y, z);
		if ((meta & 7) < MAX_DISTANCE) {
			if (meta != oldMeta) {
				world.setBlockMetadataWithNotify(x, y, z, meta, 3);
			}
		} else if ((oldMeta & 7) == MAX_DISTANCE) {
			world.spawnEntityInWorld(new EntityFallingBlock(world, x + 0.5D, y + 0.5D, z + 0.5D, this, meta));
		} else {
			world.func_147480_a/*breakBlock*/(x, y, z, true);
		}
	}

	@Override
	public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
		return !entity.isSneaking(); //Ladders would hold sneaking players, but here they go down
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!(entity instanceof EntityLivingBase living) || entity.boundingBox.minY >= y + 1) {
			return;
		}
		entity.fallDistance = 0;
		if (living.isJumping) {
			entity.motionY = CLIMB_SPEED;
		} else if (entity.motionY < -MAX_FALL_SPEED) {
			entity.motionY = -MAX_FALL_SPEED;
		}
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity) {
		float[][] boxes = null;
		if (entity != null) {
			double feet = entity.boundingBox.minY + 1.0E-5D;
			int meta = world.getBlockMetadata(x, y, z);
			if (feet >= y + 1 && !entity.isSneaking()) {
				boxes = STABLE_BOXES;
			} else if ((meta & 7) != 0 && (meta & BOTTOM) != 0 && feet >= y) {
				boxes = BOTTOM_BOXES;
			}
		}
		if (boxes == null) {
			return;
		}
		for (float[] box : boxes) {
			AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(x + box[0] / 16, y + box[1] / 16, z + box[2] / 16, x + box[3] / 16, y + box[4] / 16, z + box[5] / 16);
			if (mask.intersectsWith(bounds)) {
				list.add(bounds);
			}
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
		return side == ForgeDirection.UP;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return FULL_CUBE;
	}

	/**
	 * It is only easy to click on for someone who builds with it.
	 */
	@Override
	public float[][] getOutlineBoxes(IBlockAccess world, int x, int y, int z) {
		if (EtFuturum.proxy.isClientHolding(this)) {
			return FULL_CUBE;
		}
		return (world.getBlockMetadata(x, y, z) & BOTTOM) != 0 ? UNSTABLE_BOXES : STABLE_BOXES;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return (world.getBlockMetadata(x, y, z) & BOTTOM) != 0 ? FurnitureModels.SCAFFOLDING_BOTTOM : FurnitureModels.SCAFFOLDING;
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.SCAFFOLDING;
	}
}
