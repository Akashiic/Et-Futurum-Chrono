package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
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

	private static final int SENSE_RANGE = 12;
	private static final int HOME_DISTANCE = 5;
	private static final int MAX_HOME_DISTANCE = 100;
	private static final int GO_HOME_INTERVAL = 80;
	private static final int HOME_STROLL_INTERVAL = 180;
	private static final int TARGET_INTERVAL = 5;
	private static final int PICKUP_INTERVAL = 20;
	private static final float ANGRY_SOUND_CHANCE = 0.0125F;

	private EntityLivingBase nemesis;
	/** Where it came from. It may leave that place, so this isn't its home area, which leashes use too */
	private ChunkCoordinates post;
	private int nextWayHome;
	private int nextHomeStroll;
	private boolean ignoresLoot;

	public EntityPiglinBrute(World world) {
		super(world);
		setSize(0.6F, 1.95F);
		experienceValue = 20;
		setCanPickUpLoot(true);
		tasks.addTask(3, new EntityAIMeleeAttack(this, 1) {
			@Override
			protected int getCheckInterval() {
				return 5;
			}
		});
		addIdleTasks(7, 9).add(2, this::walkToOtherBrute).add(2, this::walkHome).add(2, this::strollAroundHome);
	}

	private boolean walkToOtherBrute() {
		return walkTo(findNearestVisible(EntityPiglinBrute.class), 2);
	}

	private boolean isNearHome(int distance) {
		return post != null && getDistanceSq(post.posX + 0.5D, post.posY + 0.5D, post.posZ + 0.5D) < distance * distance;
	}

	private boolean walkHome() {
		if (!isNearHome(MAX_HOME_DISTANCE)) {
			return false;
		}
		if (ticksExisted > nextWayHome) {
			nextWayHome = ticksExisted + GO_HOME_INTERVAL;
			walkTo(post.posX + 0.5D, post.posY, post.posZ + 0.5D, 2);
		}
		return true;
	}

	private boolean strollAroundHome() {
		if (!isNearHome(HOME_DISTANCE)) {
			return false;
		}
		if (ticksExisted > nextHomeStroll) {
			nextHomeStroll = ticksExisted + HOME_STROLL_INTERVAL;
			stroll(8, 6);
		}
		return true;
	}

	@Override
	protected boolean canWalkAround() {
		return getAttackTarget() == null;
	}

	@Override
	protected boolean canLookAround() {
		return getAttackTarget() == null;
	}

	@Override
	protected double getSenseRange() {
		return SENSE_RANGE;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(50);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(7);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(SENSE_RANGE);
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
		if (post != null) {
			nbt.setIntArray("Home", new int[]{post.posX, post.posY, post.posZ});
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (!nbt.hasKey("CanPickUpLoot")) {
			setCanPickUpLoot(true);
		}
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(SENSE_RANGE);
		int[] home = nbt.getIntArray("Home");
		if (home.length == 3) {
			post = new ChunkCoordinates(home[0], home[1], home[2]);
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		post = new ChunkCoordinates(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ));
		addRandomArmor();
		return data;
	}

	@Override
	protected void addRandomArmor() {
		setCurrentItemOrArmor(0, new ItemStack(Items.golden_axe));
	}

	/* Fighting */

	@Override
	protected void onHurtBy(EntityLivingBase attacker) {
		if (!(attacker instanceof EntityAbstractPiglin)) {
			retaliate(attacker);
		}
	}

	private EntityLivingBase findTarget() {
		if (getAngerTarget() != null) {
			return getAngerTarget();
		} else if (getNearestPlayer() != null) {
			return getNearestPlayer();
		}
		return nemesis != null && isAttackable(nemesis) ? nemesis : null;
	}

	@Override
	protected void updateAITasks() {
		if (isTimeToLookAround()) {
			nemesis = null;
			nearestPlayer = null;
			for (EntityLivingBase other : getVisibleEntities()) {
				if (!(other instanceof EntityPlayer seen)) {
					nemesis = getNearer(nemesis, other);
				} else if (isAttackable(seen)) {
					nearestPlayer = (EntityPlayer) getNearer(nearestPlayer, seen);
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
		if (!worldObj.isRemote && isEntityAlive() && (ticksExisted + getEntityId()) % PICKUP_INTERVAL == 0 && canPickUpLoot()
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
			if (item.isEntityAlive() && item.delayBeforeCanPickup <= 0 && item.getEntityItem() != null && item.getEntityItem().getItem() == Items.golden_axe && equipIfBetter(item.getEntityItem())) {
				onItemPickup(item, 1);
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
