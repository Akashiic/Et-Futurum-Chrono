package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import ganymedes01.etfuturum.lib.Reference;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Doesn't explode or burn, but leaves the breath of the dragon where it hits.
 */
public class EntityDragonFireball extends EntityFireball implements IEntityAdditionalSpawnData {

	private static final String TAG_POWER = "power";
	private static final double SPLASH_RANGE = 4;
	private static final double SPLASH_HEIGHT = 2;

	public EntityDragonFireball(World world) {
		super(world);
	}

	public EntityDragonFireball(World world, EntityLivingBase shooter, double x, double y, double z, double directionX, double directionY, double directionZ) {
		super(world, x, y, z, directionX, directionY, directionZ);
		shootingEntity = shooter;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			for (int i = 0; i < 4; i++) {
				CustomParticles.spawnDragonBreath(worldObj, posX + (rand.nextDouble() - 0.5D) * width, posY + rand.nextDouble() * height, posZ + (rand.nextDouble() - 0.5D) * width, 0, 0, 0);
			}
		}
	}

	@Override
	protected void onImpact(MovingObjectPosition hit) {
		if (worldObj.isRemote || hit.entityHit != null && shootingEntity != null && hit.entityHit.isEntityEqual(shootingEntity)) {
			return;
		}
		Entity place = this;
		for (EntityLivingBase entity : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(SPLASH_RANGE, SPLASH_HEIGHT, SPLASH_RANGE))) {
			if (entity.isEntityAlive() && getDistanceSqToEntity(entity) < SPLASH_RANGE * SPLASH_RANGE) {
				place = entity;
				break;
			}
		}
		EntityDragonBreath breath = new EntityDragonBreath(worldObj, shootingEntity);
		breath.setPosition(place.posX, place.boundingBox.minY, place.posZ);
		worldObj.spawnEntityInWorld(breath);
		playSound(Reference.MCAssetVer + ":entity.dragon_fireball.explode", 1.0F, rand.nextFloat() * 0.1F + 0.9F);
		setDead();
	}

	@Override
	public boolean isBurning() {
		return false;
	}

	@Override
	public boolean canBeCollidedWith() {
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setTag(TAG_POWER, newDoubleNBTList(accelerationX, accelerationY, accelerationZ));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		if (!compound.hasKey("direction")) {
			//Vanilla would remove one that a command makes without it
			compound.setTag("direction", newDoubleNBTList(motionX, motionY, motionZ));
		}
		super.readEntityFromNBT(compound);
		NBTTagList power = compound.getTagList(TAG_POWER, 6);
		accelerationX = power.func_150309_d(0);
		accelerationY = power.func_150309_d(1);
		accelerationZ = power.func_150309_d(2);
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		buffer.writeDouble(accelerationX);
		buffer.writeDouble(accelerationY);
		buffer.writeDouble(accelerationZ);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		accelerationX = buffer.readDouble();
		accelerationY = buffer.readDouble();
		accelerationZ = buffer.readDouble();
	}
}
