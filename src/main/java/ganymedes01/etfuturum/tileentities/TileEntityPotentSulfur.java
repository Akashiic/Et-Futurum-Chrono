package ganymedes01.etfuturum.tileentities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockPotentSulfur;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Handles the gas and the eruptions of {@link BlockPotentSulfur}.
 */
public class TileEntityPotentSulfur extends TileEntity {

	private static final int MAX_WATER = 4;
	private static final double GAS_RANGE = 3;
	private static final int GAS_INTERVAL = 10;
	private static final int GAS_DURATION = 80;
	private static final int GAS_PARTICLE_INTERVAL = 2;
	private static final int COUNTDOWN_INTERVAL = 20;
	private static final int GEYSER_PARTICLE_INTERVAL = 20;
	private static final int GEYSER_SOUND_INTERVAL = 40;
	private static final int LAUNCH_HEIGHT_PER_WATER = 6;
	private static final double LAUNCH_FORCE = 0.2D;

	/** The number of seconds until a geyser starts or stops, or -1 if it has to be chosen. */
	private int countdown = -1;
	/** The number of ticks since the start of the eruption, only on the client. */
	private int eruptionTicks;

	@Override
	public void updateEntity() {
		int state = getBlockMetadata();
		boolean erupting = state == BlockPotentSulfur.ERUPTING || state == BlockPotentSulfur.CONTINUOUS;
		if (!erupting) {
			eruptionTicks = 0;
		}
		if (state == BlockPotentSulfur.DRY) {
			return;
		}
		int sourceY = findGasSource();
		if (sourceY == -1) {
			return;
		}
		int water = sourceY - yCoord - 1;
		if (erupting) {
			launchEntities(water);
		}
		if (worldObj.isRemote) {
			if (erupting) {
				spawnGeyser(sourceY, water, state == BlockPotentSulfur.CONTINUOUS);
			} else if (getTime() % GAS_PARTICLE_INTERVAL == 0) {
				spawnGas(sourceY);
			}
			return;
		}
		if (!erupting && getTime() % GAS_INTERVAL == 0) {
			applyNausea(sourceY);
		}
		if ((state == BlockPotentSulfur.DORMANT || state == BlockPotentSulfur.ERUPTING) && getTime() % COUNTDOWN_INTERVAL == 0) {
			updateCountdown(state == BlockPotentSulfur.DORMANT, water);
		}
	}

	private long getTime() {
		return worldObj.getTotalWorldTime();
	}

	public void resetCountdown() {
		countdown = -1;
	}

	private void updateCountdown(boolean dormant, int water) {
		if (countdown <= 0) {
			countdown = dormant ? 10 * (water - 1) + MathHelper.getRandomIntegerInRange(worldObj.rand, 15, 30) : water - 1 + MathHelper.getRandomIntegerInRange(worldObj.rand, 1, 2);
		}
		markDirty();
		if (--countdown == 0) {
			((BlockPotentSulfur) ModBlocks.POTENT_SULFUR.get()).setState(worldObj, xCoord, yCoord, zCoord, dormant ? BlockPotentSulfur.ERUPTING : BlockPotentSulfur.DORMANT);
		}
	}

	private static boolean isPassable(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.isAir(world, x, y, z) || block.getMaterial() == Material.water || block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
	}

	/**
	 * @return The Y coordinate of the first block above the water, or -1 if there is too much water or if it is covered
	 */
	private int findGasSource() {
		for (int y = yCoord + 1; y <= yCoord + MAX_WATER + 1; y++) {
			if (!BlockPotentSulfur.isWaterSource(worldObj, xCoord, y, zCoord)) {
				return isPassable(worldObj, xCoord, y, zCoord) ? y : -1;
			}
		}
		return -1;
	}

	/**
	 * @return true if the position is not too far away and if there is water below it which is connected to the water below the source
	 */
	private boolean isReachedByGas(int sourceY, double x, double y, double z) {
		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(y);
		int blockZ = MathHelper.floor_double(z);
		if (!isPassable(worldObj, blockX, blockY, blockZ) || !BlockPotentSulfur.isWaterSource(worldObj, blockX, MathHelper.floor_double(y - 1), blockZ)) {
			return false;
		}
		double distanceX = x - xCoord - 0.5D;
		double distanceY = y - sourceY - 0.5D;
		double distanceZ = z - zCoord - 0.5D;
		if (distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ > GAS_RANGE * GAS_RANGE) {
			return false;
		}
		return worldObj.func_147447_a/*rayTraceBlocks*/(Vec3.createVectorHelper(xCoord + 0.5D, sourceY - 0.5D, zCoord + 0.5D), Vec3.createVectorHelper(x, y - 1, z), false, true, false) == null;
	}

	private void applyNausea(int sourceY) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(xCoord, sourceY, zCoord, xCoord + 1, sourceY + 1, zCoord + 1).expand(2.5D, 0, 2.5D);
		for (EntityLivingBase entity : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
			if (entity.isEntityAlive() && isReachedByGas(sourceY, entity.posX, entity.boundingBox.minY + entity.getEyeHeight(), entity.posZ)) {
				entity.addPotionEffect(new PotionEffect(Potion.confusion.id, GAS_DURATION));
			}
		}
	}

	private void launchEntities(int water) {
		int height = 0;
		while (height < LAUNCH_HEIGHT_PER_WATER * water && isPassable(worldObj, xCoord, yCoord + 1 + height, zCoord)) {
			height++;
		}
		double maxSpeed = 0.3D + water * 0.1D;
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(xCoord, yCoord + 1, zCoord, xCoord + 1, yCoord + 1 + height, zCoord + 1);
		for (Entity entity : worldObj.getEntitiesWithinAABB(Entity.class, box)) {
			//Players are moved by their own client
			boolean isPlayer = entity instanceof EntityPlayer;
			if (isPlayer && ((EntityPlayer) entity).capabilities.isFlying || entity.ridingEntity != null) {
				continue;
			}
			if (entity.motionY > 0 || isPlayer) {
				entity.fallDistance = 0;
			}
			if (isPlayer == worldObj.isRemote && entity.motionY < maxSpeed) {
				entity.motionY += LAUNCH_FORCE;
			}
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnGeyser(int sourceY, int water, boolean continuous) {
		if (eruptionTicks % GEYSER_PARTICLE_INTERVAL == 0) {
			CustomParticles.spawnGeyser(worldObj, xCoord + 0.5D, sourceY, zCoord + 0.5D, water);
		}
		if (eruptionTicks % GEYSER_SOUND_INTERVAL == 0) {
			worldObj.playSound(xCoord + 0.5D, sourceY + 0.5D, zCoord + 0.5D, Reference.MODERN_ASSET_VER + (continuous ? ":block.potent_sulfur.geyser_continuous_eruption_active" : ":block.potent_sulfur.geyser_eruption_active"), 1.0F, 1.0F, false);
		}
		eruptionTicks++;
	}

	@SideOnly(Side.CLIENT)
	private void spawnGas(int sourceY) {
		Random random = worldObj.rand;
		double angle = random.nextDouble() * Math.PI * 2;
		double distance = random.nextDouble() * GAS_RANGE;
		double x = xCoord + 0.5D + Math.cos(angle) * distance;
		double y = sourceY + 0.25D;
		double z = zCoord + 0.5D + Math.sin(angle) * distance;
		if (isReachedByGas(sourceY, x, y, z)) {
			CustomParticles.spawnNoxiousGas(worldObj, x, y, z);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		countdown = compound.hasKey("countdown") ? compound.getInteger("countdown") : -1;
	}

	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		compound.setInteger("countdown", countdown);
	}
}
