package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.tileentities.TileEntitySculkShrieker;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Shrieks when a player activates a sculk sensor nearby or steps on it.
 * Those that can summon also warn the player, and finally summon a warden. Players and catalysts only make ones that can not:
 * it takes {@link #CAN_SUMMON_META}, which is what world generation has to place, or the NBT tag can_summon.
 */
public class BlockSculkShrieker extends BaseBlock {
	private static final int SHRIEKING_META = 1;
	public static final int CAN_SUMMON_META = 2;
	private static final int SHRIEKING_TICKS = 90;
	private static final int PARTICLES = 10;

	private IIcon bottomIcon;
	private IIcon innerTopIcon;
	private IIcon rimIcon;

	public BlockSculkShrieker() {
		super(Material.ground);
		setNames("sculk_shrieker");
		setHardness(3.0F);
		setBlockSound(ModSounds.soundSculkShrieker);
	}

	public static boolean isShrieking(int meta) {
		return (meta & SHRIEKING_META) != 0;
	}

	public static boolean canSummon(int meta) {
		return (meta & CAN_SUMMON_META) != 0;
	}

	public void shriek(World world, int x, int y, int z, EntityPlayer player) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isShrieking(meta)) {
			return;
		}
		world.setBlockMetadataWithNotify(x, y, z, meta | SHRIEKING_META, 2);
		world.scheduleBlockUpdate(x, y, z, this, SHRIEKING_TICKS);
		world.addBlockEvent(x, y, z, this, 0, 0); //Particles
		if (!CompatMisc.isWaterlogged(world, x, y, z)) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sculk_shrieker.shriek", 2.0F, 0.6F + world.rand.nextFloat() * 0.4F);
		}
		VibrationManager.emit(world, VibrationEvent.SHRIEK, x, y, z, player, null);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!world.isRemote && isShrieking(meta)) {
			world.setBlockMetadataWithNotify(x, y, z, meta & ~SHRIEKING_META, 2);
			respond(world, x, y, z, meta);
		}
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!world.isRemote && isShrieking(meta)) {
			respond(world, x, y, z, meta);
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	private static void respond(World world, int x, int y, int z, int meta) {
		if (world.getTileEntity(x, y, z) instanceof TileEntitySculkShrieker shrieker) {
			shrieker.respond(meta);
		}
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		if (world.isRemote) {
			for (int i = 0; i < PARTICLES; i++) {
				CustomParticles.spawnShriek(world, x + 0.5D, y + 0.5D, z + 0.5D, i * 5);
			}
		}
		return true;
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (world.isRemote || !BlockSculkSensor.isStandingOn(entity, y)) {
			return;
		}
		EntityPlayer player = TileEntitySculkShrieker.getResponsiblePlayer(entity);
		if (player != null && !SpectatorMode.isSpectator(player) && world.getTileEntity(x, y, z) instanceof TileEntitySculkShrieker shrieker) {
			shrieker.tryShriek(player);
		}
	}

	@Override
	public boolean hasTileEntity(int metadata) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new TileEntitySculkShrieker();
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
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 0.5D, z + 1);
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
		return RenderIDs.SCULK_SHRIEKER;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
		return side == 1 || super.shouldSideBeRendered(world, x, y, z, side); //The top is lower than a full block
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon("sculk_shrieker_side");
		bottomIcon = reg.registerIcon("sculk_shrieker_bottom");
		innerTopIcon = reg.registerIcon("sculk_shrieker_inner_top");
		rimIcon = reg.registerIcon("sculk_shrieker_top");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side == 0 ? bottomIcon : side == 1 ? innerTopIcon : blockIcon;
	}

	@SideOnly(Side.CLIENT)
	public IIcon getRimIcon() {
		return rimIcon;
	}
}
