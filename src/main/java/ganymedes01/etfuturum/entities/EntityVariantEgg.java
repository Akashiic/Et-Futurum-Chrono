package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.storage.AnimalVariant;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * A thrown brown or blue egg, whose chicks look like the chicken that laid it.
 */
public class EntityVariantEgg extends EntityEgg {

	private static final int COLD_WATCHER = 16;
	private static final String TAG_COLD = "Cold";

	public EntityVariantEgg(World world) {
		super(world);
	}

	public EntityVariantEgg(World world, EntityLivingBase thrower) {
		super(world, thrower);
	}

	public EntityVariantEgg(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(COLD_WATCHER, (byte) 0);
	}

	public boolean isCold() {
		return dataWatcher.getWatchableObjectByte(COLD_WATCHER) != 0;
	}

	public void setCold(boolean isCold) {
		dataWatcher.updateObject(COLD_WATCHER, (byte) (isCold ? 1 : 0));
	}

	@Override
	protected void onImpact(MovingObjectPosition hit) {
		if (hit.entityHit != null) {
			hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), 0);
		}
		if (worldObj.isRemote) {
			String particle = "iconcrack_" + Item.getIdFromItem((isCold() ? ModItems.BLUE_EGG : ModItems.BROWN_EGG).get());
			for (int i = 0; i < 8; i++) {
				worldObj.spawnParticle(particle, posX, posY, posZ, (rand.nextFloat() - 0.5D) * 0.08D, (rand.nextFloat() - 0.5D) * 0.08D, (rand.nextFloat() - 0.5D) * 0.08D);
			}
			return;
		}
		if (rand.nextInt(8) == 0) {
			int chicks = rand.nextInt(32) == 0 ? 4 : 1;
			for (int i = 0; i < chicks; i++) {
				EntityChicken chick = new EntityChicken(worldObj);
				chick.setGrowingAge(-24000);
				chick.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
				AnimalVariant variant = AnimalVariant.get(chick);
				if (variant != null) {
					variant.setName(isCold() ? AnimalVariant.COLD : AnimalVariant.WARM);
				}
				worldObj.spawnEntityInWorld(chick);
			}
		}
		setDead();
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound compound) {
		super.writeEntityToNBT(compound);
		compound.setBoolean(TAG_COLD, isCold());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound compound) {
		super.readEntityFromNBT(compound);
		setCold(compound.getBoolean(TAG_COLD));
	}
}
