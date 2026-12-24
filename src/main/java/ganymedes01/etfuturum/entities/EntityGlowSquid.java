package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * A squid that glows in the dark water of caves. It is not an EntitySquid, because then it would count for the limit of squids, see WaterSpawner.
 */
public class EntityGlowSquid extends EntityAgeable implements IAnimals {

	private static final int DARK_TICKS = 16;
	private static final int DARK_TICKS_WHEN_HURT = 100;
	private static final float BABY_SCALE = 0.625F;
	private static final float BABY_CHANCE = 0.05F;
	private static final float PI = (float) Math.PI;
	private static final float RADIANS = PI / 180F;
	private static final int FULL_AIR = 300;
	private static final int SPAWN_DEPTH = 33;
	private static final int INK_PARTICLES = 30;
	private static final byte STATE_SYNC_TENTACLES = 19;
	private static final byte STATE_INK = 20;
	private static final double FLEE_DISTANCE = 10;
	private static final double FLEE_SPEED = 3;

	public float bodyPitch, prevBodyPitch;
	public float bodyRoll, prevBodyRoll;
	public float tentacleAngle, prevTentacleAngle;

	private float tentacleMovement;
	private float tentacleSpeed;
	private float rotateSpeed;
	private double directionX, directionY, directionZ;

	public EntityGlowSquid(World world) {
		super(world);
		setSize(0.8F, 0.8F);
		tentacleSpeed = getRandomTentacleSpeed();
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(DARK_TICKS, 0);
	}

	/**
	 * @return How long it stays dark after it was hurt
	 */
	public int getDarkTicks() {
		return dataWatcher.getWatchableObjectInt(DARK_TICKS);
	}

	private void setDarkTicks(int ticks) {
		dataWatcher.updateObject(DARK_TICKS, ticks);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("DarkTicksRemaining", getDarkTicks());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setDarkTicks(nbt.getInteger("DarkTicksRemaining"));
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		return AgeableGroupData.join(this, super.onSpawnWithEgg(data), BABY_CHANCE);
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityGlowSquid(worldObj);
	}

	@Override
	public void setScaleForAge(boolean child) {
		setScale(child ? BABY_SCALE : 1);
	}

	@Override
	public float getEyeHeight() {
		return height * 0.5F;
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return y <= worldObj.provider.getAverageGroundLevel() - 1 - SPAWN_DEPTH && worldObj.getBlock(x, y, z).getMaterial() == Material.water
				&& worldObj.getFullBlockLightValue(x, y, z) == 0 && worldObj.checkNoEntityCollision(boundingBox);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	public boolean handleWaterMovement() {
		inWater = AquaticMovement.isTouchingWater(this);
		if (inWater) {
			fallDistance = 0;
			extinguish();
		}
		return inWater;
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	public void onEntityUpdate() {
		int air = getAir();
		super.onEntityUpdate();
		AquaticMovement.updateAir(this, air, FULL_AIR, isInWater(), DamageSource.drown);
	}

	/* Movement */

	private float getRandomTentacleSpeed() {
		return 0.2F / (rand.nextFloat() + 1);
	}

	@Override
	protected void updateEntityActionState() {
		entityAge++;
		despawnEntity();
		if (entityAge > 100) {
			directionX = directionY = directionZ = 0;
		} else if (rand.nextInt(50) == 0 || !isInWater() || directionX == 0 && directionY == 0 && directionZ == 0) {
			float angle = rand.nextFloat() * PI * 2;
			directionX = MathHelper.cos(angle) * 0.2F;
			directionY = rand.nextFloat() * 0.2F - 0.1F;
			directionZ = MathHelper.sin(angle) * 0.2F;
		}
		flee();
	}

	private void flee() {
		EntityLivingBase attacker = getAITarget();
		if (attacker == null || !isInWater() || getDistanceSqToEntity(attacker) >= FLEE_DISTANCE * FLEE_DISTANCE) {
			return;
		}
		double x = posX - attacker.posX;
		double y = posY - attacker.posY;
		double z = posZ - attacker.posZ;
		Material material = worldObj.getBlock(MathHelper.floor_double(posX + x), MathHelper.floor_double(posY + y), MathHelper.floor_double(posZ + z)).getMaterial();
		if (material != Material.water && material != Material.air) {
			return;
		}
		double distance = Math.sqrt(x * x + y * y + z * z);
		double speed = (distance > 5 ? FLEE_SPEED - (distance - 5) / 5 : FLEE_SPEED) / 20;
		directionX = x * speed;
		directionY = material == Material.air ? 0 : y * speed;
		directionZ = z * speed;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		moveEntity(motionX, motionY, motionZ);
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		int darkTicks = getDarkTicks();
		if (worldObj.isRemote) {
			CustomParticles.spawnGlow(worldObj, posX + (rand.nextDouble() * 2 - 1) * width * 0.6D, boundingBox.minY + rand.nextDouble() * height,
					posZ + (rand.nextDouble() * 2 - 1) * width * 0.6D);
		} else if (darkTicks > 0) {
			setDarkTicks(darkTicks - 1);
		}
		prevBodyPitch = bodyPitch;
		prevBodyRoll = bodyRoll;
		prevTentacleAngle = tentacleAngle;
		moveTentacles();
		if (isInWater()) {
			swim();
		} else {
			tentacleAngle = MathHelper.abs(MathHelper.sin(tentacleMovement)) * PI * 0.25F;
			if (!worldObj.isRemote) {
				motionX = motionZ = 0;
				motionY = (motionY - 0.08D) * 0.98D;
			}
			bodyPitch += (-90 - bodyPitch) * 0.02F;
		}
	}

	private void moveTentacles() {
		tentacleMovement += tentacleSpeed;
		if (tentacleMovement <= PI * 2) {
			return;
		}
		if (worldObj.isRemote) {
			tentacleMovement = PI * 2;
			return;
		}
		tentacleMovement -= PI * 2;
		if (rand.nextInt(10) == 0) {
			tentacleSpeed = getRandomTentacleSpeed();
		}
		worldObj.setEntityState(this, STATE_SYNC_TENTACLES);
	}

	private void swim() {
		if (tentacleMovement < PI) {
			float progress = tentacleMovement / PI;
			tentacleAngle = MathHelper.sin(progress * progress * PI) * PI * 0.25F;
			if (progress > 0.75F) {
				if (!worldObj.isRemote) {
					motionX = directionX;
					motionY = directionY;
					motionZ = directionZ;
				}
				rotateSpeed = 1;
			} else {
				rotateSpeed *= 0.8F;
			}
		} else {
			tentacleAngle = 0;
			if (!worldObj.isRemote) {
				motionX *= 0.9D;
				motionY *= 0.9D;
				motionZ *= 0.9D;
			}
			rotateSpeed *= 0.99F;
		}
		renderYawOffset += (-(float) Math.atan2(motionX, motionZ) / RADIANS - renderYawOffset) * 0.1F;
		rotationYaw = renderYawOffset;
		bodyRoll += PI * rotateSpeed * 1.5F;
		bodyPitch += (-(float) Math.atan2(Math.sqrt(motionX * motionX + motionZ * motionZ), motionY) / RADIANS - bodyPitch) * 0.1F;
	}

	/* Light and ink */

	@Override
	public boolean attackEntityFrom(DamageSource source, float damage) {
		if (!super.attackEntityFrom(source, damage)) {
			return false;
		}
		if (!worldObj.isRemote) {
			setDarkTicks(DARK_TICKS_WHEN_HURT);
			if (source.getEntity() instanceof EntityLivingBase) {
				playSound(getSound("squirt"), getSoundVolume(), getSoundPitch());
				worldObj.setEntityState(this, STATE_INK);
			}
		}
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handleHealthUpdate(byte state) {
		if (state == STATE_SYNC_TENTACLES) {
			tentacleMovement = 0;
		} else if (state == STATE_INK) {
			spawnInk();
		} else {
			super.handleHealthUpdate(state);
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnInk() {
		Vec3 start = rotate(0, -1, 0);
		for (int i = 0; i < INK_PARTICLES; i++) {
			Vec3 direction = rotate(rand.nextFloat() * 0.6D - 0.3D, -1, rand.nextFloat() * 0.6D - 0.3D);
			double speed = ((isChild() ? 0.1D : 0.3D) + rand.nextFloat() * 2) * 0.1D;
			CustomParticles.spawnGlowInk(worldObj, posX + start.xCoord, boundingBox.minY + start.yCoord + 0.5D, posZ + start.zCoord,
					direction.xCoord * speed, direction.yCoord * speed, direction.zCoord * speed);
		}
	}

	private Vec3 rotate(double x, double y, double z) {
		Vec3 vector = Vec3.createVectorHelper(x, y, z);
		vector.rotateAroundX(prevBodyPitch * RADIANS);
		vector.rotateAroundY(-prevRenderYawOffset * RADIANS);
		return vector;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender(float partialTicks) {
		int brightness = super.getBrightnessForRender(partialTicks);
		int glow = (int) (MathHelper.clamp_float(1 - getDarkTicks() / 10F, 0, 1) * 15);
		return brightness & 0xFFFF0000 | Math.max(brightness & 0xFFFF, glow << 4);
	}

	/* Drops and sounds */

	@Override
	protected int getExperiencePoints(EntityPlayer player) {
		return 1 + rand.nextInt(3);
	}

	@Override
	protected Item getDropItem() {
		return ModItems.GLOW_INK_SAC.get();
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		dropItem(ModItems.GLOW_INK_SAC.get(), 1 + rand.nextInt(3) + rand.nextInt(looting + 1));
	}

	@Override
	public int getTalkInterval() {
		return 120;
	}

	@Override
	protected float getSoundVolume() {
		return 0.4F;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.glow_squid." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}
}
