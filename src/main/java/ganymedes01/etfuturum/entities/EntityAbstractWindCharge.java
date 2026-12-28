package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import cpw.mods.fml.common.registry.IThrowableEntity;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/**
 * Flies straight ahead until it hits something, and bursts. Who hits it sends it where they look.
 */
public abstract class EntityAbstractWindCharge extends Entity implements IProjectile, IThrowableEntity {

	private static final int ACCELERATES = 16;
	private static final float SIZE = 0.3125F;
	/** The position is not at the bottom of the box. */
	private static final double BOX_OFFSET = 0.15D;
	private static final double ACCELERATION = 0.1D;
	private static final double RENDER_DISTANCE = SIZE * 4 * 64;
	/** How far above the world it can get. */
	private static final int MAX_HEIGHT_ABOVE_WORLD = 30;
	private static final int MAX_DEPTH_BELOW_WORLD = 64;
	private static final double BLOCK_DISTANCE = 0.25D;

	private final OwnerReference owner = new OwnerReference();
	private Entity thrower;
	/** It can not hit its owner before that. */
	private boolean leftOwner;

	protected EntityAbstractWindCharge(World world) {
		super(world);
		setSize(SIZE, SIZE);
	}

	protected EntityAbstractWindCharge(World world, EntityLivingBase owner, double x, double y, double z) {
		this(world);
		setPosition(x, y, z);
		setThrower(owner);
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(ACCELERATES, (byte) 0);
	}

	/**
	 * @return The entities that were pushed
	 */
	protected abstract List<Entity> burst(double x, double y, double z);

	@Override
	public void setPosition(double x, double y, double z) {
		posX = x;
		posY = y;
		posZ = z;
		double radius = width / 2;
		boundingBox.setBounds(x - radius, y - BOX_OFFSET, z - radius, x + radius, y - BOX_OFFSET + height, z + radius);
	}

	/**
	 * Unlike normal ones it does not get moved out of blocks.
	 */
	@Override
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
		setPosition(x, y, z);
	}

	@Override
	public Entity getThrower() {
		return worldObj.isRemote || thrower != null ? thrower : owner.get(worldObj);
	}

	@Override
	public void setThrower(Entity entity) {
		thrower = entity;
		owner.set(entity instanceof EntityLivingBase living ? living : null);
	}

	@Override
	public void setThrowableHeading(double x, double y, double z, float speed, float inaccuracy) {
		double length = Math.sqrt(x * x + y * y + z * z);
		double spread = 0.0172275D * inaccuracy;
		motionX = (x / length + randomTriangle(spread)) * speed;
		motionY = (y / length + randomTriangle(spread)) * speed;
		motionZ = (z / length + randomTriangle(spread)) * speed;
		isAirBorne = true;
		Utils.rotateTowardsMovement(this, 1);
	}

	private double randomTriangle(double spread) {
		return spread * (rand.nextDouble() - rand.nextDouble());
	}

	@Override
	public void setVelocity(double x, double y, double z) {
		motionX = x;
		motionY = y;
		motionZ = z;
	}

	@Override
	public void onUpdate() {
		lastTickPosX = prevPosX = posX;
		lastTickPosY = prevPosY = posY;
		lastTickPosZ = prevPosZ = posZ;
		prevRotationYaw = rotationYaw;
		prevRotationPitch = rotationPitch;
		ticksExisted++;
		if (!worldObj.isRemote) {
			if (getThrower() != null && getThrower().isDead || !worldObj.blockExists(MathHelper.floor_double(posX), 0, MathHelper.floor_double(posZ))) {
				setDead();
				return;
			}
			if (posY > worldObj.getHeight() + MAX_HEIGHT_ABOVE_WORLD || posY < CompatBelowCore.getMinY(worldObj) - MAX_DEPTH_BELOW_WORLD) {
				burst(posX, posY, posZ);
				setDead();
				return;
			}
		}
		if (dataWatcher.getWatchableObjectByte(ACCELERATES) != 0) {
			accelerate();
		}
		Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
		Vec3 end = start.addVector(motionX, motionY, motionZ);
		MovingObjectPosition hit = ProjectileHits.findBlock(this, worldObj, start, end);
		if (!worldObj.isRemote) {
			updateLeftOwner();
			List<Entity> targets = Utils.getEntitiesInPath(this, MathHelper.clamp_float((ticksExisted - 2) / 20F, 0, 0.3F), this::canHit);
			if (!targets.isEmpty()) {
				hitEntity(targets.get(0));
				return;
			}
		}
		if (hit != null) {
			end = hit.hitVec;
		}
		setPosition(end.xCoord, end.yCoord, end.zCoord);
		Utils.rotateTowardsMovement(this, 0.2F);
		if (worldObj.isRemote) {
			return;
		}
		//Blocks react to it like to other projectiles
		func_145775_I/*doBlockCollisions*/();
		if (hit != null && !isDead) {
			ProjectileHits.hitBlock(this, hit);
			ForgeDirection side = ForgeDirection.getOrientation(hit.sideHit);
			burst(posX + side.offsetX * BLOCK_DISTANCE, posY + side.offsetY * BLOCK_DISTANCE, posZ + side.offsetZ * BLOCK_DISTANCE);
			setDead();
		}
	}

	private void accelerate() {
		double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
		if (speed > 0) {
			double factor = (speed + ACCELERATION) / speed;
			motionX *= factor;
			motionY *= factor;
			motionZ *= factor;
		}
	}

	private void updateLeftOwner() {
		if (!leftOwner) {
			Entity entity = getThrower();
			leftOwner = entity == null || !entity.boundingBox.intersectsWith(boundingBox.addCoord(motionX, motionY, motionZ).expand(1, 1, 1));
		}
	}

	private boolean canHit(Entity entity) {
		if (entity.noClip || entity instanceof EntityAbstractWindCharge || entity instanceof EntityEnderCrystal || entity instanceof EntityPlayer player && SpectatorMode.isSpectator(player)) {
			return false;
		}
		Entity shooter = getThrower();
		return leftOwner || entity != shooter && (shooter == null || entity != shooter.ridingEntity && entity != shooter.riddenByEntity);
	}

	private void hitEntity(Entity target) {
		Entity shooter = getThrower();
		if (shooter instanceof EntityLivingBase living) {
			living.setLastAttacker(target);
		}
		DamageSource source = new EntityDamageSourceIndirect(shooter instanceof EntityPlayer ? "player" : "mob", this, shooter == null ? this : shooter).setProjectile();
		EntityLivingBase lastEnemy = target instanceof EntityLivingBase living ? living.getAITarget() : null;
		Entity lastPrey = target instanceof EntityCreature creature ? creature.getEntityToAttack() : null;
		target.attackEntityFrom(source, 1);
		if (isNotAngered(target)) {
			((EntityLivingBase) target).setRevengeTarget(lastEnemy);
			if (target instanceof EntityCreature creature) {
				creature.setTarget(lastPrey);
			}
		}
		burst(posX, posY, posZ);
		setDead();
	}

	private static boolean isNotAngered(Entity entity) {
		return entity instanceof EntityBreeze || entity instanceof EntitySpider || entity.getClass() == EntitySlime.class
				|| entity instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() != 1 && !(entity instanceof EntityParched)
				|| entity instanceof EntityZombie zombie && !zombie.isVillager() && !(entity instanceof EntityPigZombie) && !(entity instanceof EntityDrowned);
	}

	/**
	 * @return false if it can not be sent back now
	 */
	protected boolean canBeDeflected() {
		return true;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity attacker = source.getEntity();
		if (worldObj.isRemote || isDead || attacker == null || !canBeDeflected()) {
			return false;
		}
		Vec3 look = attacker.getLookVec();
		if (look == null) {
			return false;
		}
		motionX = look.xCoord;
		motionY = look.yCoord;
		motionZ = look.zCoord;
		setThrower(attacker);
		leftOwner = false;
		dataWatcher.updateObject(ACCELERATES, (byte) 1);
		velocityChanged = true;
		isAirBorne = true;
		return true;
	}

	@Override
	public boolean canBeCollidedWith() {
		return true;
	}

	@Override
	public float getCollisionBorderSize() {
		return 1;
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return distance < RENDER_DISTANCE * RENDER_DISTANCE;
	}

	@Override
	public float getShadowSize() {
		return 0;
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setBoolean("Accelerates", dataWatcher.getWatchableObjectByte(ACCELERATES) != 0);
		nbt.setBoolean("LeftOwner", leftOwner);
		owner.writeToNBT(nbt);
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		dataWatcher.updateObject(ACCELERATES, (byte) (nbt.getBoolean("Accelerates") ? 1 : 0));
		leftOwner = nbt.getBoolean("LeftOwner");
		owner.readFromNBT(nbt);
	}
}
