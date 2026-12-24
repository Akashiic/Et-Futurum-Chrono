package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIBreakCustomDoor;
import ganymedes01.etfuturum.entities.ai.EntityAIHoldGround;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIOpenCustomDoor;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Attacks with an axe. One that is called Johnny attacks everything except for other illagers.
 */
public class EntityVindicator extends EntityIllager {

	private static final String JOHNNY = "Johnny";
	/** How seldom it breaks a door instead of opening it. */
	private static final int DOOR_CHANCE = 3;
	/** Iron axes have more attack damage in newer versions. */
	private static final AttributeModifier AXE_DAMAGE = new AttributeModifier("Vindicator axe damage", 3, 0).setSaved(false);

	private boolean isJohnny;

	public EntityVindicator(World world) {
		super(world);
		tasks.addTask(2, new EntityAIBreakCustomDoor(this) {
			@Override
			public boolean shouldExecute() {
				return isRaiding() && rand.nextInt(DOOR_CHANCE) == 0 && super.shouldExecute();
			}

			@Override
			public boolean continueExecuting() {
				return isRaiding() && super.continueExecuting();
			}
		});
		tasks.addTask(3, new EntityAIOpenCustomDoor(this, false) {
			@Override
			public boolean shouldExecute() {
				return isRaiding() && super.shouldExecute();
			}
		});
		tasks.addTask(4, new EntityAIHoldGround(this, 10));
		tasks.addTask(5, new EntityAIMeleeAttack(this, 1) {
			@Override
			public void startExecuting() {
				super.startExecuting();
				setAggressive(true);
			}

			@Override
			public void resetTask() {
				super.resetTask();
				setAggressive(false);
			}
		});
		addIdleTasks(3, 8);
		addTarget(2, EntityPlayer.class, true);
		addVillagerTargets(3, true);
		addTarget(3, EntityIronGolem.class, true);
		targetTasks.addTask(4, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, true, true, target -> canAttack((EntityLivingBase) target)) {
			@Override
			public boolean shouldExecute() {
				return isJohnny && super.shouldExecute();
			}
		});
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(24);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(12);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
	}

	@Override
	public void setCustomNameTag(String name) {
		super.setCustomNameTag(name);
		if (JOHNNY.equals(name)) {
			isJohnny = true;
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (isJohnny) {
			nbt.setBoolean(JOHNNY, true);
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		isJohnny |= nbt.getBoolean(JOHNNY);
	}

	@Override
	protected void addEquipment() {
		setCurrentItemOrArmor(0, new ItemStack(Items.iron_axe));
	}

	@Override
	public void enchantForRaid(int stage) {
		ItemStack axe = new ItemStack(Items.iron_axe);
		axe.addEnchantment(Enchantment.sharpness, stage == 2 ? 2 : 1);
		setCurrentItemOrArmor(0, axe);
	}

	@Override
	protected void updateAITasks() {
		getNavigator().setBreakDoors(isRaiding());
		super.updateAITasks();
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		swingItem();
		if (getHeldItem() == null || getHeldItem().getItem() != Items.iron_axe) {
			return super.attackEntityAsMob(target);
		}
		IAttributeInstance damage = getEntityAttribute(SharedMonsterAttributes.attackDamage);
		damage.applyModifier(AXE_DAMAGE);
		try {
			return super.attackEntityAsMob(target);
		} finally {
			damage.removeModifier(AXE_DAMAGE);
		}
	}

	@Override
	public ArmPose getArmPose() {
		return isAggressive() ? ArmPose.ATTACKING : isCelebrating() ? ArmPose.CELEBRATING : ArmPose.CROSSED;
	}

	@Override
	public float getFearRange() {
		return 10;
	}

	@Override
	protected Item getDropItem() {
		return Items.emerald;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (hitByPlayer) {
			dropEmeralds(looting);
		}
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.vindicator.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.vindicator.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.vindicator.death";
	}
}
