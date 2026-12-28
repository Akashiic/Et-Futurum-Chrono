package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.NamedParticles;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityLlamaSpit extends EntityThrowable {

	private static final int PARTICLES = 7;

	public EntityLlamaSpit(World world) {
		super(world);
	}

	public EntityLlamaSpit(World world, EntityLlama llama) {
		super(world, llama);
		float yaw = llama.renderYawOffset * (float) Math.PI / 180;
		double distance = (llama.width + 1) * 0.5D;
		setPosition(llama.posX - distance * MathHelper.sin(yaw), llama.posY + llama.getEyeHeight() - 0.1D, llama.posZ + distance * MathHelper.cos(yaw));
	}

	@Override
	protected float getGravityVelocity() {
		return 0.06F;
	}

	@Override
	public void onUpdate() {
		if (worldObj.isRemote && ticksExisted == 0) {
			for (int i = 0; i < PARTICLES; i++) {
				double speed = 0.4D + 0.1D * i;
				worldObj.spawnParticle(NamedParticles.SPIT, posX, posY, posZ, motionX * speed, motionY, motionZ * speed);
			}
		}
		super.onUpdate();
		if (!worldObj.isRemote && worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)).getMaterial() != Material.air) {
			setDead();
		}
	}

	@Override
	protected void onImpact(MovingObjectPosition hit) {
		if (worldObj.isRemote) {
			return;
		}
		EntityLivingBase thrower = getThrower();
		if (hit.entityHit != null && thrower != null) {
			hit.entityHit.attackEntityFrom(new EntityDamageSourceIndirect("mob", this, thrower).setProjectile(), 1);
		}
		setDead();
	}
}
