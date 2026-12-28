package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIClimbPowderSnow;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.List;

/**
 * Comes from ender pearls and only lives for two minutes. Endermen hate them.
 */
public class EntityEndermite extends EntityMob {

	private static final int MAX_LIFETIME = 2400;
	private static final int ENDERMAN_INTERVAL = 20;
	private static final double ENDERMAN_RANGE = 64;
	private static final double ENDERMAN_RANGE_Y = 4;

	private int lifetime;

	public EntityEndermite(World world) {
		super(world);
		experienceValue = 3;
		setSize(0.4F, 0.3F);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new EntityAIClimbPowderSnow(this));
		tasks.addTask(2, new EntityAIMeleeAttack(this, 1, false));
		tasks.addTask(3, new EntityAIWander(this, 1.0D));
		tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
		tasks.addTask(8, new EntityAILookIdle(this));
		targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
		targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 3, true));
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return 0.13F;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(8.0D);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2.0D);
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.endermite.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.endermite.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.endermite.death";
	}

	/**
	 * MCP name: {@code playStepSound}
	 */
	@Override
	protected void func_145780_a(int x, int y, int z, Block block) {
		playSound(Reference.MCAssetVer + ":entity.endermite.step", 0.15F, 1.0F);
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		lifetime = nbt.getInteger("Lifetime");
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Lifetime", lifetime);
	}

	@Override
	public void onUpdate() {
		renderYawOffset = rotationYaw;
		super.onUpdate();
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();

		if (worldObj.isRemote) {
			for (int i = 0; i < 2; i++) {
				worldObj.spawnParticle("portal", posX + (rand.nextDouble() - 0.5D) * width, posY + rand.nextDouble() * height, posZ + (rand.nextDouble() - 0.5D) * width,
						(rand.nextDouble() - 0.5D) * 2.0D, -rand.nextDouble(), (rand.nextDouble() - 0.5D) * 2.0D);
			}
			return;
		}
		if (!isNoDespawnRequired() && ++lifetime >= MAX_LIFETIME) {
			setDead();
		} else if (isEntityAlive() && (ticksExisted + getEntityId()) % ENDERMAN_INTERVAL == 0) {
			provokeEndermen();
		}
	}

	/**
	 * Endermen do not have targeting tasks in this version, so it is the endermite that looks for them.
	 */
	@SuppressWarnings("unchecked")
	private void provokeEndermen() {
		for (EntityEnderman enderman : (List<EntityEnderman>) worldObj.getEntitiesWithinAABB(EntityEnderman.class, boundingBox.expand(ENDERMAN_RANGE, ENDERMAN_RANGE_Y, ENDERMAN_RANGE))) {
			if (enderman.getEntityToAttack() == null && enderman.getDistanceSqToEntity(this) < ENDERMAN_RANGE * ENDERMAN_RANGE && enderman.canEntityBeSeen(this)) {
				enderman.setTarget(this);
				enderman.setScreaming(true);
			}
		}
	}

	@Override
	protected boolean isValidLightLevel() {
		return true;
	}

	@Override
	public boolean getCanSpawnHere() {
		if (super.getCanSpawnHere()) {
			EntityPlayer entityplayer = worldObj.getClosestPlayerToEntity(this, 5.0D);
			return entityplayer == null;
		}
		return false;
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.ARTHROPOD;
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}
}
