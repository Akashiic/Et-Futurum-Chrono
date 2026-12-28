package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.tileentities.TileEntityCopperChest;
import net.minecraft.block.material.Material;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * A chest that oxidizes. All stages can be the two halves of one chest, they become the same stage then. The metadata is the side of the front.
 */
public class BlockCopperChest extends BlockChest implements IDegradableStages {

	/** Chests with the same type connect to each other, the normal ones have 0 and 1. */
	private static final int CHEST_TYPE = 0x45464343;
	private static final int INVISIBLE_RENDER_TYPE = -1;
	private static final int WAXED_OFFSET = 4;
	private static final int FIRST_HORIZONTAL_SIDE = 2;
	private static final String[] SOUND_NAMES = {"copper_chest", "copper_chest", "copper_chest_weathered", "copper_chest_oxidized"};
	private static final float BORDER = 0.0625F;
	private static final float HEIGHT = 0.875F;

	private final int stage;

	public BlockCopperChest(int stage) {
		super(CHEST_TYPE);
		this.stage = stage;
		blockMaterial = Material.iron; // Needs a pickaxe, unlike the wooden chest
		String name = IDegradableStages.getName(stage, "copper_chest");
		setBlockName(Utils.getUnlocalisedName(name));
		setBlockTextureName(stage % WAXED_OFFSET == 0 ? "copper_block" : IDegradableStages.getTextureName(stage, "copper"));
		setHardness(3.0F);
		setResistance(10.0F);
		setHarvestLevel("pickaxe", 1);
		setStepSound(ModSounds.soundCopper);
		setTickRandomly(IDegradableStages.canDegrade(stage));
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	/**
	 * @return The direction of the front as in {@link HorizontalFacing}
	 */
	public static int getFacing(int meta) {
		return Math.max(HorizontalFacing.getFacing(ForgeDirection.getOrientation(meta)), 0);
	}

	private static boolean isChest(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y, z) instanceof BlockCopperChest;
	}

	/**
	 * @return The direction of the other half, or UNKNOWN if there is none
	 */
	public static ForgeDirection getConnection(IBlockAccess world, int x, int y, int z) {
		for (int side = FIRST_HORIZONTAL_SIDE; side < ForgeDirection.VALID_DIRECTIONS.length; side++) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			if (isChest(world, x + direction.offsetX, y, z + direction.offsetZ)) {
				return direction;
			}
		}
		return ForgeDirection.UNKNOWN;
	}

	@Override
	public ModBlocks[] getStages() {
		return ModBlocks.COPPER_CHEST_STAGES;
	}

	@Override
	public int getStage() {
		return stage;
	}

	public String getSoundName() {
		return SOUND_NAMES[stage % WAXED_OFFSET];
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		tickDegradation(world, x, y, z, random);
	}

	/**
	 * Changes both halves.
	 */
	@Override
	public void setCopperBlock(Block newBlock, int newMeta, World world, int x, int y, int z) {
		ForgeDirection connection = getConnection(world, x, y, z);
		world.setBlock(x, y, z, newBlock, newMeta, 3);
		if (connection != ForgeDirection.UNKNOWN) {
			world.setBlock(x + connection.offsetX, y, z + connection.offsetZ, newBlock, newMeta, 3);
		}
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).isReplaceable(world, x, y, z) && hasRoom(world, x, y, z);
	}

	/**
	 * @return If a chest there would be next to at most one other, that isn't part of a double chest yet
	 */
	public static boolean hasRoom(World world, int x, int y, int z) {
		int chests = 0;
		for (int side = FIRST_HORIZONTAL_SIDE; side < ForgeDirection.VALID_DIRECTIONS.length; side++) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			int neighborX = x + direction.offsetX;
			int neighborZ = z + direction.offsetZ;
			if (isChest(world, neighborX, y, neighborZ) && (++chests > 1 || getConnection(world, neighborX, y, neighborZ) != ForgeDirection.UNKNOWN)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * @param meta The side of the front
	 */
	public static void place(World world, int x, int y, int z, int stage, int meta) {
		BlockCopperChest chest = (BlockCopperChest) ModBlocks.COPPER_CHEST_STAGES[stage].get();
		world.setBlock(x, y, z, chest, meta, 3);
		chest.connect(world, x, y, z, meta);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		//The direction is set when it is placed, the one of a normal chest would replace it when the stage changes
	}

	@Override
	public void func_149954_e(World world, int x, int y, int z) {
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		connect(world, x, y, z, HorizontalFacing.getDirection(HorizontalFacing.getFacingTowards(placer)).ordinal());
		if (stack.hasDisplayName() && world.getTileEntity(x, y, z) instanceof TileEntityChest chest) {
			chest.func_145976_a/*setCustomName*/(stack.getDisplayName());
		}
	}

	private void connect(World world, int x, int y, int z, int meta) {
		ForgeDirection connection = getConnection(world, x, y, z);
		if (connection == ForgeDirection.UNKNOWN) {
			world.setBlockMetadataWithNotify(x, y, z, meta, 3);
		} else {
			int otherX = x + connection.offsetX;
			int otherZ = z + connection.offsetZ;
			if (isParallel(meta, connection)) { //The front can't be on the side of the other half
				meta = world.getBlockMetadata(otherX, y, otherZ);
				if (isParallel(meta, connection)) {
					meta = ForgeDirection.getOrientation(meta).getRotation(ForgeDirection.UP).ordinal();
				}
			}
			Block block = getStages()[getConnectedStage(((BlockCopperChest) world.getBlock(otherX, y, otherZ)).stage)].get();
			world.setBlock(x, y, z, block, meta, 3);
			world.setBlock(otherX, y, otherZ, block, meta, 3);
		}
	}

	private static boolean isParallel(int meta, ForgeDirection direction) {
		return meta == direction.ordinal() || meta == direction.getOpposite().ordinal();
	}

	/**
	 * @return The least oxidized one of both, it is only waxed if both are
	 */
	private int getConnectedStage(int otherStage) {
		return Math.min(stage % WAXED_OFFSET, otherStage % WAXED_OFFSET) + (stage >= WAXED_OFFSET && otherStage >= WAXED_OFFSET ? WAXED_OFFSET : 0);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!isChest(world, x, y, z)) { //The content stays when the stage changes
			super.breakBlock(world, x, y, z, block, meta);
		}
	}

	@Override
	public IInventory func_149951_m/*getInventory*/(World world, int x, int y, int z) {
		if (!(world.getTileEntity(x, y, z) instanceof TileEntityChest chest) || isBlocked(world, x, y, z)) {
			return null;
		}
		ForgeDirection connection = getConnection(world, x, y, z);
		int otherX = x + connection.offsetX;
		int otherZ = z + connection.offsetZ;
		if (connection == ForgeDirection.UNKNOWN || !(world.getTileEntity(otherX, y, otherZ) instanceof TileEntityChest other)) {
			return chest;
		}
		if (isBlocked(world, otherX, y, otherZ)) {
			return null;
		}
		boolean otherFirst = connection.offsetX + connection.offsetZ < 0;
		return new InventoryLargeChest("container.etfuturum.large_copper_chest", otherFirst ? other : chest, otherFirst ? chest : other);
	}

	private static boolean isBlocked(World world, int x, int y, int z) {
		if (world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)) {
			return true;
		}
		for (EntityOcelot ocelot : world.getEntitiesWithinAABB(EntityOcelot.class, AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 2, z + 1))) {
			if (ocelot.isSitting()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		ForgeDirection connection = getConnection(world, x, y, z);
		setBlockBounds(connection.offsetX < 0 ? 0 : BORDER, 0, connection.offsetZ < 0 ? 0 : BORDER, connection.offsetX > 0 ? 1 : 1 - BORDER, HEIGHT, connection.offsetZ > 0 ? 1 : 1 - BORDER);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityCopperChest();
	}

	@Override
	public int getRenderType() {
		return INVISIBLE_RENDER_TYPE;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon(getTextureName());
	}
}
