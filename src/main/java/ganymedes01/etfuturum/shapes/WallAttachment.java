package ganymedes01.etfuturum.shapes;

import ganymedes01.etfuturum.blocks.BlockCoralFan;
import ganymedes01.etfuturum.blocks.BlockMultiface;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Which block something is attached to when it is placed. If the clicked block can't hold it, the newest version goes on with the others, starting with
 * the one that the player looks at.
 */
public final class WallAttachment {

	/** The metadata of buttons for the direction they are attached to. Levers have the same, but are turned after they are placed. */
	private static final int[] BUTTON = {5, 0, 3, 4, 1, 2};
	private static final int[] TRIPWIRE_HOOK = {-1, -1, 0, 2, 3, 1};
	private static final int[] CORAL_FAN = {0, -1, 3, 1, 2, 4};
	/** Glow lichen and similar blocks have the side they are attached to */
	private static final int[] MULTIFACE = {0, 1, 2, 3, 4, 5};
	private static final int[] VINE = {-1, 0, 4, 1, 2, 8};

	public static final int FLOOR_BUTTON = 5;
	public static final int CEILING_BUTTON = 0;
	/** They are longer from north to south. 1.7.10 doesn't use these. */
	public static final int TURNED_FLOOR_BUTTON = 7;
	public static final int TURNED_CEILING_BUTTON = 6;

	private WallAttachment() {
	}

	/**
	 * @return The directions in the order that the player looks at them
	 */
	public static ForgeDirection[] getLookingDirections(Entity player) {
		float pitch = player.rotationPitch * (float) Math.PI / 180;
		float yaw = -player.rotationYaw * (float) Math.PI / 180;
		float lookX = MathHelper.sin(yaw);
		float lookY = -MathHelper.sin(pitch);
		float lookZ = MathHelper.cos(yaw);
		float horizontal = MathHelper.cos(pitch);
		float distanceX = Math.abs(lookX) * horizontal;
		float distanceY = Math.abs(lookY);
		float distanceZ = Math.abs(lookZ) * horizontal;
		ForgeDirection x = lookX > 0 ? ForgeDirection.EAST : ForgeDirection.WEST;
		ForgeDirection y = lookY > 0 ? ForgeDirection.UP : ForgeDirection.DOWN;
		ForgeDirection z = lookZ > 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
		if (Math.abs(lookX) > Math.abs(lookZ)) {
			if (distanceY > distanceX) {
				return withOpposites(y, x, z);
			}
			return distanceZ > distanceY ? withOpposites(x, z, y) : withOpposites(x, y, z);
		} else if (distanceY > distanceZ) {
			return withOpposites(y, z, x);
		}
		return distanceX > distanceY ? withOpposites(z, x, y) : withOpposites(z, y, x);
	}

	/**
	 * Blocks face the one who placed them by where they look. In 1.7.10 it depends on the distance and the height.
	 */
	public static boolean isLookUsed(Entity placer) {
		return ConfigFunctions.enableModernBlockPlacement && placer instanceof EntityPlayer && !(placer instanceof FakePlayer);
	}

	public static int getSideTowards(Entity placer) {
		return getLookingDirections(placer)[0].getOpposite().ordinal();
	}

	/**
	 * For the blocks that turn in all six directions.
	 */
	public static int getFacing(World world, int x, int y, int z, EntityLivingBase placer) {
		return isLookUsed(placer) ? getSideTowards(placer) : BlockPistonBase.determineOrientation(world, x, y, z, placer);
	}

	private static ForgeDirection[] withOpposites(ForgeDirection first, ForgeDirection second, ForgeDirection third) {
		return new ForgeDirection[]{first, second, third, third.getOpposite(), second.getOpposite(), first.getOpposite()};
	}

	/**
	 * @return The metadata that the block gets, the given one if it isn't attached to the blocks around it, or -1 if it can't be placed
	 */
	public static int getMetadata(Block block, World world, int x, int y, int z, int side, int meta, Entity player) {
		int[] metadata = getMetadata(block);
		if (metadata == null) {
			return meta;
		} else if (block instanceof BlockVine && world.getBlock(x, y, z) == block) {
			return addVine(block, world, x, y, z, player);
		}
		if (!canAttach(block, metadata, world, x, y, z, ForgeDirection.getOrientation(side).getOpposite())) {
			for (ForgeDirection direction : getLookingDirections(player)) {
				if (canAttach(block, metadata, world, x, y, z, direction)) {
					meta = metadata[direction.ordinal()];
					break;
				}
			}
		}
		if (block instanceof BlockButton && ConfigMixins.floorCeilingButtons && (HorizontalFacing.getFacingTowards(player) & 1) != 0) {
			return meta == FLOOR_BUTTON ? TURNED_FLOOR_BUTTON : meta == CEILING_BUTTON ? TURNED_CEILING_BUTTON : meta;
		}
		return meta;
	}

	/**
	 * @param sides The sides that glow lichen or a similar block already has
	 * @return The bit of the side to add, or 0 if it can't have more
	 */
	public static int getFreeSide(Block block, int sides, World world, int x, int y, int z, Entity player) {
		for (ForgeDirection direction : getLookingDirections(player)) {
			int bit = 1 << direction.ordinal();
			if ((sides & bit) == 0 && canAttach(block, MULTIFACE, world, x, y, z, direction)) {
				return bit;
			}
		}
		return 0;
	}

	/**
	 * @return The metadata of the vines with one more side, or -1 if they already have all that they can have
	 */
	private static int addVine(Block block, World world, int x, int y, int z, Entity player) {
		int meta = world.getBlockMetadata(x, y, z);
		for (ForgeDirection direction : getLookingDirections(player)) {
			if (direction.offsetY == 0 && (meta & VINE[direction.ordinal()]) == 0 && canAttach(block, VINE, world, x, y, z, direction)) {
				return meta | VINE[direction.ordinal()];
			}
		}
		return -1;
	}

	private static int[] getMetadata(Block block) {
		if (block instanceof BlockButton || block instanceof BlockLever) {
			return BUTTON;
		} else if (block instanceof BlockTripWireHook) {
			return TRIPWIRE_HOOK;
		} else if (block instanceof BlockCoralFan) {
			return CORAL_FAN;
		} else if (block instanceof BlockMultiface) {
			return MULTIFACE;
		}
		return block instanceof BlockVine ? VINE : null;
	}

	private static boolean canAttach(Block block, int[] metadata, IBlockAccess world, int x, int y, int z, ForgeDirection direction) {
		if (direction == ForgeDirection.UNKNOWN || metadata[direction.ordinal()] < 0) {
			return false;
		} else if (block instanceof BlockButton && direction.offsetY != 0 && !ConfigMixins.floorCeilingButtons) {
			return false;
		}
		int neighborX = x + direction.offsetX;
		int neighborY = y + direction.offsetY;
		int neighborZ = z + direction.offsetZ;
		if (block instanceof BlockVine || block instanceof BlockMultiface) {
			return BlockSupport.canHoldVines(world, neighborX, neighborY, neighborZ, direction.getOpposite());
		}
		return world.isSideSolid(neighborX, neighborY, neighborZ, direction.getOpposite(), false);
	}

	/**
	 * @return If the block can be attached to any of the blocks around it
	 */
	public static boolean canAttachAnywhere(Block block, IBlockAccess world, int x, int y, int z) {
		if (!ConfigFunctions.enableModernBlockPlacement) {
			return false;
		}
		int[] metadata = getMetadata(block);
		for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
			if (canAttach(block, metadata, world, x, y, z, direction)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Signs and banners replace grass and similar blocks, and can be placed below a block if there is something else that holds them.
	 *
	 * @return The block that holds it and the side of that block, or null if there is none
	 */
	public static int[] getSignHolder(World world, int x, int y, int z, int side, Entity player) {
		boolean replaced = world.getBlock(x, y, z).isReplaceable(world, x, y, z);
		if (!replaced && side != 0) {
			return new int[]{x, y, z, side};
		}
		if (!replaced) {
			y--;
		}
		for (ForgeDirection direction : getLookingDirections(player)) {
			if (direction != ForgeDirection.UP && world.getBlock(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ).getMaterial().isSolid()) {
				return new int[]{x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ, direction.getOpposite().ordinal()};
			}
		}
		return null;
	}
}
