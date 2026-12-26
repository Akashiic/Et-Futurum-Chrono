package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Turns a mob into another one that has been in water or powder snow for some time. The time is kept in a tag of the mob, so it also works for
 * mobs of the game.
 */
public enum MobConversion {

	DROWNING("Drowning", 600) {
		@Override
		protected boolean isAffected(EntityLiving mob) {
			return mob.isInsideOfMaterial(Material.water);
		}
	},
	FREEZING("Freezing", BlockPowderSnow.TICKS_TO_FREEZE) {
		@Override
		protected boolean isAffected(EntityLiving mob) {
			return ModBlocks.POWDER_SNOW.isEnabled() && BlockPowderSnow.isInside(mob) && !BlockPowderSnow.hasWarmArmor(mob);
		}
	};

	private static final int CONVERSION_TIME = 300;
	private static final String[] NOT_COPIED = {"UUIDMost", "UUIDLeast", "Attributes", "Health", "HealF", "SkeletonType", "IsVillager", "ConversionTime"};

	private final String tag;
	private final int timeToStart;

	MobConversion(String name, int timeToStart) {
		tag = "etfuturum_" + name + "Time";
		this.timeToStart = timeToStart;
	}

	protected abstract boolean isAffected(EntityLiving mob);

	/**
	 * Has to be called in each tick, on the server.
	 *
	 * @return If it is time to call {@link #convert}
	 */
	public boolean tick(EntityLiving mob) {
		NBTTagCompound data = mob.getEntityData();
		if (!mob.isEntityAlive() || !isAffected(mob)) {
			data.removeTag(tag);
			return false;
		}
		int time = data.getInteger(tag) + 1;
		data.setInteger(tag, time);
		return time > timeToStart + CONVERSION_TIME;
	}

	/**
	 * @return If it already changes and shakes. Only the server knows it.
	 */
	public boolean isConverting(EntityLiving mob) {
		return mob.getEntityData().getInteger(tag) >= timeToStart;
	}

	/**
	 * The new mob has the equipment, name, effects and age of the old one, but all of its health.
	 *
	 * @param sound Without the version, or null if there is none
	 * @return If it worked. A mod can forbid the new mob, then the old one stays and its time starts again.
	 */
	public static boolean convert(EntityLiving mob, EntityLiving newMob, String sound) {
		NBTTagCompound nbt = new NBTTagCompound();
		mob.writeToNBT(nbt);
		for (String name : NOT_COPIED) {
			nbt.removeTag(name);
		}
		newMob.readFromNBT(nbt);
		for (MobConversion conversion : values()) {
			newMob.getEntityData().removeTag(conversion.tag);
		}
		newMob.rotationYawHead = mob.rotationYawHead;
		newMob.renderYawOffset = mob.renderYawOffset;

		Entity mount = mob.ridingEntity;
		Entity rider = mob.riddenByEntity;
		if (mount != null) {
			mob.mountEntity(null);
			newMob.setLocationAndAngles(mob.posX, mob.posY, mob.posZ, mob.rotationYaw, mob.rotationPitch);
		}
		if (rider != null) {
			rider.mountEntity(null);
		}
		boolean spawned = mob.worldObj.spawnEntityInWorld(newMob);
		if (!spawned && !isReplaced(newMob)) {
			for (MobConversion conversion : values()) {
				mob.getEntityData().removeTag(conversion.tag);
			}
			if (mount != null) {
				mob.mountEntity(mount);
			}
			if (rider != null) {
				rider.mountEntity(mob);
			}
			return false;
		}
		mob.setDead();
		if (spawned) {
			if (mount != null) {
				newMob.mountEntity(mount);
			}
			if (rider != null) {
				rider.mountEntity(newMob);
			}
			if (sound != null) {
				newMob.worldObj.playSoundAtEntity(newMob, Reference.MCAssetVer + ":" + sound, 2, 1 + (newMob.getRNG().nextFloat() - newMob.getRNG().nextFloat()) * 0.2F);
			}
		}
		return true;
	}

	/**
	 * @return If there is another mob for it, which has its UUID
	 */
	private static boolean isReplaced(EntityLiving mob) {
		for (Object entity : mob.worldObj.loadedEntityList) {
			if (((Entity) entity).getUniqueID().equals(mob.getUniqueID())) {
				return true;
			}
		}
		return false;
	}
}
