package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

/**
 * Comes out of the ground after some time, bites who stands there, and disappears.
 */
public class EntityEvokerFangs extends Entity {

	private static final byte BITE_EVENT = 4;
	private static final int BITE_DURATION = 20;
	private static final int LIFE_TIME = BITE_DURATION + 2;
	/** How long after it appears it hurts. */
	private static final int DAMAGE_DELAY = 8;
	private static final int PARTICLE_TIME = 14;
	private static final float DAMAGE = 6;

	private final OwnerReference owner = new OwnerReference();
	private int warmup;
	private int lifeTicks = LIFE_TIME;
	private boolean hasAppeared;

	public EntityEvokerFangs(World world) {
		super(world);
		setSize(0.5F, 0.8F);
	}

	/**
	 * @param yaw    Where it points to
	 * @param warmup After how many ticks it appears
	 */
	public EntityEvokerFangs(World world, double x, double y, double z, float yaw, int warmup, EntityLivingBase owner) {
		this(world);
		this.warmup = warmup;
		this.owner.set(owner);
		setLocationAndAngles(x, y, z, yaw, 0);
	}

	@Override
	protected void entityInit() {
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		warmup = nbt.getInteger("Warmup");
		owner.readFromNBT(nbt);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setInteger("Warmup", warmup);
		owner.writeToNBT(nbt);
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			if (hasAppeared && --lifeTicks == PARTICLE_TIME) {
				spawnParticles();
			}
			return;
		}
		if (--warmup >= 0) {
			return;
		}
		if (warmup == -DAMAGE_DELAY) {
			bite();
		}
		if (!hasAppeared) {
			hasAppeared = true;
			worldObj.setEntityState(this, BITE_EVENT);
		}
		if (--lifeTicks < 0) {
			setDead();
		}
	}

	private void spawnParticles() {
		for (int i = 0; i < 12; i++) {
			double x = posX + (rand.nextDouble() * 2 - 1) * width * 0.5D;
			double y = posY + 1.05D + rand.nextDouble();
			double z = posZ + (rand.nextDouble() * 2 - 1) * width * 0.5D;
			worldObj.spawnParticle("crit", x, y, z, (rand.nextDouble() * 2 - 1) * 0.3D, 0.3D + rand.nextDouble() * 0.3D, (rand.nextDouble() * 2 - 1) * 0.3D);
		}
	}

	@SuppressWarnings("unchecked")
	private void bite() {
		EntityLivingBase summoner = owner.get(worldObj);
		for (EntityLivingBase target : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(0.2D, 0, 0.2D))) {
			if (summoner == null) {
				target.attackEntityFrom(DamageSource.magic, DAMAGE);
			} else if (target != summoner && !summoner.isOnSameTeam(target)) {
				target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, summoner), DAMAGE);
			}
		}
	}

	@Override
	public void handleHealthUpdate(byte id) {
		if (id == BITE_EVENT) {
			hasAppeared = true;
			worldObj.playSound(posX, posY, posZ, Reference.MCAssetVer + ":entity.evoker_fangs.attack", 1, rand.nextFloat() * 0.2F + 0.85F, false);
		} else {
			super.handleHealthUpdate(id);
		}
	}

	/**
	 * @return 0 if it has not appeared yet, 1 when it disappears
	 */
	public float getBiteProgress(float partialTicks) {
		if (!hasAppeared) {
			return 0;
		}
		int remaining = lifeTicks - (LIFE_TIME - BITE_DURATION);
		return remaining <= 0 ? 1 : 1 - (remaining - partialTicks) / BITE_DURATION;
	}
}
