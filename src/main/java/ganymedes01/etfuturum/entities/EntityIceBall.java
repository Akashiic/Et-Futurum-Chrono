package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Hurts more the faster it is.
 */
public class EntityIceBall extends EntityThrowable {

	public static final float GRAVITY = 0.03F;
	private static final double DAMAGE_PER_SPEED = 1.3D;
	private static final int PARTICLES = 8;

	public EntityIceBall(World world) {
		super(world);
	}

	public EntityIceBall(World world, EntityLivingBase thrower) {
		super(world, thrower);
	}

	public EntityIceBall(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Override
	protected float getGravityVelocity() {
		return GRAVITY;
	}

	@Override
	protected void onImpact(MovingObjectPosition hit) {
		if (worldObj.isRemote) {
			String particle = "iconcrack_" + Item.getIdFromItem(ModItems.ICE_BALL.get());
			for (int i = 0; i < PARTICLES; i++) {
				worldObj.spawnParticle(particle, posX, posY, posZ, 0, 0, 0);
			}
			return;
		}
		if (hit.entityHit != null && !(hit.entityHit instanceof EntityWither wither && wither.isArmored())) {
			double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
			hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), MathHelper.ceiling_double_int(speed * DAMAGE_PER_SPEED));
		}
		playSound(Reference.MCAssetVer + ":entity.ice_ball.break", 0.5F, 0.4F / (rand.nextFloat() * 0.4F + 0.8F));
		setDead();
	}
}
