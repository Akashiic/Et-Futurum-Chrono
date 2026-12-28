package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;


/**
 * Flies straight, explodes when it hits something, and hurts what is close if it has any stars.
 */
public class EntityCrossbowFirework extends EntityFireworkRocket {

	private EntityLivingBase shooter;
	private boolean leftShooter;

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
		if (worldObj.isRemote || isDead) {
			fly();
			return;
		}
		leftShooter |= ProjectileMotion.hasLeft(this, shooter);
		Entity target = FireworkRockets.findEntity(this, entity -> leftShooter || !ProjectileMotion.isConnected(entity, shooter));
		MovingObjectPosition block = FireworkRockets.findBlock(this);
		double x = motionX;
		double y = motionY;
		double z = motionZ;
		fly();
		motionX = x;
		motionY = y;
		motionZ = z;
		if (isDead) {
			FireworkRockets.dealDamage(this, shooter);
		} else {
			FireworkRockets.hit(this, shooter, target, block);
		}
	}

	/**
	 * Takes back what the vanilla rocket adds in each tick.
	 */
	private void fly() {
		motionX /= 1.15D;
		motionY -= 0.04D;
		motionZ /= 1.15D;
		super.onUpdate();
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (dataWatcher.getWatchableObjectItemStack(8) == null) {
			setDead();
		}
	}
}
