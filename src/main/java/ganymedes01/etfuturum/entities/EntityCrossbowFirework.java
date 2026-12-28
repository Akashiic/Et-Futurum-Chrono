package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * Flies straight, explodes when it hits something, and hurts what is close if it has any stars.
 */
public class EntityCrossbowFirework extends EntityFireworkRocket {

	private static final double RANGE = 5;

	private EntityLivingBase shooter;

	public EntityCrossbowFirework(World world) {
		super(world);
	}

	public EntityCrossbowFirework(World world, ItemStack stack, EntityLivingBase shooter) {
		super(world, shooter.posX, shooter.posY + shooter.getEyeHeight() - 0.15D, shooter.posZ, stack);
		this.shooter = shooter;
	}

	/**
	 * One that nobody shot.
	 */
	public EntityCrossbowFirework(World world, ItemStack stack, double x, double y, double z) {
		super(world, x, y, z, stack);
	}

	public void setHeading(Vec3 direction, float speed, float inaccuracy) {
		// Has the only code for this that is not tied to one class of projectile.
		EntityArrow helper = new EntityArrow(worldObj);
		helper.setThrowableHeading(direction.xCoord, direction.yCoord, direction.zCoord, speed, inaccuracy);
		motionX = helper.motionX;
		motionY = helper.motionY;
		motionZ = helper.motionZ;
		prevRotationYaw = rotationYaw = helper.rotationYaw;
		prevRotationPitch = rotationPitch = helper.rotationPitch;
	}

	@Override
	public void onUpdate() {
		boolean wasDead = isDead;
		if (!worldObj.isRemote && !wasDead) {
			List<Entity> hit = Utils.getEntitiesInPath(this, 0.3D, entity -> entity != shooter);
			if (!hit.isEmpty()) {
				Entity target = hit.get(0);
				setPosition(target.posX, target.boundingBox.minY + target.height / 2, target.posZ);
				explode();
				return;
			}
		}
		double x = motionX;
		double y = motionY;
		double z = motionZ;
		MovingObjectPosition hit = worldObj.isRemote ? null : findBlock();
		// Takes back what the vanilla rocket adds in each tick.
		motionX /= 1.15D;
		motionY -= 0.04D;
		motionZ /= 1.15D;
		super.onUpdate();
		if (worldObj.isRemote) {
			return;
		}
		if (hit != null && !isDead) {
			ProjectileHits.hitBlock(this, hit);
		}
		if (isDead && !wasDead) {
			dealDamage();
		} else if (hit != null && getExplosions() > 0) {
			explode();
		} else {
			motionX = x;
			motionY = y;
			motionZ = z;
		}
	}

	private MovingObjectPosition findBlock() {
		Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
		return ProjectileHits.findBlock(this, worldObj, start, start.addVector(motionX, motionY, motionZ));
	}

	private void explode() {
		worldObj.setEntityState(this, (byte) 17);
		VibrationManager.emit(worldObj, VibrationEvent.EXPLODE, posX, posY, posZ, shooter, null);
		setDead();
		dealDamage();
	}

	private int getExplosions() {
		ItemStack stack = dataWatcher.getWatchableObjectItemStack(8);
		if (stack == null || !stack.hasTagCompound()) {
			return 0;
		}
		return stack.getTagCompound().getCompoundTag("Fireworks").getTagList("Explosions", 10).tagCount();
	}

	@SuppressWarnings("unchecked")
	private void dealDamage() {
		int explosions = getExplosions();
		if (explosions == 0) {
			return;
		}
		DamageSource source = new EntityDamageSourceIndirect("fireworks", this, shooter).setExplosion();
		for (Entity target : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(RANGE, RANGE, RANGE))) {
			double distance = getDistanceToEntity(target);
			if (distance <= RANGE && canReach(target)) {
				target.attackEntityFrom(source, (5 + explosions * 2) * (float) Math.sqrt((RANGE - distance) / RANGE));
			}
		}
	}

	private boolean canReach(Entity target) {
		for (int i = 0; i < 2; i++) {
			Vec3 end = Vec3.createVectorHelper(target.posX, target.boundingBox.minY + target.height * 0.5D * i, target.posZ);
			if (worldObj.func_147447_a/*rayTraceBlocks*/(Vec3.createVectorHelper(posX, posY, posZ), end, false, true, false) == null) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (dataWatcher.getWatchableObjectItemStack(8) == null) {
			setDead();
		}
	}
}
