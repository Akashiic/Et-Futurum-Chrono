package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.SeaModels;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.shapes.WallAttachment;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The metadata is 0 on the ground, or the direction the fan points in plus 1 on a wall.
 */
public class BlockCoralFan extends BlockCoralPlant {

	private static final int GROUND = 0;
	private static final float[][] GROUND_BOX = {{2, 0, 2, 14, 4, 14}};
	private static final float[][][] WALL_BOXES = HorizontalFacing.turnBoxes(new float[]{0, 4, 5, 16, 12, 16});

	private final int type;

	public BlockCoralFan(int type, boolean dead) {
		super(dead, CoralTypes.getName(type, "coral_fan", dead), CoralTypes.getName(type, "coral_fan", dead));
		this.type = type;
	}

	@Override
	protected Block getDeadBlock() {
		return CoralTypes.getFan(type, true);
	}

	private static boolean hasWall(World world, int x, int y, int z, ForgeDirection facing) {
		return world.isSideSolid(x - facing.offsetX, y, z - facing.offsetZ, facing);
	}

	private static boolean hasGround(World world, int x, int y, int z) {
		return world.isSideSolid(x, y - 1, z, ForgeDirection.UP);
	}

	@Override
	protected boolean canStay(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return meta == GROUND ? hasGround(world, x, y, z) : hasWall(world, x, y, z, HorizontalFacing.getDirection(meta - 1));
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		if (hasGround(world, x, y, z)) {
			return true;
		}
		for (int facing = 0; facing < 4; facing++) {
			if (hasWall(world, x, y, z, HorizontalFacing.getDirection(facing))) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
		return canPlaceBlockAt(world, x, y, z) && (hasGround(world, x, y, z) || side > 1 && hasWall(world, x, y, z, ForgeDirection.getOrientation(side)) || WallAttachment.canAttachAnywhere(this, world, x, y, z));
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		ForgeDirection facing = ForgeDirection.getOrientation(side);
		return side > 1 && hasWall(world, x, y, z, facing) ? HorizontalFacing.getFacing(facing) + 1 : GROUND;
	}

	@Override
	protected ItemStack createStackedBlock(int meta) {
		return new ItemStack(this);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return meta == GROUND ? GROUND_BOX : WALL_BOXES[meta - 1 & 3];
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return meta == GROUND ? SeaModels.CORAL_FAN : SeaModels.CORAL_WALL_FAN[meta - 1 & 3];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null; //The item has the texture of the block
	}
}
