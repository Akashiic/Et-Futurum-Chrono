package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.TargetPredicate;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.List;

/**
 * Flies in circles above players and swoops down on them. {@link ganymedes01.etfuturum.world.PhantomSpawner} spawns them for those who
 * have not slept for some days.
 */
public class EntityPhantom extends EntityFlying implements IMob {

	/** In radians per tick. */
	public static final float FLAP_SPEED = (float) Math.toRadians(7.448451F);

	private static final int SIZE = 16;
	private static final int MAX_SIZE = 64;
	private static final int BASE_DAMAGE = 2;
	/** Added to its size, but only once the size has been changed: phantoms of the normal size are weak */
	private static final int RESIZED_DAMAGE = 6;
	private static final float WIDTH = 0.9F;
	private static final float HEIGHT = 0.5F;
	private static final float GROWTH_PER_SIZE = 0.15F;
	private static final double SEARCH_RANGE = 64;
	private static final double SEARCH_WIDTH = 16;
	private static final int SEARCH_INTERVAL = 60;
	private static final double CAT_RANGE = 16;
	private static final int CAT_INTERVAL = 20;
	private static final TargetPredicate SEARCH = new TargetPredicate().setBaseMaxDistance(SEARCH_RANGE);

	private final PhantomMoveHelper flight;
	/** Where it flies to now. */
	private Vec3 destination;
	/** The middle of the circles. */
	private BlockPos anchor;
	private boolean swooping;
	private int shownSize;

	public EntityPhantom(World world) {
		super(world);
		experienceValue = 5;
		moveHelper = flight = new PhantomMoveHelper();
		lookHelper = new PhantomLookHelper();
		destination = Vec3.createVectorHelper(0, 0, 0);
		tasks.addTask(1, new StrategyTask());
		tasks.addTask(2, new SwoopTask());
		tasks.addTask(3, new CircleTask());
		targetTasks.addTask(1, new TargetTask());
		updateSize();
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(BASE_DAMAGE);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(SIZE, 0);
	}

	public int getPhantomSize() {
		return dataWatcher.getWatchableObjectInt(SIZE);
	}

	public void setPhantomSize(int size) {
		int oldSize = getPhantomSize();
		dataWatcher.updateObject(SIZE, MathHelper.clamp_int(size, 0, MAX_SIZE));
		if (getPhantomSize() != oldSize) {
			getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(RESIZED_DAMAGE + getPhantomSize());
		}
		updateSize();
	}

	/**
	 * @return How large it is compared with a normal one
	 */
	public float getSizeFactor() {
		return 1 + GROWTH_PER_SIZE * getPhantomSize();
	}

	private void updateSize() {
		shownSize = getPhantomSize();
		setSize(WIDTH * getSizeFactor(), HEIGHT * getSizeFactor());
		setPosition(posX, posY, posZ);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Size", getPhantomSize());
		if (anchor != null) {
			nbt.setInteger("AX", anchor.getX());
			nbt.setInteger("AY", anchor.getY());
			nbt.setInteger("AZ", anchor.getZ());
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setPhantomSize(nbt.getInteger("Size"));
		anchor = nbt.hasKey("AX") ? new BlockPos(nbt.getInteger("AX"), nbt.getInteger("AY"), nbt.getInteger("AZ")) : null;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		anchor = new BlockPos(this).up(5);
		setPhantomSize(0);
		return super.onSpawnWithEgg(data);
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.UNDEAD;
	}

	@Override
	public float getEyeHeight() {
		return height * 0.35F;
	}

	@Override
	public boolean isInRangeToRenderDist(double distance) {
		return true;
	}

	/**
	 * The body always points to where it flies.
	 */
	@Override
	protected float func_110146_f(float yaw, float distance) {
		rotationYawHead = renderYawOffset;
		renderYawOffset = rotationYaw;
		return distance;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			if (shownSize != getPhantomSize()) {
				updateSize();
			}
			if (isEntityAlive()) {
				flap();
			}
		} else if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
			setDead();
		}
	}

	/**
	 * @return The angle of the wings, it is different for each phantom
	 */
	public float getFlapAngle(float age) {
		return (getEntityId() * 3 + age) * FLAP_SPEED;
	}

	private void flap() {
		float height = MathHelper.cos(getFlapAngle(ticksExisted) + (float) Math.PI);
		float nextHeight = MathHelper.cos(getFlapAngle(ticksExisted + 1) + (float) Math.PI);
		if (height > 0 && nextHeight <= 0) {
			worldObj.playSound(posX, posY, posZ, getSound("flap"), 0.95F + rand.nextFloat() * 0.05F, 0.95F + rand.nextFloat() * 0.05F, false);
		}
		double span = width * 1.48D;
		double x = MathHelper.cos((float) Math.toRadians(rotationYaw)) * span;
		double z = MathHelper.sin((float) Math.toRadians(rotationYaw)) * span;
		double y = (0.3D + height * 0.45D) * this.height * 2.5D;
		worldObj.spawnParticle("townaura", posX + x, posY + y, posZ + z, 0, 0, 0);
		worldObj.spawnParticle("townaura", posX - x, posY + y, posZ - z, 0, 0, 0);
	}

	@Override
	public void onLivingUpdate() {
		if (!worldObj.isRemote && worldObj.isDaytime() && !isWet()) {
			float brightness = getBrightness(1);
			if (brightness > 0.5F && rand.nextFloat() * 30 < (brightness - 0.4F) * 2
					&& worldObj.canBlockSeeTheSky(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
				setFire(8);
			}
		}
		super.onLivingUpdate();
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		boolean hurt = target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
		if (hurt) {
			if (target instanceof EntityLivingBase living) {
				EnchantmentHelper.func_151384_a/*applyThornEnchantments*/(living, this);
			}
			setLastAttacker(target);
		}
		return hurt;
	}

	private static boolean canAttack(EntityPhantom phantom, EntityLivingBase target, TargetPredicate predicate) {
		return predicate.test(phantom, target) && !(target instanceof EntityPlayer player && player.capabilities.disableDamage);
	}

	/* Sounds and drops */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.phantom." + name;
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
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (hitByPlayer) {
			int amount = rand.nextInt(2) + rand.nextInt(looting + 1);
			if (amount > 0) {
				dropItem(ModItems.PHANTOM_MEMBRANE.get(), amount);
			}
		}
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}

	/* Movement */

	/**
	 * It turns to its destination slowly, and is faster the straighter it flies.
	 */
	private class PhantomMoveHelper extends EntityMoveHelper {

		private static final float TURN_SPEED = 4;
		private static final float MIN_SPEED = 0.2F;
		private static final float MAX_SPEED = 1.8F;
		private static final float START_SPEED = 0.1F;

		private float speed = START_SPEED;

		private PhantomMoveHelper() {
			super(EntityPhantom.this);
		}

		private float approach(float value, float target, float step) {
			return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
		}

		@Override
		public void onUpdateMoveHelper() {
			if (isCollidedHorizontally) {
				rotationYaw += 180;
				speed = START_SPEED;
			}
			// The super class has a position too, it is not used here
			double x = destination.xCoord - EntityPhantom.this.posX;
			double y = destination.yCoord - EntityPhantom.this.posY;
			double z = destination.zCoord - EntityPhantom.this.posZ;
			double distance = Math.sqrt(x * x + z * z);
			if (distance <= 1.0E-5D) {
				return;
			}
			double scale = 1 - Math.abs(y * 0.7D) / distance;
			x *= scale;
			z *= scale;
			distance = Math.sqrt(x * x + z * z);
			double fullDistance = Math.sqrt(x * x + y * y + z * z);
			if (fullDistance <= 1.0E-5D) {
				return;
			}

			float turn = MathHelper.wrapAngleTo180_float((float) Math.toDegrees(Math.atan2(z, x)) - 90 - rotationYaw);
			turn = MathHelper.clamp_float(turn, -TURN_SPEED, TURN_SPEED);
			rotationYaw = MathHelper.wrapAngleTo180_float(rotationYaw + turn);
			renderYawOffset = rotationYaw;
			speed = Math.abs(turn) < 3 ? approach(speed, MAX_SPEED, 0.005F * (MAX_SPEED / speed)) : approach(speed, MIN_SPEED, 0.025F);
			rotationPitch = (float) -Math.toDegrees(Math.atan2(-y, distance));

			double yaw = Math.toRadians(rotationYaw + 90);
			motionX += (speed * Math.cos(yaw) * Math.abs(x / fullDistance) - motionX) * 0.2D;
			motionY += (speed * Math.sin(Math.toRadians(rotationPitch)) * Math.abs(y / fullDistance) - motionY) * 0.2D;
			motionZ += (speed * Math.sin(yaw) * Math.abs(z / fullDistance) - motionZ) * 0.2D;
		}
	}

	/**
	 * It looks to where it flies, which the move helper does.
	 */
	private class PhantomLookHelper extends EntityLookHelper {

		private PhantomLookHelper() {
			super(EntityPhantom.this);
		}

		@Override
		public void onUpdateLook() {
		}
	}

	/* Tasks */

	private class TargetTask extends EntityAIBase {

		private int nextSearch = CAT_INTERVAL;

		@Override
		@SuppressWarnings("unchecked")
		public boolean shouldExecute() {
			if (ticksExisted < nextSearch) {
				return false;
			}
			nextSearch = ticksExisted + SEARCH_INTERVAL;
			List<EntityPlayer> players = worldObj.getEntitiesWithinAABB(EntityPlayer.class, boundingBox.expand(SEARCH_WIDTH, SEARCH_RANGE, SEARCH_WIDTH));
			players.sort((a, b) -> Double.compare(b.posY, a.posY));
			for (EntityPlayer player : players) {
				if (canAttack(EntityPhantom.this, player, SEARCH)) {
					setAttackTarget(player);
					return true;
				}
			}
			return false;
		}

		@Override
		public boolean continueExecuting() {
			return hasVisibleTarget();
		}

		@Override
		public void resetTask() {
			setAttackTarget(null);
			nextSearch = ticksExisted + SEARCH_INTERVAL; //Gives the player some time after each swoop
		}
	}

	private boolean hasVisibleTarget() {
		return getAttackTarget() != null && canAttack(this, getAttackTarget(), TargetPredicate.DEFAULT);
	}

	/**
	 * Decides when to swoop down.
	 */
	private class StrategyTask extends EntityAIBase {

		private int timeToSwoop;

		@Override
		public boolean shouldExecute() {
			return hasVisibleTarget();
		}

		@Override
		public void startExecuting() {
			timeToSwoop = 10;
			swooping = false;
			moveAnchorAboveTarget();
		}

		@Override
		public void resetTask() {
			if (anchor != null && worldObj.blockExists(anchor.getX(), 0, anchor.getZ())) {
				int height = worldObj.getPrecipitationHeight(anchor.getX(), anchor.getZ());
				anchor = new BlockPos(anchor.getX(), height + 10 + rand.nextInt(20), anchor.getZ());
			}
		}

		@Override
		public void updateTask() {
			if (!swooping && --timeToSwoop <= 0) {
				swooping = true;
				moveAnchorAboveTarget();
				timeToSwoop = (8 + rand.nextInt(4)) * 20;
				playSound(getSound("swoop"), 10, 0.95F + rand.nextFloat() * 0.1F);
			}
		}

		private void moveAnchorAboveTarget() {
			if (anchor != null && getAttackTarget() != null) {
				anchor = new BlockPos(getAttackTarget()).up(20 + rand.nextInt(20));
				int seaLevel = worldObj.provider.getAverageGroundLevel() - 1;
				if (anchor.getY() < seaLevel) {
					anchor = new BlockPos(anchor.getX(), seaLevel + 1, anchor.getZ());
				}
			}
		}
	}

	private class SwoopTask extends EntityAIBase {

		private boolean scared;
		private int nextCatSearch;

		private SwoopTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() != null && swooping;
		}

		@Override
		public boolean continueExecuting() {
			EntityLivingBase target = getAttackTarget();
			if (!shouldExecute() || !target.isEntityAlive() || target instanceof EntityPlayer player && player.capabilities.disableDamage) {
				return false;
			}
			if (ticksExisted > nextCatSearch) {
				nextCatSearch = ticksExisted + CAT_INTERVAL;
				scared = false;
				for (Object cat : worldObj.getEntitiesWithinAABB(EntityOcelot.class, boundingBox.expand(CAT_RANGE, CAT_RANGE, CAT_RANGE))) {
					if (((EntityOcelot) cat).isEntityAlive() && (cat instanceof EntityCat || ((EntityOcelot) cat).isTamed())) {
						scared = true;
						((EntityOcelot) cat).playSound("mob.cat.hiss", 0.4F, 1);
					}
				}
			}
			return !scared;
		}

		@Override
		public void resetTask() {
			setAttackTarget(null);
			swooping = false;
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getAttackTarget();
			if (target == null) {
				return;
			}
			destination = Vec3.createVectorHelper(target.posX, target.boundingBox.minY + target.height * 0.5D, target.posZ);
			if (boundingBox.expand(0.2D, 0.2D, 0.2D).intersectsWith(target.boundingBox)) {
				swooping = false;
				if (getEntitySenses().canSee(target)) {
					attackEntityAsMob(target);
					playSound(getSound("bite"), 0.3F, rand.nextFloat() * 0.1F + 0.9F);
				}
			} else if (isCollidedHorizontally || hurtTime > 0) {
				swooping = false;
			}
		}
	}

	private class CircleTask extends EntityAIBase {

		private static final double REACHED_DISTANCE = 2;

		private float angle;
		private float radius;
		private float height;
		private float direction;

		private CircleTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() == null || !swooping;
		}

		@Override
		public void startExecuting() {
			radius = 5 + rand.nextFloat() * 10;
			height = chooseHeight();
			direction = rand.nextBoolean() ? 1 : -1;
			chooseNext();
		}

		private float chooseHeight() {
			return -4 + rand.nextFloat() * 9;
		}

		@Override
		public void updateTask() {
			if (rand.nextInt(350) == 0) {
				height = chooseHeight();
			}
			if (rand.nextInt(250) == 0 && ++radius > 15) {
				radius = 5;
				direction = -direction;
			}
			if (rand.nextInt(450) == 0) {
				angle = rand.nextFloat() * 2 * (float) Math.PI;
				chooseNext();
			}
			if (destination.squareDistanceTo(posX, posY, posZ) < REACHED_DISTANCE * REACHED_DISTANCE) {
				chooseNext();
			}
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(posY);
			int z = MathHelper.floor_double(posZ);
			if (destination.yCoord < posY && !worldObj.isAirBlock(x, y - 1, z)) {
				height = Math.max(1, height);
				chooseNext();
			}
			if (destination.yCoord > posY && !worldObj.isAirBlock(x, y + 1, z)) {
				height = Math.min(-1, height);
				chooseNext();
			}
		}

		private void chooseNext() {
			if (anchor == null) {
				anchor = new BlockPos(EntityPhantom.this);
			}
			angle += direction * Math.toRadians(15);
			destination = Vec3.createVectorHelper(anchor.getX() + radius * MathHelper.cos(angle), anchor.getY() - 4 + height, anchor.getZ() + radius * MathHelper.sin(angle));
		}
	}
}
