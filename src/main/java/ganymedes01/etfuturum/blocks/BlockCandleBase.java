package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.core.utils.Lighters;
import ganymedes01.etfuturum.entities.ProjectileHits;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;

/**
 * What candles and cakes with a candle have in common.
 */
public abstract class BlockCandleBase extends BlockQuadModel implements IProjectileTarget {

	protected BlockCandleBase(String name, String... textures) {
		super(Material.circuits, name, textures);
		setHardness(0.1F);
		setBlockSound(ModSounds.soundCandle);
	}

	protected abstract boolean isLit(int meta);

	protected abstract int withLit(int meta, boolean lit);

	protected abstract int getLight(int meta);

	/**
	 * @return The positions of the flames in pixels
	 */
	protected abstract float[][] getFlames(int meta);

	private static boolean isInWater(World world, int x, int y, int z) {
		return CompatWater.isWaterlogged(world, x, y, z);
	}

	protected void extinguish(World world, int x, int y, int z, Entity source) {
		int meta = world.getBlockMetadata(x, y, z);
		if (world.isRemote) {
			for (float[] flame : getFlames(meta)) {
				world.spawnParticle("smoke", x + flame[0] / 16, y + flame[1] / 16, z + flame[2] / 16, 0, 0.1D, 0);
			}
			return;
		}
		setMetadataAndLight(world, x, y, z, withLit(meta, false));
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.candle.extinguish", 1, 1);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, source, this);
	}

	/**
	 * Wind puts it out. Only for the server.
	 */
	public void blowOut(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!isLit(meta)) {
			return;
		}
		if (world instanceof WorldServer server) {
			for (float[] flame : getFlames(meta)) {
				server.func_147487_a/*spawnParticle*/("smoke", x + flame[0] / 16, y + flame[1] / 16, z + flame[2] / 16, 1, 0, 0, 0, 0);
			}
		}
		extinguish(world, x, y, z, null);
	}

	/**
	 * @return If the player used something that lights a candle
	 */
	protected boolean tryLight(World world, int x, int y, int z, EntityPlayer player) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isLit(meta) || isInWater(world, x, y, z) || !Lighters.use(world, x, y, z, player)) {
			return false;
		}
		if (!world.isRemote) {
			setMetadataAndLight(world, x, y, z, withLit(meta, true));
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		}
		return true;
	}

	/**
	 * @return If it was out and burns now
	 */
	public boolean light(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isLit(meta) || isInWater(world, x, y, z)) {
			return false;
		}
		setMetadataAndLight(world, x, y, z, withLit(meta, true));
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, null, this);
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!player.capabilities.allowEdit) {
			return false;
		}
		if (player.getHeldItem() == null && isLit(world.getBlockMetadata(x, y, z))) {
			extinguish(world, x, y, z, player);
			return true;
		}
		return tryLight(world, x, y, z, player);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!world.isRemote && !isLit(meta) && !ProjectileHits.isHandled(entity) && Lighters.isBurningProjectile(entity) && !isInWater(world, x, y, z)) {
			setMetadataAndLight(world, x, y, z, withLit(meta, true));
		}
	}

	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!isLit(meta) && ProjectileHits.isBurning(projectile) && !isInWater(world, x, y, z)) {
			setMetadataAndLight(world, x, y, z, withLit(meta, true));
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (isLit(world.getBlockMetadata(x, y, z)) && isInWater(world, x, y, z)) {
			extinguish(world, x, y, z, null);
		}
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) {
			return getLightValue();
		}
		int meta = world.getBlockMetadata(x, y, z);
		return isLit(meta) ? getLight(meta) : 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!isLit(meta)) {
			return;
		}
		for (float[] flame : getFlames(meta)) {
			double flameX = x + flame[0] / 16;
			double flameY = y + flame[1] / 16;
			double flameZ = z + flame[2] / 16;
			float chance = random.nextFloat();
			if (chance < 0.3F) {
				world.spawnParticle("smoke", flameX, flameY, flameZ, 0, 0, 0);
				if (chance < 0.17F) {
					world.playSound(flameX, flameY, flameZ, Reference.MCAssetVer + ":block.candle.ambient", 1 + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
				}
			}
			CustomParticles.spawnSmallFlame(world, flameX, flameY, flameZ);
		}
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}
}
