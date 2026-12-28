package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockHangingSign;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.shapes.BlockSupport;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * There are two blocks for each wood. In the first one the chains meet in the middle and the metadata is one of 16 rotations. In the second one
 * the metadata is the direction of the front, plus 4 if it hangs straight from the ceiling and not from a wall.
 */
public class BlockHangingSign extends BlockQuadModel {

	private static final int CEILING = 4;
	private static final float[][][] WALL_BOXES = HorizontalFacing.turnBoxes(new float[]{1, 0, 7, 15, 10, 9}, new float[]{0, 14, 6, 16, 16, 10});
	private static final float[][][] WALL_COLLISION_BOXES = HorizontalFacing.turnBoxes(new float[]{0, 14, 6, 16, 16, 10});
	private static final float[][][] STRAIGHT_BOXES = HorizontalFacing.turnBoxes(new float[]{1, 0, 7, 15, 10, 9});
	private static final float[][] DIAGONAL_BOXES = {{3, 0, 3, 13, 16, 13}};
	private static final float[][] NO_BOXES = {};

	private final WoodVariant wood;
	private final BlockHangingSign attachedSign;
	private BlockHangingSign otherSign;

	/**
	 * @param attachedSign The first block of the pair, or null if this is the first one
	 */
	public BlockHangingSign(WoodVariant wood, Block attachedSign) {
		super(Material.wood, wood.getName() + "_hanging_sign", wood.getName() + "_hanging_sign");
		this.wood = wood;
		if (attachedSign == null) {
			this.attachedSign = null;
		} else {
			this.attachedSign = (BlockHangingSign) attachedSign;
			this.attachedSign.otherSign = this;
			setCreativeTab(null);
		}
		setHardness(1.0F);
		setHarvestLevel("axe", 0);
		setBlockSound(switch (wood) {
			case CRIMSON, WARPED -> ModSounds.soundNetherWoodHangingSign;
			case CHERRY -> ModSounds.soundCherryWoodHangingSign;
			case BAMBOO -> ModSounds.soundBambooWoodHangingSign;
			default -> ModSounds.soundHangingSign;
		});
	}

	public WoodVariant getWood() {
		return wood;
	}

	/**
	 * @return The block for signs on a wall or straight below the ceiling, if this is the block for the item
	 */
	public BlockHangingSign getOtherSign() {
		return otherSign;
	}

	public boolean isAttachedInMiddle() {
		return attachedSign == null;
	}

	public boolean isOnWall(int meta) {
		return !isAttachedInMiddle() && meta < CEILING;
	}

	/**
	 * @return The rotation clockwise from south, in steps of 22.5 degrees
	 */
	public int getRotation(int meta) {
		return isAttachedInMiddle() ? meta : (meta + 2 & 3) * 4;
	}

	private static boolean isParallel(IBlockAccess world, int x, int y, int z, int facing) {
		return world.getBlock(x, y, z) instanceof BlockHangingSign sign && sign.getRotation(world.getBlockMetadata(x, y, z)) % 8 == (facing + 2 & 1) * 4;
	}

	static boolean canHangFrom(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return BlockSupport.canHangFrom(world, x, y, z) || block instanceof BlockHangingSign || block instanceof BlockFence || block instanceof BlockWall
				|| block instanceof BlockPane || block instanceof BlockChain && (world.getBlockMetadata(x, y, z) & 12) == 0;
	}

	private static boolean canAttachTo(World world, int x, int y, int z, int facing, ForgeDirection side) {
		x += side.offsetX;
		z += side.offsetZ;
		Block block = world.getBlock(x, y, z);
		if (block instanceof BlockHangingSign sign) {
			return sign.isOnWall(world.getBlockMetadata(x, y, z)) && isParallel(world, x, y, z, facing);
		}
		return block.isSideSolid(world, x, y, z, side.getOpposite());
	}

	/**
	 * @return If there is something on one of the sides that can hold a sign with this direction
	 */
	private static boolean canAttachToWall(World world, int x, int y, int z, int facing) {
		return canAttachTo(world, x, y, z, facing, HorizontalFacing.getDirection(facing + 1)) || canAttachTo(world, x, y, z, facing, HorizontalFacing.getDirection(facing + 3));
	}

	/**
	 * Places a sign below another block.
	 *
	 * @return If there was something it can hang from
	 */
	public boolean placeOnCeiling(World world, int x, int y, int z, EntityPlayer player) {
		if (!canHangFrom(world, x, y + 1, z)) {
			return false;
		}
		int facing = HorizontalFacing.getFacingTowards(player);
		boolean straight = !player.isSneaking() && (world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN) || isParallel(world, x, y + 1, z, facing));
		if (straight) {
			return world.setBlock(x, y, z, otherSign, CEILING + facing, 3);
		}
		return world.setBlock(x, y, z, this, MathHelper.floor_double((player.rotationYaw + 180) * 16 / 360 + 0.5D) & 15, 3);
	}

	/**
	 * Places a sign at the side of another block.
	 *
	 * @return If there was something it can be attached to
	 */
	public boolean placeOnWall(World world, int x, int y, int z, int side, EntityPlayer player) {
		int facing = HorizontalFacing.getFacingTowards(player);
		float turn = MathHelper.wrapAngleTo180_float(player.rotationYaw - facing * 90);
		int second = facing + (turn > 0 ? 1 : 3) & 3;
		int[] facings = {facing, second, second + 2 & 3, facing + 2 & 3};
		int sideFacing = HorizontalFacing.getFacing(ForgeDirection.getOrientation(side));
		for (int candidate : facings) {
			if ((sideFacing < 0 || (sideFacing - candidate & 1) == 1) && canAttachToWall(world, x, y, z, candidate)) {
				return world.setBlock(x, y, z, otherSign, candidate, 3);
			}
		}
		return false;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return isOnWall(meta) || canHangFrom(world, x, y + 1, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int meta = world.getBlockMetadata(x, y, z);
		if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemBlockHangingSign) {
			boolean chain = isOnWall(meta) ? (HorizontalFacing.getFacing(ForgeDirection.getOrientation(side)) - meta & 1) == 1 || side < 2 : side == 0;
			if (chain) {
				return false;
			}
		}
		if (!(world.getTileEntity(x, y, z) instanceof TileEntityHangingSign sign) || !player.capabilities.allowEdit) {
			return false;
		}
		return sign.use(player, isFacingFront(x, z, meta, player) ? TileEntityHangingSign.FRONT : TileEntityHangingSign.BACK);
	}

	private boolean isFacingFront(int x, int z, int meta, EntityPlayer player) {
		double angle = Math.toRadians(getRotation(meta) * 22.5D);
		return (player.posX - x - 0.5D) * -Math.sin(angle) + (player.posZ - z - 0.5D) * Math.cos(angle) >= 0;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityHangingSign();
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return Item.getItemFromBlock(isAttachedInMiddle() ? this : attachedSign);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return getItemDropped(0, null, 0);
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isAttachedInMiddle()) {
			return (meta & 3) == 0 ? STRAIGHT_BOXES[meta / 4] : DIAGONAL_BOXES;
		}
		return (isOnWall(meta) ? WALL_BOXES : STRAIGHT_BOXES)[meta & 3];
	}

	@Override
	protected float[][] getCollisionBoxes(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return isOnWall(meta) ? WALL_COLLISION_BOXES[meta & 3] : NO_BOXES;
	}

	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
		return !isOnWall(world.getBlockMetadata(x, y, z));
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isAttachedInMiddle()) {
			return FurnitureModels.HANGING_SIGN_ATTACHED[meta];
		}
		return isOnWall(meta) ? FurnitureModels.HANGING_SIGN_WALL[meta] : FurnitureModels.HANGING_SIGN_STRAIGHT[getRotation(meta)];
	}
}
