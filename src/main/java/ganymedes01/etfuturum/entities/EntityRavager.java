package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.LeafBreakingPathNavigator;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.BiPredicate;

/**
 * A beast that illagers ride. It breaks leaves and crops in its way. Who blocks its attack can stun it, after that it roars.
 */
public class EntityRavager extends EntityRaider implements IBlockedByShield, IHeadTurnLimit {

	public static final int ATTACK_TIME = 10;
	public static final int STUN_TIME = 40;
	public static final int ROAR_TIME = 20;

	private static final byte ATTACK_EVENT = 4;
	private static final byte STUN_EVENT = 39;
	private static final byte ROAR_EVENT = 69;

	private static final double SPEED = 0.3D;
	private static final double ATTACK_SPEED = 0.35D;
	private static final double ATTACK_KNOCKBACK = 0.75D;
	private static final double ROAR_RANGE = 4;
	private static final float ROAR_DAMAGE = 6;
	private static final double ROAR_KNOCKBACK = 4;
	private static final double RIDER_HEIGHT = 2.2625D;
	private static final int CROP_INTERVAL = 4;

	private int attackTicks;
	private int stunnedTicks;
	private int roarTicks;

	public EntityRavager(World world) {
		super(world);
		setSize(1.95F, 2.2F);
		stepHeight = 1;
		experienceValue = 20;
		navigator = new LeafBreakingPathNavigator(this, world) {
			@Override
			protected boolean canBreakLeaves() {
				return canGrief();
			}
		};
		tasks.addTask(4, new EntityAIMeleeAttack(this, 1));
		tasks.addTask(5, new EntityAIWander(this, 0.4D));
		tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8));
		addTarget(3, EntityPlayer.class, true);
		addVillagerTargets(4, true);
		addTarget(4, EntityIronGolem.class, true);
	}

	@Override
	public float getMaxHeadTurn() {
		return 45;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(SPEED);
		getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.75D);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(12);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("AttackTick", attackTicks);
		nbt.setInteger("StunTick", stunnedTicks);
		nbt.setInteger("RoarTick", roarTicks);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		attackTicks = nbt.getInteger("AttackTick");
		stunnedTicks = nbt.getInteger("StunTick");
		roarTicks = nbt.getInteger("RoarTick");
	}

	@Override
	public boolean canBeLeader() {
		return false;
	}

	@Override
	public boolean canAttack(EntityLivingBase target) {
		return super.canAttack(target) && !(target instanceof EntityVillager && target.isChild());
	}

	public int getAttackTicks() {
		return attackTicks;
	}

	public int getStunnedTicks() {
		return stunnedTicks;
	}

	public int getRoarTicks() {
		return roarTicks;
	}

	@Override
	public double getMountedYOffset() {
		return RIDER_HEIGHT;
	}

	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || attackTicks > 0 || stunnedTicks > 0 || roarTicks > 0;
	}

	@Override
	public boolean canEntityBeSeen(Entity target) {
		return stunnedTicks <= 0 && roarTicks <= 0 && super.canEntityBeSeen(target);
	}

	private boolean canGrief() {
		return worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (!isEntityAlive()) {
			return;
		}
		if (!worldObj.isRemote) {
			updateSpeed();
			if (canGrief()) {
				breakBlocks();
			}
		}
		if (roarTicks > 0 && --roarTicks == ROAR_TIME / 2 && !worldObj.isRemote) {
			roar();
		}
		if (attackTicks > 0) {
			attackTicks--;
		}
		if (stunnedTicks > 0) {
			stunnedTicks--;
			if (worldObj.isRemote) {
				spawnStunParticles();
			}
			if (stunnedTicks == 0) {
				roarTicks = ROAR_TIME;
				if (!worldObj.isRemote) {
					playSound(getSound("roar"), 1, 1);
				}
			}
		}
	}

	private void updateSpeed() {
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		if (isMovementBlocked()) {
			speed.setBaseValue(0);
			return;
		}
		double maxSpeed = getAttackTarget() == null ? SPEED : ATTACK_SPEED;
		double difference = maxSpeed - speed.getBaseValue();
		speed.setBaseValue(Math.abs(difference) < 1.0E-3D ? maxSpeed : speed.getBaseValue() + difference * 0.1D);
	}

	/**
	 * Leaves that stop it, and crops it walks on.
	 */
	private void breakBlocks() {
		if (isCollidedHorizontally) {
			boolean broken = breakBlocks(boundingBox.expand(0.2D, 0.2D, 0.2D), (block, pos) -> block.isLeaves(worldObj, pos[0], pos[1], pos[2]));
			if (!broken && onGround) {
				jump();
			}
		}
		if (ticksExisted % CROP_INTERVAL == 0) {
			breakBlocks(boundingBox.contract(0.001D, 0.001D, 0.001D), (block, pos) -> block instanceof BlockCrops);
		}
	}

	private boolean breakBlocks(AxisAlignedBB box, BiPredicate<Block, int[]> filter) {
		boolean broken = false;
		int maxX = MathHelper.floor_double(box.maxX);
		int maxY = MathHelper.floor_double(box.maxY);
		int maxZ = MathHelper.floor_double(box.maxZ);
		for (int x = MathHelper.floor_double(box.minX); x <= maxX; x++) {
			for (int y = MathHelper.floor_double(box.minY); y <= maxY; y++) {
				for (int z = MathHelper.floor_double(box.minZ); z <= maxZ; z++) {
					if (filter.test(worldObj.getBlock(x, y, z), new int[]{x, y, z})) {
						broken |= worldObj.func_147480_a/*breakBlock*/(x, y, z, true);
					}
				}
			}
		}
		return broken;
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		attackTicks = ATTACK_TIME;
		worldObj.setEntityState(this, ATTACK_EVENT);
		playSound(getSound("attack"), 1, 1);
		if (!super.attackEntityAsMob(target)) {
			return false;
		}
		if (target instanceof EntityPlayer player && player.isBlocking()) {
			onBlocked(player);
		} else if (target instanceof EntityLivingBase living) {
			double strength = ATTACK_KNOCKBACK * (1 - living.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue());
			float yaw = rotationYaw * (float) Math.PI / 180F;
			target.addVelocity(-MathHelper.sin(yaw) * strength, 0.1D, MathHelper.cos(yaw) * strength);
			target.velocityChanged = true;
		}
		return true;
	}

	/**
	 * Swords can also block.
	 */
	@Override
	public void onBlocked(EntityPlayer player) {
		if (roarTicks > 0) {
			return;
		}
		if (rand.nextBoolean()) {
			stun();
			player.applyEntityCollision(this);
			player.velocityChanged = true;
		} else {
			throwBack(player);
		}
	}

	public void stun() {
		stunnedTicks = STUN_TIME;
		playSound(getSound("stunned"), 1, 1);
		worldObj.setEntityState(this, STUN_EVENT);
	}

	@SuppressWarnings("unchecked")
	private void roar() {
		for (EntityLivingBase target : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(ROAR_RANGE, ROAR_RANGE, ROAR_RANGE))) {
			if (target instanceof EntityRavager || !target.isEntityAlive() || target instanceof EntityArmourStand && !canGrief()) {
				continue;
			}
			if (!(target instanceof EntityIllager)) {
				target.attackEntityFrom(DamageSource.causeMobDamage(this), ROAR_DAMAGE);
			}
			throwBack(target);
		}
		worldObj.setEntityState(this, ROAR_EVENT);
		VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
	}

	private void throwBack(Entity target) {
		double x = target.posX - posX;
		double z = target.posZ - posZ;
		double distanceSq = Math.max(x * x + z * z, 0.001D);
		target.addVelocity(x / distanceSq * ROAR_KNOCKBACK, 0.2D, z / distanceSq * ROAR_KNOCKBACK);
		target.velocityChanged = true;
	}

	@Override
	public void handleHealthUpdate(byte id) {
		switch (id) {
			case ATTACK_EVENT -> attackTicks = ATTACK_TIME;
			case STUN_EVENT -> stunnedTicks = STUN_TIME;
			case ROAR_EVENT -> {
				for (int i = 0; i < 40; i++) {
					worldObj.spawnParticle("explode", posX, posY + height / 2, posZ, rand.nextGaussian() * 0.2D, rand.nextGaussian() * 0.2D, rand.nextGaussian() * 0.2D);
				}
			}
			default -> super.handleHealthUpdate(id);
		}
	}

	private void spawnStunParticles() {
		if (rand.nextInt(6) == 0) {
			float yaw = renderYawOffset * (float) Math.PI / 180F;
			double x = posX - width * MathHelper.sin(yaw) + rand.nextDouble() * 0.6D - 0.3D;
			double z = posZ + width * MathHelper.cos(yaw) + rand.nextDouble() * 0.6D - 0.3D;
			worldObj.spawnParticle("mobSpell", x, posY + height - 0.3D, z, 0.498D, 0.514D, 0.573D);
		}
	}

	@Override
	protected Item getDropItem() {
		return Items.saddle;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		dropItem(Items.saddle, 1);
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.ravager." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound("ambient");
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
