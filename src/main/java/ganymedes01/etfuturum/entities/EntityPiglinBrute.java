package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Guards the place where it was created, and attacks all players. Gold means nothing to it.
 */
public class EntityPiglinBrute extends EntityAbstractPiglin {

	/** Golden axes have more attack damage in newer versions. */
	private static final AttributeModifier AXE_DAMAGE = new AttributeModifier("Piglin brute axe damage", 3, 0).setSaved(false);

	private static final int HOME_DISTANCE = 5;
	private static final int TARGET_INTERVAL = 5;
	private static final int PICKUP_INTERVAL = 20;
	private static final float ANGRY_SOUND_CHANCE = 0.0125F;

	private EntityLivingBase nemesis;
	private EntityPlayer player;
	private boolean ignoresLoot;

	public EntityPiglinBrute(World world) {
		super(world);
		setSize(0.6F, 1.95F);
		experienceValue = 20;
		setCanPickUpLoot(true);
		tasks.addTask(3, new EntityAIMeleeAttack(this, 1));
		tasks.addTask(7, new EntityAIMoveTowardsRestriction(this, IDLE_SPEED));
		tasks.addTask(8, new EntityAIWander(this, IDLE_SPEED));
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityAbstractPiglin.class, 8));
		tasks.addTask(10, new EntityAILookIdle(this));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(50);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7);
	}

	@Override
	public boolean canHunt() {
		return false;
	}

	@Override
	public ArmPose getArmPose() {
		return isAggressive() && isMeleeWeapon(getHeldItem()) ? ArmPose.ATTACKING_WITH_MELEE_WEAPON : ArmPose.DEFAULT;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (hasHome()) {
			ChunkCoordinates home = getHomePosition();
			nbt.setIntArray("Home", new int[]{home.posX, home.posY, home.posZ});
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (!nbt.hasKey("CanPickUpLoot")) {
			setCanPickUpLoot(true);
		}
		int[] home = nbt.getIntArray("Home");
		if (home.length == 3) {
			setHomeArea(home[0], home[1], home[2], HOME_DISTANCE);
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		setHomeArea(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ), HOME_DISTANCE);
		addRandomArmor();
		enchantEquipment();
		return data;
	}

	@Override
	protected void addRandomArmor() {
		setCurrentItemOrArmor(0, new ItemStack(Items.golden_axe));
	}

	/* Fighting */

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (getHeldItem() == null || getHeldItem().getItem() != Items.golden_axe) {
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
	protected void onHurtBy(EntityLivingBase attacker) {
		if (!(attacker instanceof EntityAbstractPiglin)) {
			retaliate(attacker);
		}
	}

	private EntityLivingBase findTarget() {
		if (getAngryAt() != null) {
			return getAngryAt();
		} else if (player != null && isAttackable(player)) {
			return player;
		}
		return nemesis != null && isAttackable(nemesis) ? nemesis : null;
	}

	@Override
	protected void updateAITasks() {
		if (isTimeToLookAround()) {
			nemesis = null;
			player = null;
			for (EntityLivingBase other : getVisibleEntities()) {
				if (!(other instanceof EntityPlayer seen)) {
					nemesis = getNearer(nemesis, other);
				} else if (isAttackable(seen)) {
					player = (EntityPlayer) getNearer(player, seen);
				}
			}
		}
		if ((ticksExisted + getEntityId()) % TARGET_INTERVAL == 0) {
			EntityLivingBase target = findTarget();
			if (target != getAttackTarget()) {
				setAttackTarget(target);
			}
		}
		boolean isFighting = getAttackTarget() != null;
		if (isFighting && (!isAggressive() || rand.nextFloat() < ANGRY_SOUND_CHANCE)) {
			playSound(getSound("angry"));
		}
		setAggressive(isFighting);
		super.updateAITasks();
	}

	/* Items */

	@Override
	public boolean canPickUpLoot() {
		return !ignoresLoot && super.canPickUpLoot();
	}

	@Override
	public void onLivingUpdate() {
		ignoresLoot = true;
		super.onLivingUpdate();
		ignoresLoot = false;
		if (!worldObj.isRemote && isEntityAlive() && getHeldItem() == null && (ticksExisted + getEntityId()) % PICKUP_INTERVAL == 0 && canPickUpLoot()
				&& worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			pickUpAxe();
		}
	}

	/**
	 * It does not want anything else.
	 */
	@SuppressWarnings("unchecked")
	private void pickUpAxe() {
		for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(1, 0, 1))) {
			if (item.isEntityAlive() && item.delayBeforeCanPickup <= 0 && item.getEntityItem() != null && item.getEntityItem().getItem() == Items.golden_axe) {
				onItemPickup(item, 1);
				setCurrentItemOrArmor(0, item.getEntityItem());
				equipmentDropChances[0] = 2;
				func_110163_bv/*enablePersistence*/();
				item.setDead();
				return;
			}
		}
	}

	/* Sounds */

	@Override
	protected String getSound(String sound) {
		return Reference.MCAssetVer + ":entity.piglin_brute." + sound;
	}

	@Override
	protected String getLivingSound() {
		return getAttackTarget() == null ? getSound("ambient") : null;
	}
}
