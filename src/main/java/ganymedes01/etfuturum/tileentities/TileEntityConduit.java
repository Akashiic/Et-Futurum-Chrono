package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Gives players in water conduit power if there is a frame of prismarine around it, and attacks monsters if the frame is complete.
 */
public class TileEntityConduit extends TileEntitySynced {

	private static final int REFRESH_INTERVAL = 40;
	private static final int AMBIENT_SOUND_INTERVAL = 80;
	private static final int EFFECT_DURATION = 260;
	private static final int MIN_FRAME = 16;
	private static final int FULL_FRAME = 42;
	private static final int FRAME_BLOCKS_PER_RANGE = 7;
	private static final int RANGE_STEP = 16;
	private static final double ATTACK_RANGE = 8;
	private static final float ATTACK_DAMAGE = 4;
	private static final int PARTICLE_CHANCE = 50;
	private static final int NO_TARGET = -1;

	private final List<ChunkCoordinates> frame = new ArrayList<>();
	private boolean active;
	private EntityLivingBase target;
	/** Only used by the client. */
	private int targetId = NO_TARGET;
	private int ticks;
	private int activeTicks;
	private long nextShortSound;

	public boolean isActive() {
		return active;
	}

	/**
	 * @return If the frame is complete, so that it attacks monsters
	 */
	public boolean isHunting() {
		return frame.size() >= FULL_FRAME;
	}

	public int getTicks() {
		return ticks;
	}

	public int getActiveTicks() {
		return activeTicks;
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		ticks++;
		long time = worldObj.getTotalWorldTime();
		boolean refresh = time % REFRESH_INTERVAL == 0;
		if (refresh) {
			boolean wasActive = active;
			findFrame();
			active = frame.size() >= MIN_FRAME;
			if (!worldObj.isRemote) {
				if (active != wasActive) {
					playSound(active ? "activate" : "deactivate");
				}
				if (active) {
					giveEffect();
				}
				attack();
			}
		}
		if (active) {
			activeTicks++;
		}
		if (worldObj.isRemote) {
			spawnParticles();
		} else if (active) {
			if (time % AMBIENT_SOUND_INTERVAL == 0) {
				playSound("ambient");
			}
			if (time > nextShortSound) {
				nextShortSound = time + 60 + worldObj.rand.nextInt(40);
				playSound("ambient.short");
			}
		}
	}

	private void playSound(String sound) {
		worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.conduit." + sound, 1, 1);
	}

	private boolean isInWater() {
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				for (int z = -1; z <= 1; z++) {
					boolean center = x == 0 && y == 0 && z == 0;
					if ((!center || CompatWater.hasWaterlogging()) && !CompatWater.isWater(worldObj, xCoord + x, yCoord + y, zCoord + z)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * The frame are three rings with a size of 5 blocks, one for each axis.
	 */
	private void findFrame() {
		frame.clear();
		if (!isInWater()) {
			return;
		}
		for (int x = -2; x <= 2; x++) {
			for (int y = -2; y <= 2; y++) {
				for (int z = -2; z <= 2; z++) {
					if (isRing(x, y, z) && isFrameBlock(worldObj.getBlock(xCoord + x, yCoord + y, zCoord + z))) {
						frame.add(new ChunkCoordinates(x, y, z));
					}
				}
			}
		}
	}

	private static boolean isRing(int x, int y, int z) {
		return x == 0 && (Math.abs(y) == 2 || Math.abs(z) == 2) || y == 0 && (Math.abs(x) == 2 || Math.abs(z) == 2) || z == 0 && (Math.abs(x) == 2 || Math.abs(y) == 2);
	}

	private static boolean isFrameBlock(Block block) {
		return ModBlocks.PRISMARINE_BLOCK.isEnabled() && (block == ModBlocks.PRISMARINE_BLOCK.get() || block == ModBlocks.SEA_LANTERN.get());
	}

	private AxisAlignedBB getArea(double range) {
		return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1).expand(range, range, range);
	}

	private boolean isCloserThan(Entity entity, double range) {
		double x = MathHelper.floor_double(entity.posX) - xCoord;
		double y = MathHelper.floor_double(entity.boundingBox.minY) - yCoord;
		double z = MathHelper.floor_double(entity.posZ) - zCoord;
		return x * x + y * y + z * z < range * range;
	}

	private void giveEffect() {
		int range = frame.size() / FRAME_BLOCKS_PER_RANGE * RANGE_STEP;
		for (EntityPlayer player : worldObj.getEntitiesWithinAABB(EntityPlayer.class, getArea(range))) {
			if (player.isWet() && isCloserThan(player, range)) {
				player.addPotionEffect(new PotionEffect(ModPotions.conduitPower.getId(), EFFECT_DURATION, 0, true));
			}
		}
	}

	private void attack() {
		EntityLivingBase oldTarget = target;
		if (!active || !isHunting()) {
			target = null;
		} else if (target == null) {
			target = findTarget();
		} else if (!target.isEntityAlive() || target.worldObj != worldObj || !isCloserThan(target, ATTACK_RANGE)) {
			target = null;
		}
		if (target != null) {
			worldObj.playSoundAtEntity(target, Reference.MCAssetVer + ":block.conduit.attack.target", 1, 1);
			target.attackEntityFrom(DamageSource.magic, ATTACK_DAMAGE);
		}
		if (target != oldTarget) {
			markForSync();
		}
	}

	private EntityLivingBase findTarget() {
		List<EntityLivingBase> targets = worldObj.selectEntitiesWithinAABB(EntityLivingBase.class, getArea(ATTACK_RANGE), entity -> entity instanceof IMob && entity.isEntityAlive() && entity.isWet());
		return targets.isEmpty() ? null : targets.get(worldObj.rand.nextInt(targets.size()));
	}

	private void spawnParticles() {
		Random random = worldObj.rand;
		double height = MathHelper.sin((ticks + 35) * 0.1F) / 2 + 0.5F;
		height = (height * height + height) * 0.3D;
		for (ChunkCoordinates block : frame) {
			if (random.nextInt(PARTICLE_CHANCE) == 0) {
				CustomParticles.spawnNautilus(worldObj, xCoord + 0.5D, yCoord + 1.5D + height, zCoord + 0.5D,
						block.posX - 0.5D + random.nextFloat(), block.posY - 2 + random.nextFloat(), block.posZ - 0.5D + random.nextFloat());
			}
		}
		Entity attacked = targetId == NO_TARGET ? null : worldObj.getEntityByID(targetId);
		if (attacked != null) {
			CustomParticles.spawnNautilus(worldObj, attacked.posX, attacked.posY + attacked.getEyeHeight(), attacked.posZ,
					(random.nextFloat() - 0.5D) * (3 + attacked.width), random.nextFloat() * attacked.height - 1, (random.nextFloat() - 0.5D) * (3 + attacked.width));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		//The ID is only valid as long as the entity is loaded, this is for the client
		nbt.setInteger("target", target == null ? NO_TARGET : target.getEntityId());
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		targetId = nbt.hasKey("target") ? nbt.getInteger("target") : NO_TARGET;
	}
}
