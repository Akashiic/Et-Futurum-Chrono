package ganymedes01.etfuturum.mixins.early.magmacubes;

import ganymedes01.etfuturum.entities.ai.PlayerSearch;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Magma cubes of other mods stay as they are, and so do slimes.
 */
@Mixin(EntityMagmaCube.class)
public abstract class MixinEntityMagmaCube extends EntitySlime {

	/** The old one is 0.6 for each size, for both width and height. */
	@Unique
	private static final float etfuturum$SCALE = 0.52F / 0.6F;
	@Unique
	private static final float etfuturum$LARGEST = 0.52F * 4;
	@Unique
	private static final double etfuturum$RANGE = 16;
	@Unique
	private static final double etfuturum$HEIGHT_RANGE = 4;
	@Unique
	private static final int etfuturum$SEARCH_INTERVAL = 10;
	@Unique
	private static final int etfuturum$MEMORY = 60;
	@Unique
	private static final float etfuturum$MAX_TURN = 90;

	@Unique
	private int etfuturum$unseenTime;
	@Unique
	private int etfuturum$jumpDelay;
	@Unique
	private int etfuturum$directionTime;
	@Unique
	private float etfuturum$direction;

	public MixinEntityMagmaCube(World world) {
		super(world);
	}

	@Shadow
	protected abstract int getJumpDelay();

	@Shadow
	protected abstract int getAttackStrength();

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityMagmaCube.class;
	}

	/* Size */

	@Override
	protected void setSize(float width, float height) {
		if (etfuturum$isModern()) {
			super.setSize(width * etfuturum$SCALE, height * etfuturum$SCALE);
		} else {
			super.setSize(width, height);
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		if (etfuturum$isModern()) {
			int scale = rand.nextInt(3);
			float difficulty = RegionalDifficulty.get(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
			if (scale < 2 && rand.nextFloat() < 0.5F * MathHelper.clamp_float((difficulty - 2) / 2, 0, 1)) {
				scale++;
			}
			setSlimeSize(1 << scale);
		}
		return data;
	}

	/**
	 * There has to be room for the largest ones, since they only get their size after this.
	 */
	@Inject(method = "getCanSpawnHere", at = @At("HEAD"), cancellable = true)
	private void checkRoom(CallbackInfoReturnable<Boolean> cir) {
		if (!etfuturum$isModern()) {
			return;
		}
		double half = etfuturum$LARGEST / 2;
		AxisAlignedBB room = AxisAlignedBB.getBoundingBox(posX - half, boundingBox.minY, posZ - half, posX + half, boundingBox.minY + etfuturum$LARGEST, posZ + half);
		cir.setReturnValue(worldObj.difficultySetting != EnumDifficulty.PEACEFUL && worldObj.checkNoEntityCollision(room) && worldObj.getCollidingBoundingBoxes(this, room).isEmpty()
				&& !worldObj.isAnyLiquid(room));
	}

	/* Movement */

	@Override
	public boolean isAIEnabled() {
		return etfuturum$isModern() || super.isAIEnabled();
	}

	/**
	 * The normal check leaves out so much of the upper and lower end that nothing is left of small ones.
	 */
	@Inject(method = "handleLavaMovement", at = @At("HEAD"), cancellable = true)
	private void checkLava(CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(worldObj.isMaterialInBB(boundingBox.expand(-0.1D, -Math.min(0.4D, height / 3), -0.1D), Material.lava));
		}
	}

	@Override
	protected void updateAITasks() {
		if (!etfuturum$isModern()) {
			super.updateAITasks();
			return;
		}
		entityAge++;
		despawnEntity();
		getEntitySenses().clearSensingCache();
		etfuturum$updateTarget();
		boolean isInLava = handleLavaMovement();
		boolean isSwimming = isInLava || isInWater();
		boolean isHurried = etfuturum$chooseDirection(isSwimming);
		rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(etfuturum$direction - rotationYaw), -etfuturum$MAX_TURN, etfuturum$MAX_TURN);
		rotationYawHead = renderYawOffset = rotationYaw;
		isJumping = false;
		moveStrafing = 0;
		if (isSwimming && rand.nextFloat() < 0.8F) {
			if (isInLava) {
				motionY = 0.22D + getSlimeSize() * 0.05D;
				isAirBorne = true;
			} else {
				isJumping = true;
			}
		}
		boolean isMoving = (isSwimming || ridingEntity == null) && (!onGround || etfuturum$jump(isHurried, isSwimming));
		setAIMoveSpeed(isMoving ? (0.2F + 0.1F * getSlimeSize()) * (isSwimming ? 1.2F : 1) : 0);
	}

	/**
	 * @return True when it leaves the ground
	 */
	@Unique
	private boolean etfuturum$jump(boolean isHurried, boolean isSwimming) {
		if (etfuturum$jumpDelay-- > 0) {
			return false;
		}
		etfuturum$jumpDelay = getJumpDelay() / (isHurried ? 3 : 1);
		if (!isSwimming) {
			isJumping = true;
		}
		playSound("mob.magmacube.jump", getSoundVolume(), ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1) * (getSlimeSize() > 1 ? 0.8F : 1.4F));
		return true;
	}

	/**
	 * @return If it goes after something
	 */
	@Unique
	private boolean etfuturum$chooseDirection(boolean isSwimming) {
		EntityLivingBase target = getAttackTarget();
		if (target != null) {
			faceEntity(target, 10, 10);
			rotationPitch = 0;
			etfuturum$direction = rotationYaw;
			return true;
		}
		if ((onGround || isSwimming) && --etfuturum$directionTime <= 0) {
			etfuturum$directionTime = 40 + rand.nextInt(60);
			etfuturum$direction = rand.nextInt(360);
		}
		return false;
	}

	/* Fighting */

	@Unique
	@SuppressWarnings("unchecked")
	private void etfuturum$updateTarget() {
		EntityLivingBase target = getAttackTarget();
		if (target != null) {
			etfuturum$unseenTime = getEntitySenses().canSee(target) ? 0 : etfuturum$unseenTime + 1;
			if (target.worldObj != worldObj || !target.isEntityAlive() || target instanceof EntityPlayer player && !PlayerSearch.isAttackable(player)
					|| getDistanceSqToEntity(target) > etfuturum$RANGE * etfuturum$RANGE || etfuturum$unseenTime > etfuturum$MEMORY) {
				setAttackTarget(null);
			}
			return;
		}
		if (rand.nextInt(etfuturum$SEARCH_INTERVAL) != 0) {
			return;
		}
		etfuturum$unseenTime = 0;
		target = PlayerSearch.findNearest(this, etfuturum$RANGE, player -> Math.abs(player.posY - posY) <= etfuturum$HEIGHT_RANGE && getEntitySenses().canSee(player));
		if (target == null) {
			double nearest = etfuturum$RANGE * etfuturum$RANGE;
			for (EntityIronGolem golem : (List<EntityIronGolem>) worldObj.getEntitiesWithinAABB(EntityIronGolem.class, boundingBox.expand(etfuturum$RANGE, etfuturum$HEIGHT_RANGE, etfuturum$RANGE))) {
				double distance = getDistanceSqToEntity(golem);
				if (distance < nearest && golem.isEntityAlive() && getEntitySenses().canSee(golem)) {
					target = golem;
					nearest = distance;
				}
			}
		}
		if (target != null) {
			setAttackTarget(target);
		}
	}

	@Unique
	private void etfuturum$hurt(EntityLivingBase target) {
		if (!worldObj.isRemote && isEntityAlive() && canEntityBeSeen(target) && target.attackEntityFrom(DamageSource.causeMobDamage(this), getAttackStrength())) {
			playSound("mob.slime.attack", 1, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1);
		}
	}

	@Override
	public void onCollideWithPlayer(EntityPlayer player) {
		if (etfuturum$isModern()) {
			etfuturum$hurt(player);
		} else {
			super.onCollideWithPlayer(player);
		}
	}

	@Override
	public void applyEntityCollision(Entity entity) {
		super.applyEntityCollision(entity);
		if (entity instanceof EntityIronGolem golem && etfuturum$isModern()) {
			etfuturum$hurt(golem);
		}
	}
}
