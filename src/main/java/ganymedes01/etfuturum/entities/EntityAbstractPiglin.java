package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIOpenCustomDoor;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.List;

/**
 * What piglins and piglin brutes have in common: their anger, which they share, and that they turn into zombie pigmen outside of the Nether.
 */
public abstract class EntityAbstractPiglin extends EntityMob implements IHoglinHunter {

	private static final int FLAGS = 16;
	protected static final int NEXT_DATA_ID = 17;

	private static final int IMMUNE = 1;
	private static final int AGGRESSIVE = 2;
	protected static final int CHARGING = 4;
	protected static final int DANCING = 8;

	protected static final double IDLE_SPEED = 0.6D;
	protected static final int SENSE_RANGE = 16;
	protected static final int SENSE_INTERVAL = 20;
	private static final int MAX_IDLE_AGE = 100;
	private static final int ANGER_TIME = 600;
	private static final int CONVERSION_TIME = 300;
	private static final int NAUSEA_TIME = 200;

	public enum ArmPose {
		DEFAULT, ATTACKING_WITH_MELEE_WEAPON, CROSSBOW_HOLD, CROSSBOW_CHARGE, ADMIRING_ITEM, DANCING
	}

	private int timeInOverworld;
	private EntityLivingBase angryAt;
	private int angerTime;

	protected EntityAbstractPiglin(World world) {
		super(world);
		getNavigator().setBreakDoors(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(6, new EntityAIOpenDoor(this, true));
		tasks.addTask(6, new EntityAIOpenCustomDoor(this, true));
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
	}

	protected final boolean getPiglinFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	protected final void setPiglinFlag(int flag, boolean value) {
		int flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public abstract ArmPose getArmPose();

	public abstract boolean canHunt();

	/**
	 * @param sound Without the name of the mob
	 */
	protected abstract String getSound(String sound);

	@Override
	public boolean isAdult() {
		return !isChild();
	}

	public boolean isAggressive() {
		return getPiglinFlag(AGGRESSIVE);
	}

	protected void setAggressive(boolean aggressive) {
		setPiglinFlag(AGGRESSIVE, aggressive);
	}

	public boolean isImmuneToZombification() {
		return getPiglinFlag(IMMUNE);
	}

	public void setImmuneToZombification(boolean immune) {
		setPiglinFlag(IMMUNE, immune);
	}

	/**
	 * @return If it turns into a zombie pigman, which happens everywhere but in the Nether
	 */
	public boolean isConverting() {
		return !worldObj.provider.isHellWorld && !isImmuneToZombification();
	}

	protected static boolean isMeleeWeapon(ItemStack stack) {
		Item item = stack == null ? null : stack.getItem();
		return item instanceof ItemSword || item instanceof ItemAxe || item instanceof ItemTool || item instanceof ItemHoe;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("IsImmuneToZombification", isImmuneToZombification());
		nbt.setInteger("TimeInOverworld", timeInOverworld);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setImmuneToZombification(nbt.getBoolean("IsImmuneToZombification"));
		timeInOverworld = nbt.getInteger("TimeInOverworld");
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.78F : 1.79F;
	}

	@Override
	public double getYOffset() {
		return super.getYOffset() - (isChild() ? 0.1D : 0.5D);
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	/* Anger */

	protected EntityLivingBase getAngryAt() {
		return angryAt;
	}

	protected void calmDown() {
		angryAt = null;
	}

	/**
	 * @return If it is allowed to fight with it, no matter if it sees it
	 */
	protected boolean isAttackable(EntityLivingBase target) {
		return target != this && target.worldObj == worldObj && IHoglin.isAttackable(target) && !(target instanceof EntityPlayer && worldObj.difficultySetting == EnumDifficulty.PEACEFUL);
	}

	/**
	 * Sneaking and invisible players are harder to see.
	 */
	protected boolean seesPlayer(EntityPlayer player) {
		double range = SENSE_RANGE;
		if (player.isSneaking()) {
			range *= 0.8D;
		}
		if (player.isInvisible()) {
			range *= 0.7D * Math.max(player.getArmorVisibility(), 0.1D);
		}
		return getDistanceSqToEntity(player) < range * range && getEntitySenses().canSee(player);
	}

	public void setAngryAt(EntityLivingBase target) {
		if (isAttackable(target)) {
			angryAt = target;
			angerTime = ANGER_TIME;
		}
	}

	protected void retaliate(EntityLivingBase attacker) {
		if (isAttackable(attacker) && !IHoglin.isMuchFurtherThanTarget(this, attacker)) {
			setAngryAt(attacker);
			callOthers(attacker);
		}
	}

	/**
	 * Makes all the adults around angry at it too, except at hoglins if they don't hunt.
	 */
	protected void callOthers(EntityLivingBase target) {
		for (EntityAbstractPiglin piglin : getNearbyAdults()) {
			if (target instanceof EntityHoglin hoglin && !(piglin.canHunt() && hoglin.canBeHunted())) {
				continue;
			}
			EntityLivingBase current = piglin.angryAt;
			if (current == null || !current.isEntityAlive() || piglin.getDistanceSqToEntity(target) < piglin.getDistanceSqToEntity(current)) {
				piglin.setAngryAt(target);
			}
		}
	}

	@SuppressWarnings("unchecked")
	protected List<EntityAbstractPiglin> getNearbyAdults() {
		return worldObj.selectEntitiesWithinAABB(EntityAbstractPiglin.class, boundingBox.expand(SENSE_RANGE, SENSE_RANGE, SENSE_RANGE),
				other -> other != this && other.isEntityAlive() && ((EntityAbstractPiglin) other).isAdult());
	}

	protected static boolean isNemesis(Entity entity) {
		return entity instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() == 1 || entity instanceof EntityWither;
	}

	@SuppressWarnings("unchecked")
	protected List<EntityLivingBase> getVisibleEntities() {
		return worldObj.selectEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(SENSE_RANGE, SENSE_RANGE, SENSE_RANGE),
				other -> other != this && other.isEntityAlive() && (other instanceof EntityPlayer player ? seesPlayer(player) : isInteresting(other) && getEntitySenses().canSee(other)));
	}

	protected boolean isInteresting(Entity other) {
		return isNemesis(other);
	}

	protected EntityLivingBase getNearer(EntityLivingBase first, EntityLivingBase second) {
		return first != null && first.isEntityAlive() && (second == null || getDistanceSqToEntity(first) <= getDistanceSqToEntity(second)) ? first : second;
	}

	/**
	 * It looks around once per second, and not at all if there have been no players near it for a while.
	 */
	protected boolean isTimeToLookAround() {
		return (ticksExisted + getEntityId()) % SENSE_INTERVAL == 0 && getAge() < MAX_IDLE_AGE;
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		swingItem();
		return super.attackEntityAsMob(target);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean hurt = super.attackEntityFrom(source, amount);
		if (hurt && !worldObj.isRemote && isEntityAlive() && source.getEntity() instanceof EntityLivingBase attacker && attacker != this) {
			onHurtBy(attacker);
		}
		return hurt;
	}

	protected abstract void onHurtBy(EntityLivingBase attacker);

	@Override
	protected void updateAITasks() {
		if (angryAt != null && (--angerTime <= 0 || !isAttackable(angryAt))) {
			angryAt = null;
		}
		super.updateAITasks();
		if (!isConverting()) {
			timeInOverworld = 0;
		} else if (isEntityAlive() && ++timeInOverworld > CONVERSION_TIME) {
			convert();
		}
	}

	protected void convert() {
		timeInOverworld = 0;
		EntityPigZombie pigman = new EntityPigZombie(worldObj);
		addPotionEffect(new PotionEffect(Potion.confusion.id, NAUSEA_TIME));
		MobConversion.convert(this, pigman, getSound("converted_to_zombified").substring(Reference.MCAssetVer.length() + 1));
	}

	/* Drops */

	/**
	 * Babies drop their equipment too.
	 */
	@Override
	protected boolean func_146066_aG/*canDropLoot*/() {
		return true;
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
	}

	/* Sounds */

	protected void playSound(String sound) {
		if (sound != null) {
			playSound(sound, getSoundVolume(), getSoundPitch());
		}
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
