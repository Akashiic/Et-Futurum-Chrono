package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIHeadbutt;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

/**
 * What hoglins turn into outside of the Nether. Attacks nearly everything that lives.
 */
public class EntityZoglin extends EntityMob implements IBlockedByShield, IHoglin {

	private static final int BABY = 16;

	private static final double IDLE_SPEED = 0.4D;
	private static final int TARGET_RANGE = 16;
	private static final int TARGET_INTERVAL = 20;

	private int attackAnimationTicks;
	private int targetTime;
	private boolean wasFighting;

	public EntityZoglin(World world) {
		super(world);
		isImmuneToFire = true;
		updateSize();
		tasks.addTask(1, new EntityAIHeadbutt(this));
		tasks.addTask(2, new EntityAIIdleWalk(this, IDLE_SPEED));
		tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(4, new EntityAILookIdle(this));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		IHoglin.applyAttributes(this);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(BABY, (byte) 0);
	}

	@Override
	public boolean isChild() {
		return dataWatcher.getWatchableObjectByte(BABY) != 0;
	}

	public void setChild(boolean isBaby) {
		dataWatcher.updateObject(BABY, (byte) (isBaby ? 1 : 0));
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(isBaby ? BABY_ATTACK_DAMAGE : ATTACK_DAMAGE);
		updateSize();
	}

	private void updateSize() {
		if (isChild()) {
			setSize(BABY_WIDTH, BABY_HEIGHT);
		} else {
			setSize(WIDTH, HEIGHT);
		}
	}

	@Override
	public void func_145781_i/*onDataChange*/(int id) {
		super.func_145781_i/*onDataChange*/(id);
		if (id == BABY && worldObj.isRemote) {
			updateSize();
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("IsBaby", isChild());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setChild(nbt.getBoolean("IsBaby"));
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.UNDEAD;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean allowLeashing() {
		return !getLeashed();
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		if (rand.nextFloat() < BABY_CHANCE) {
			setChild(true);
		}
		return super.onSpawnWithEgg(data);
	}

	/* Fighting */

	@Override
	public int getAttackAnimationTicks() {
		return attackAnimationTicks;
	}

	@Override
	public void handleHealthUpdate(byte id) {
		if (id == ATTACK_EVENT) {
			attackAnimationTicks = ATTACK_ANIMATION_DURATION;
		} else {
			super.handleHealthUpdate(id);
		}
	}

	@Override
	public void onBlocked(EntityPlayer player) {
		if (!isChild()) {
			IHoglin.throwTarget(this, player);
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		attackAnimationTicks = ATTACK_ANIMATION_DURATION;
		worldObj.setEntityState(this, ATTACK_EVENT);
		playSound(getSound("attack"), getSoundVolume(), getSoundPitch());
		return IHoglin.hurtAndThrow(this, target);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean hurt = super.attackEntityFrom(source, amount);
		if (hurt && !worldObj.isRemote && isEntityAlive() && source.getEntity() instanceof EntityLivingBase attacker && attacker != this
				&& IHoglin.isAttackable(attacker) && !IHoglin.isMuchFurtherThanTarget(this, attacker)) {
			setAttackTarget(attacker);
			targetTime = RETALIATION_TIME;
		}
		return hurt;
	}

	@Override
	public void onLivingUpdate() {
		if (attackAnimationTicks > 0) {
			attackAnimationTicks--;
		}
		super.onLivingUpdate();
	}

	@Override
	protected void updateAITasks() {
		EntityLivingBase target = getAttackTarget();
		if (target != null && (!IHoglin.isAttackable(target) || targetTime > 0 && --targetTime == 0)) {
			setAttackTarget(null);
		} else if (target == null && (ticksExisted + getEntityId()) % TARGET_INTERVAL == 0) {
			targetTime = 0;
			setAttackTarget(findTarget());
		}
		super.updateAITasks();
		boolean isFighting = getAttackTarget() != null;
		if (isFighting && !wasFighting) {
			playSound(getSound("angry"), getSoundVolume(), getSoundPitch());
		}
		wasFighting = isFighting;
	}

	@SuppressWarnings("unchecked")
	private EntityLivingBase findTarget() {
		List<EntityLivingBase> entities = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(TARGET_RANGE, TARGET_RANGE, TARGET_RANGE));
		EntityLivingBase nearest = null;
		double nearestDistance = TARGET_RANGE * TARGET_RANGE;
		for (EntityLivingBase other : entities) {
			double distance = getDistanceSqToEntity(other);
			if (distance < nearestDistance && !(other instanceof EntityZoglin) && !(other instanceof EntityCreeper) && canAttackClass(other.getClass()) && IHoglin.isAttackable(other) && canEntityBeSeen(other)) {
				nearest = other;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	/* Drops */

	@Override
	protected Item getDropItem() {
		return Items.rotten_flesh;
	}

	/**
	 * Babies drop it as well.
	 */
	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		dropItem(getDropItem(), 1 + rand.nextInt(3) + rand.nextInt(looting + 1));
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.zoglin." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound(getAttackTarget() == null ? "ambient" : "angry");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}
}
