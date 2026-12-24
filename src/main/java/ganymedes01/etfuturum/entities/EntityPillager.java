package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.ai.EntityAICrossbowAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIHoldGround;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.items.ItemCrossbow;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.raid.Raids;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

/**
 * Shoots with a crossbow, or fights with its hands if there are none.
 */
public class EntityPillager extends EntityIllager implements ICrossbowUser {

	private static final int CHARGING = NEXT_DATA_ID;

	private static final int MAX_BLOCK_LIGHT = 8;
	private static final int PIERCING_CHANCE = 300;
	private static final int BOTTLE_LEVELS = 5;

	private int chargeTicks;

	public EntityPillager(World world) {
		super(world);
		tasks.addTask(2, new EntityAIHoldGround(this, 10));
		if (ModItems.CROSSBOW.isEnabled()) {
			tasks.addTask(3, new EntityAICrossbowAttack<>(this, 1, 8) {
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
		} else {
			tasks.addTask(3, new EntityAIMeleeAttack(this, 1) {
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
		}
		addIdleTasks(15, 15);
		addTarget(2, EntityPlayer.class, true);
		addVillagerTargets(3, false);
		addTarget(3, EntityIronGolem.class, true);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(24);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(CHARGING, (byte) 0);
	}

	@Override
	public boolean isChargingCrossbow() {
		return dataWatcher.getWatchableObjectByte(CHARGING) != 0;
	}

	@Override
	public void setChargingCrossbow(boolean charging) {
		dataWatcher.updateObject(CHARGING, (byte) (charging ? 1 : 0));
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			chargeTicks = isChargingCrossbow() ? chargeTicks + 1 : 0;
		}
	}

	@Override
	public float getCrossbowCharge(float partialTicks) {
		return getHeldItem() == null ? 0 : Math.min(1, (chargeTicks + partialTicks) / ItemCrossbow.getChargeTicks(getHeldItem()));
	}

	@Override
	public void onCrossbowAttackPerformed() {
		entityAge = 0;
	}

	@Override
	public ArmPose getArmPose() {
		if (isChargingCrossbow()) {
			return ArmPose.CROSSBOW_CHARGE;
		} else if (getHeldItem() != null && getHeldItem().getItem() instanceof ItemCrossbow) {
			return ArmPose.CROSSBOW_HOLD;
		}
		return isAggressive() ? ArmPose.ATTACKING : ArmPose.NEUTRAL;
	}

	@Override
	protected void addEquipment() {
		if (ModItems.CROSSBOW.isEnabled()) {
			setCurrentItemOrArmor(0, ModItems.CROSSBOW.newItemStack());
		}
	}

	@Override
	protected void enchantEquipment() {
		super.enchantEquipment();
		ItemStack crossbow = getHeldItem();
		if (crossbow != null && !crossbow.isItemEnchanted() && ModEnchantments.piercing != null && rand.nextInt(PIERCING_CHANCE) == 0) {
			crossbow.addEnchantment(ModEnchantments.piercing, 1);
		}
	}

	@Override
	public void enchantForRaid(int stage) {
		if (stage > 0 && getHeldItem() != null && ModEnchantments.quickCharge != null && getHeldItem().getItem() instanceof ItemCrossbow) {
			ItemStack crossbow = ModItems.CROSSBOW.newItemStack();
			crossbow.addEnchantment(ModEnchantments.quickCharge, stage);
			setCurrentItemOrArmor(0, crossbow);
		}
	}

	@Override
	public float getFearRange() {
		return 15;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	/**
	 * It doesn't mind the sun.
	 */
	@Override
	protected boolean isValidLightLevel() {
		return worldObj.getSavedLightValue(EnumSkyBlock.Block, MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ)) <= MAX_BLOCK_LIGHT;
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 1;
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (isCaptain() && ModItems.OMINOUS_BOTTLE.isEnabled() && Raids.getRaidOf(this) == null) {
			entityDropItem(ModItems.OMINOUS_BOTTLE.newItemStack(1, rand.nextInt(BOTTLE_LEVELS)), 0);
		}
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.pillager.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.pillager.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.pillager.death";
	}
}
