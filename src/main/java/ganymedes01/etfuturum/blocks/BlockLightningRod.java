package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.tileentities.TileEntityLightningRod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Metadata 0-5 is the direction the tip points to (the clicked side), {@link #POWERED} is set for a moment after a lightning strike.
 */
public class BlockLightningRod extends BaseBlock {
	public static final int POWERED = 8;
	private static final int POWERED_TICKS = 8;
	private static final int ATTRACTION_RANGE = 128;

	private IIcon poweredIcon;

	public BlockLightningRod(String name) {
		super(Material.iron);
		setHardness(3);
		setResistance(10);
		setHarvestLevel("pickaxe", 1);
		setNames(name);
		setBlockSound(ModSounds.soundCopper);
		setBlockBounds(0.375F, 0.0F, 0.375F, 0.625F, 1.0F, 0.625F);
	}

	public static ForgeDirection getFacing(int meta) {
		return ForgeDirection.getOrientation(meta & 7);
	}

	public static boolean isPowered(int meta) {
		return (meta & POWERED) != 0;
	}

	/**
	 * @return The position a lightning bolt that would hit the given coordinates has to be moved to, or null if there is no lightning rod in range.
	 */
	public static ChunkCoordinates findStrikePosition(World world, int x, int y, int z) {
		ChunkCoordinates closest = null;
		double closestDistance = ATTRACTION_RANGE * ATTRACTION_RANGE;
		for (TileEntity tile : world.loadedTileEntityList) {
			if (!(tile instanceof TileEntityLightningRod) || tile.isInvalid()) {
				continue;
			}
			double distance = tile.getDistanceFrom(x + 0.5D, y + 0.5D, z + 0.5D);
			//Rods only work when nothing is above them
			if (distance <= closestDistance && world.getPrecipitationHeight(tile.xCoord, tile.zCoord) == tile.yCoord + 1) {
				closest = new ChunkCoordinates(tile.xCoord, tile.yCoord + 1, tile.zCoord);
				closestDistance = distance;
			}
		}
		return closest;
	}

	public void onLightningStrike(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		world.setBlockMetadataWithNotify(x, y, z, meta | POWERED, 3);
		notifySupportNeighbors(world, x, y, z, meta);
		world.scheduleBlockUpdate(x, y, z, this, POWERED_TICKS);
		world.addBlockEvent(x, y, z, this, 0, 0); //Particles
	}

	private void notifySupportNeighbors(World world, int x, int y, int z, int meta) {
		ForgeDirection back = getFacing(meta).getOpposite();
		world.notifyBlocksOfNeighborChange(x + back.offsetX, y + back.offsetY, z + back.offsetZ, this);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!world.isRemote && isPowered(meta)) {
			world.setBlockMetadataWithNotify(x, y, z, meta & ~POWERED, 3);
			notifySupportNeighbors(world, x, y, z, meta);
		}
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (isPowered(meta)) {
			notifySupportNeighbors(world, x, y, z, meta);
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return isPowered(world.getBlockMetadata(x, y, z)) ? 15 : 0;
	}

	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
		int meta = world.getBlockMetadata(x, y, z);
		return isPowered(meta) && getFacing(meta).ordinal() == side ? 15 : 0;
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		if (world.isRemote) {
			int count = 10 + world.rand.nextInt(10);
			for (int i = 0; i < count; i++) {
				spawnSpark(world, x, y, z, world.rand);
			}
		}
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (world.isThundering() && random.nextInt(200) <= world.getTotalWorldTime() % 200 && world.getPrecipitationHeight(x, z) == y + 1) {
			int count = 1 + random.nextInt(2);
			for (int i = 0; i < count; i++) {
				spawnSpark(world, x, y, z, random);
			}
		}
	}

	/**
	 * Somewhere along the rod, moving along it.
	 */
	private void spawnSpark(World world, int x, int y, int z, Random random) {
		ForgeDirection facing = getFacing(world.getBlockMetadata(x, y, z));
		double posX = x + 0.5D + (random.nextDouble() * 2 - 1) * (facing.offsetX != 0 ? 0.5D : 0.125D);
		double posY = y + 0.5D + (random.nextDouble() * 2 - 1) * (facing.offsetY != 0 ? 0.5D : 0.125D);
		double posZ = z + 0.5D + (random.nextDouble() * 2 - 1) * (facing.offsetZ != 0 ? 0.5D : 0.125D);
		CustomParticles.spawnElectricSpark(world, posX, posY, posZ, facing.offsetX * (random.nextDouble() * 2 - 1), facing.offsetY * (random.nextDouble() * 2 - 1),
				facing.offsetZ * (random.nextDouble() * 2 - 1));
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return side;
	}

	@Override
	public boolean hasTileEntity(int metadata) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new TileEntityLightningRod();
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		ForgeDirection facing = getFacing(world.getBlockMetadata(x, y, z));
		float minX = facing.offsetX == 0 ? 0.375F : 0.0F;
		float minY = facing.offsetY == 0 ? 0.375F : 0.0F;
		float minZ = facing.offsetZ == 0 ? 0.375F : 0.0F;
		setBlockBounds(minX, minY, minZ, 1.0F - minX, 1.0F - minY, 1.0F - minZ);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public void setBlockBoundsForItemRender() {
		setBlockBounds(0.375F, 0.0F, 0.375F, 0.625F, 1.0F, 0.625F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		poweredIcon = reg.registerIcon("lightning_rod_on");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return isPowered(meta) ? poweredIcon : blockIcon;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.LIGHTNING_ROD;
	}
}
