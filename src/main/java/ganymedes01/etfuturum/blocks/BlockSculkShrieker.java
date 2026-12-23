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
 * There is no warden, so this is the shrieker that players place and that catalysts grow in modern Minecraft, which can not summon it either.
 */
public class BlockSculkShrieker extends BaseBlock {
	private static final int SHRIEKING_META = 1;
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
		return meta == SHRIEKING_META;
	}

	public void shriek(World world, int x, int y, int z) {
		if (isShrieking(world.getBlockMetadata(x, y, z))) {
			return;
		}
		world.setBlockMetadataWithNotify(x, y, z, SHRIEKING_META, 2);
		world.scheduleBlockUpdate(x, y, z, this, SHRIEKING_TICKS);
		world.addBlockEvent(x, y, z, this, 0, 0); //Particles
		if (!CompatMisc.isWaterlogged(world, x, y, z)) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sculk_shrieker.shriek", 2.0F, 0.6F + world.rand.nextFloat() * 0.4F);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!world.isRemote && isShrieking(world.getBlockMetadata(x, y, z))) {
			world.setBlockMetadataWithNotify(x, y, z, 0, 2);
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
		Entity player = entity.riddenByEntity instanceof EntityPlayer ? entity.riddenByEntity : entity;
		if (player instanceof EntityPlayer && !SpectatorMode.isSpectator((EntityPlayer) player)) {
			shriek(world, x, y, z);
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
