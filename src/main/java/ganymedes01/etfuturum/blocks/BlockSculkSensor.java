package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.tileentities.TileEntitySculkSensor;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Emits redstone when it hears a vibration. The two lowest metadata bits are the phase, the strength of the signal is saved in the tile entity.
 */
public class BlockSculkSensor extends BaseBlock {
	private static final int PHASE_MASK = 3;
	private static final int INACTIVE = 0;
	private static final int ACTIVE = 1;
	private static final int COOLDOWN = 2;

	private static final int COOLDOWN_TICKS = 10;

	/**
	 * The note a block of amethyst plays for each frequency
	 */
	private static final int[] RESONANCE_NOTES = {0, 0, 2, 4, 6, 7, 9, 10, 12, 14, 15, 18, 19, 21, 22, 24};

	protected IIcon bottomIcon;
	protected IIcon topIcon;
	private IIcon tendrilIcon;
	private IIcon activeTendrilIcon;

	public BlockSculkSensor() {
		super(Material.ground);
		setNames("sculk_sensor");
		setHardness(1.5F);
		setLightLevel(1 / 15F);
		setBlockSound(ModSounds.soundSculkSensor);
		setBlockBounds(0, 0, 0, 1, 0.5F, 1);
	}

	public static boolean canActivate(int meta) {
		return (meta & PHASE_MASK) == INACTIVE;
	}

	public static boolean isActive(int meta) {
		return (meta & PHASE_MASK) == ACTIVE;
	}

	protected int getActiveTicks() {
		return 30;
	}

	/**
	 * @param source Whoever caused the vibration, can be null
	 */
	public void activate(World world, int x, int y, int z, Entity source, int frequency) {
		setPhase(world, x, y, z, ACTIVE);
		world.scheduleBlockUpdate(x, y, z, this, getActiveTicks());
		notifyNeighbors(world, x, y, z);
		resonate(world, x, y, z, source, frequency);
		VibrationManager.emit(world, VibrationEvent.SCULK_SENSOR_CLICKING, x, y, z, source, null);
		playSound(world, x, y, z, "block.sculk_sensor.clicking");
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (world.isRemote) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (isActive(meta)) {
			setPhase(world, x, y, z, COOLDOWN);
			if (world.getTileEntity(x, y, z) instanceof TileEntitySculkSensor sensor) {
				sensor.setPower(0);
			}
			world.scheduleBlockUpdate(x, y, z, this, COOLDOWN_TICKS);
			notifyNeighbors(world, x, y, z);
		} else if (!canActivate(meta)) {
			setPhase(world, x, y, z, INACTIVE);
			playSound(world, x, y, z, "block.sculk_sensor.clicking_stop");
		}
	}

	private static void setPhase(World world, int x, int y, int z, int phase) {
		world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) & ~PHASE_MASK | phase, 3);
	}

	private void notifyNeighbors(World world, int x, int y, int z) {
		world.notifyBlocksOfNeighborChange(x, y, z, this);
		world.notifyBlocksOfNeighborChange(x, y - 1, z, this);
	}

	private static void playSound(World world, int x, int y, int z, String sound) {
		if (!CompatMisc.isWaterlogged(world, x, y, z)) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":" + sound, 1.0F, world.rand.nextFloat() * 0.2F + 0.8F);
		}
	}

	/**
	 * Blocks of amethyst next to the sensor repeat the vibration.
	 */
	private static void resonate(World world, int x, int y, int z, Entity source, int frequency) {
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			int blockX = x + dir.offsetX;
			int blockY = y + dir.offsetY;
			int blockZ = z + dir.offsetZ;
			Block block = world.getBlock(blockX, blockY, blockZ);
			if (block == ModBlocks.AMETHYST_BLOCK.get()) {
				VibrationManager.emit(world, VibrationEvent.getResonance(frequency), blockX, blockY, blockZ, source, block);
				world.playSoundEffect(blockX + 0.5D, blockY + 0.5D, blockZ + 0.5D, Reference.MCAssetVer + ":block.amethyst_block.resonate", 1.0F, (float) Math.pow(2.0D, (RESONANCE_NOTES[frequency] - 12) / 12.0D));
			}
		}
	}

	/**
	 * Sneaking does not help if you walk on the sensor itself.
	 */
	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && isStandingOn(entity, y) && world.getTileEntity(x, y, z) instanceof TileEntitySculkSensor sensor
				&& sensor.canReceiveVibration(VibrationEvent.STEP, x, y, z, entity)) {
			sensor.scheduleVibration(VibrationEvent.STEP, entity.posX, entity.boundingBox.minY, entity.posZ, entity);
		}
	}

	static boolean isStandingOn(Entity entity, int y) {
		return entity.onGround && !entity.noClip && Math.abs(entity.boundingBox.minY - (y + 0.5D)) < 0.01D;
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return isActive(world.getBlockMetadata(x, y, z)) && world.getTileEntity(x, y, z) instanceof TileEntitySculkSensor sensor ? sensor.getPower() : 0;
	}

	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
		return side == ForgeDirection.UP.ordinal() ? isProvidingWeakPower(world, x, y, z, side) : 0; //Only powers the block below
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return isActive(world.getBlockMetadata(x, y, z)) && world.getTileEntity(x, y, z) instanceof TileEntitySculkSensor sensor ? sensor.getLastFrequency() : 0;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		super.breakBlock(world, x, y, z, block, meta);
		if (isActive(meta)) {
			notifyNeighbors(world, x, y, z);
		}
	}

	@Override
	public boolean hasTileEntity(int metadata) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new TileEntitySculkSensor();
	}

	@Override
	public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
		return 5;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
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
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
		return side == ForgeDirection.DOWN;
	}

	@Override
	public int getRenderType() {
		return RenderIDs.SCULK_SENSOR;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		bottomIcon = reg.registerIcon("sculk_sensor_bottom");
		topIcon = reg.registerIcon("sculk_sensor_top");
		blockIcon = reg.registerIcon("sculk_sensor_side");
		tendrilIcon = reg.registerIcon("sculk_sensor_tendril_inactive");
		activeTendrilIcon = reg.registerIcon("sculk_sensor_tendril_active");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 0 ? bottomIcon : side == 1 ? topIcon : blockIcon;
	}

	@SideOnly(Side.CLIENT)
	public IIcon getTendrilIcon(int meta) {
		return canActivate(meta) ? tendrilIcon : activeTendrilIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		ForgeDirection dir = ForgeDirection.getOrientation(random.nextInt(6));
		if (!isActive(world.getBlockMetadata(x, y, z)) || dir.offsetY != 0) {
			return;
		}
		double posX = x + 0.5D + (dir.offsetX == 0 ? 0.5D - random.nextDouble() : dir.offsetX * 0.6D);
		double posZ = z + 0.5D + (dir.offsetZ == 0 ? 0.5D - random.nextDouble() : dir.offsetZ * 0.6D);
		CustomParticles.spawnSculkToRedstoneDust(world, posX, y + 0.25D, posZ, random.nextFloat() * 0.04D);
	}
}
