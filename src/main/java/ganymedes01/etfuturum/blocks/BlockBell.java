package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.entities.ProjectileHits;
import ganymedes01.etfuturum.entities.villager.routine.VillagerMind;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityBell;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The metadata is the direction, plus 4 times how it is attached. On a wall it is the direction of the wall.
 */
public class BlockBell extends BlockQuadModel implements IProjectileTarget {

	private static final int FLOOR = 0;
	private static final int CEILING = 1;
	private static final int WALL = 2;
	private static final int BETWEEN_WALLS = 3;
	private static final float MAX_HIT_HEIGHT = 0.8124F;
	private static final float[] TOP = {5, 6, 5, 11, 13, 11};
	private static final float[] BOTTOM = {4, 4, 4, 12, 6, 12};
	private static final float[][][][] BOXES = {
			HorizontalFacing.turnBoxes(new float[]{0, 0, 4, 16, 16, 12}),
			HorizontalFacing.turnBoxes(TOP, BOTTOM, new float[]{7, 13, 7, 9, 16, 9}),
			HorizontalFacing.turnBoxes(TOP, BOTTOM, new float[]{7, 13, 0, 9, 15, 13}),
			HorizontalFacing.turnBoxes(TOP, BOTTOM, new float[]{7, 13, 0, 9, 15, 16})
	};

	public BlockBell() {
		super(Material.iron, "bell", "planks_big_oak", "stone", "bell_body");
		setHardness(5.0F);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(ModSounds.soundAnvil);
		setBlockTextureName("bell");
	}

	private static int getAttachment(int meta) {
		return meta >> 2 & 3;
	}

	private static boolean isSolid(World world, int x, int y, int z, ForgeDirection direction) {
		return world.isSideSolid(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ, direction.getOpposite());
	}

	private static boolean canStay(World world, int x, int y, int z, int meta) {
		return switch (getAttachment(meta)) {
			case FLOOR -> isSolid(world, x, y, z, ForgeDirection.DOWN);
			case CEILING -> BlockHangingSign.canHangFrom(world, x, y + 1, z);
			default -> isSolid(world, x, y, z, HorizontalFacing.getDirection(meta));
		};
	}

	@Override
	public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
		ForgeDirection direction = ForgeDirection.getOrientation(side).getOpposite();
		return isSolid(world, x, y, z, ForgeDirection.DOWN) || BlockHangingSign.canHangFrom(world, x, y + 1, z) || side > 1 && isSolid(world, x, y, z, direction);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		if (side > 1) {
			ForgeDirection wall = ForgeDirection.getOrientation(side).getOpposite();
			int facing = HorizontalFacing.getFacing(wall);
			if (isSolid(world, x, y, z, wall)) {
				return facing | (isSolid(world, x, y, z, wall.getOpposite()) ? BETWEEN_WALLS : WALL) << 2;
			}
		}
		boolean floor = isSolid(world, x, y, z, ForgeDirection.DOWN);
		return (side == 0 && BlockHangingSign.canHangFrom(world, x, y + 1, z) || !floor ? CEILING : FLOOR) << 2;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int meta = world.getBlockMetadata(x, y, z);
		if (getAttachment(meta) < WALL) {
			world.setBlockMetadataWithNotify(x, y, z, meta & 12 | (HorizontalFacing.getFacingTowards(placer) + 2 & 3), 3);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (world.isRemote) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		int attachment = getAttachment(meta);
		if (attachment >= WALL) {
			ForgeDirection direction = HorizontalFacing.getDirection(meta);
			boolean wall = isSolid(world, x, y, z, direction);
			boolean otherWall = isSolid(world, x, y, z, direction.getOpposite());
			if (attachment == WALL && wall && otherWall) {
				world.setBlockMetadataWithNotify(x, y, z, meta & 3 | BETWEEN_WALLS << 2, 3);
			} else if (attachment == BETWEEN_WALLS && wall != otherWall) {
				world.setBlockMetadataWithNotify(x, y, z, (wall ? meta & 3 : meta + 2 & 3) | WALL << 2, 3);
			}
			meta = world.getBlockMetadata(x, y, z);
		}
		if (!canStay(world, x, y, z, meta)) {
			dropBlockAsItem(world, x, y, z, meta, 0);
			world.setBlockToAir(x, y, z);
			return;
		}
		if (world.getTileEntity(x, y, z) instanceof TileEntityBell bell) {
			boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
			if (bell.setPowered(powered) && powered) {
				ring(world, x, y, z, null, HorizontalFacing.getDirection(meta));
			}
		}
	}

	/**
	 * @return If a hit on this side makes the bell swing
	 */
	private static boolean isProperSide(int meta, ForgeDirection side) {
		int facing = HorizontalFacing.getFacing(side);
		if (facing < 0) {
			return false;
		}
		return switch (getAttachment(meta)) {
			case FLOOR -> (facing - meta & 1) == 0;
			case CEILING -> true;
			default -> (facing - meta & 1) == 1;
		};
	}

	/**
	 * Rings it without anything that has hit it.
	 */
	public void ring(World world, int x, int y, int z) {
		ring(world, x, y, z, null, HorizontalFacing.getDirection(world.getBlockMetadata(x, y, z)));
	}

	private void ring(World world, int x, int y, int z, Entity source, ForgeDirection side) {
		if (world.isRemote) {
			return;
		}
		world.addBlockEvent(x, y, z, this, TileEntityBell.EVENT_RING, side.ordinal());
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.bell.use", 2, 1);
		VillagerMind.onBellRung(world, x, y, z);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, source, this);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ForgeDirection direction = ForgeDirection.getOrientation(side);
		if (hitY > MAX_HIT_HEIGHT || !isProperSide(world.getBlockMetadata(x, y, z), direction)) {
			return false;
		}
		ring(world, x, y, z, player, direction);
		return true;
	}

	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit) {
		ForgeDirection side = ForgeDirection.getOrientation(hit.sideHit);
		if (hit.hitVec.yCoord - y <= MAX_HIT_HEIGHT && isProperSide(world.getBlockMetadata(x, y, z), side)) {
			ring(world, x, y, z, projectile, side);
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (world.isRemote || !ProjectileHits.isUnhandledProjectile(entity) || !(world.getTileEntity(x, y, z) instanceof TileEntityBell bell) || bell.wasHitBy(entity)) {
			return;
		}
		AxisAlignedBB reach = entity.boundingBox.addCoord(entity.motionX, entity.motionY, entity.motionZ).expand(0.1D, 0.1D, 0.1D);
		for (float[] box : getBoxes(world, x, y, z)) {
			if (reach.intersectsWith(AxisAlignedBB.getBoundingBox(x + box[0] / 16, y + box[1] / 16, z + box[2] / 16, x + box[3] / 16, y + box[4] / 16, z + box[5] / 16))) {
				bell.setHitBy(entity);
				double hitX = entity.posX - x - 0.5D;
				double hitZ = entity.posZ - z - 0.5D;
				ForgeDirection side = Math.abs(hitX) > Math.abs(hitZ) ? hitX > 0 ? ForgeDirection.EAST : ForgeDirection.WEST : hitZ > 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
				if (isProperSide(world.getBlockMetadata(x, y, z), side)) {
					ring(world, x, y, z, entity, side);
				}
				return;
			}
		}
	}

	@Override
	public void onBlockExploded(World world, int x, int y, int z, Explosion explosion) {
		ring(world, x, y, z);
		super.onBlockExploded(world, x, y, z, explosion);
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int value) {
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile != null && tile.receiveClientEvent(id, value);
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityBell();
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
		int meta = world.getBlockMetadata(x, y, z);
		return BOXES[getAttachment(meta)][meta & 3];
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return FurnitureModels.BELL_FRAME[getAttachment(meta)][meta & 3];
	}
}
