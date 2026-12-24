package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.util.ArrayList;

/**
 * A skeleton whose arrows give an effect.
 */
public abstract class EntityTippedArrowSkeleton extends EntitySkeleton {

	private static final int SHOT_TASK_PRIORITY = 4;
	private static final float SHOT_RANGE = 15;

	protected EntityTippedArrowSkeleton(World world) {
		super(world);
	}

	protected abstract PotionEffect createArrowEffect();

	/**
	 * @return The damage value of the tipped arrows that it drops
	 */
	protected abstract int getDroppedArrowType();

	/**
	 * @return The ticks between two shots, or 0 to shoot like other skeletons
	 */
	protected int getShotInterval() {
		return 0;
	}

	@Override
	public void setCombatTask() {
		removeShotTasks();
		super.setCombatTask();
		if (getShotInterval() > 0 && removeShotTasks()) {
			tasks.addTask(SHOT_TASK_PRIORITY, new EntityAIArrowAttack(this, 1, getShotInterval(), getShotInterval(), SHOT_RANGE));
		}
	}

	private boolean removeShotTasks() {
		boolean removed = false;
		for (Object entry : new ArrayList<Object>(tasks.taskEntries)) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAIArrowAttack task) {
				tasks.removeTask(task);
				removed = true;
			}
		}
		return removed;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		if (getSkeletonType() != 0) { //In the Nether the super class makes wither skeletons
			setSkeletonType(0);
			getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(SharedMonsterAttributes.attackDamage.getDefaultValue());
			addRandomArmor();
			enchantEquipment();
		}
		setCombatTask();
		return data;
	}

	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
		int difficulty = worldObj.difficultySetting.getDifficultyId();
		float inaccuracy = 14 - difficulty * 4;
		EntityArrow arrow;
		if (ModItems.TIPPED_ARROW.isEnabled()) {
			EntityTippedArrow tippedArrow = new EntityTippedArrow(worldObj, this, target, 1.6F, inaccuracy);
			tippedArrow.setArrow(createArrow());
			arrow = tippedArrow;
		} else {
			arrow = new EntityArrow(worldObj, this, target, 1.6F, inaccuracy);
		}
		arrow.setDamage(power * 2 + rand.nextGaussian() * 0.25D + difficulty * 0.11F);
		int powerLevel = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, getHeldItem());
		if (powerLevel > 0) {
			arrow.setDamage(arrow.getDamage() + powerLevel * 0.5D + 0.5D);
		}
		int punchLevel = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, getHeldItem());
		if (punchLevel > 0) {
			arrow.setKnockbackStrength(punchLevel);
		}
		if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, getHeldItem()) > 0) {
			arrow.setFire(100);
		}
		playSound("random.bow", 1, 1 / (rand.nextFloat() * 0.4F + 0.8F));
		worldObj.spawnEntityInWorld(arrow);
	}

	private ItemStack createArrow() {
		ItemStack stack = ModItems.TIPPED_ARROW.newItemStack();
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("Potion", createArrowEffect().writeCustomPotionEffectToNBT(new NBTTagCompound()));
		stack.setTagCompound(nbt);
		return stack;
	}

	/**
	 * For the usual arrows it shoots if tipped arrows are not enabled.
	 */
	public void onArrowHit(EntityLivingBase target) {
		target.addPotionEffect(createArrowEffect());
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		super.dropFewItems(hitByPlayer, looting);
		if (hitByPlayer && ModItems.TIPPED_ARROW.isEnabled() && rand.nextInt(2) + rand.nextInt(looting + 1) > 0) {
			entityDropItem(ModItems.TIPPED_ARROW.newItemStack(1, getDroppedArrowType()), 0);
		}
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}
}
