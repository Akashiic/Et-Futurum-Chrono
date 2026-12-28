package ganymedes01.etfuturum.mixins.early.slimes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.CubeSpawning;
import ganymedes01.etfuturum.entities.ai.PlayerSearch;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * For slimes and magma cubes, each with its own option. Those of other mods stay as they are.
 */
@Mixin(EntitySlime.class)
public abstract class MixinEntitySlime extends EntityLiving {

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

	protected MixinEntitySlime(World world) {
		super(world);
	}

	@Shadow
	public abstract int getSlimeSize();

	@Shadow
	protected abstract void setSlimeSize(int size);

	@Shadow
	protected abstract String getJumpSound();

	@Shadow
	protected abstract boolean canDamagePlayer();

	@Shadow
	protected abstract int getJumpDelay();

	@Shadow
	protected abstract int getAttackStrength();

	@Unique
	private boolean etfuturum$isModern() {
		Class<?> type = getClass();
		return type == EntitySlime.class && ConfigEntities.enableModernSlimes || type == EntityMagmaCube.class && ConfigEntities.enableModernMagmaCubes;
	}

	/* Size */

	@Inject(method = "setSlimeSize", at = @At("RETURN"))
	private void setSpeed(int size, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2F + 0.1F * size);
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		if (etfuturum$isModern()) {
			int scale = rand.nextInt(3);
			if (scale < 2 && rand.nextFloat() < 0.5F * RegionalDifficulty.getSpecialMultiplier(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ))) {
				scale++;
			}
			setSlimeSize(1 << scale);
		}
		return data;
	}

	@WrapOperation(method = "getCanSpawnHere", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;getCanSpawnHere()Z"))
	private boolean checkRoom(EntitySlime slime, Operation<Boolean> original) {
		return etfuturum$isModern() ? CubeSpawning.canSpawn(slime) : original.call(slime);
	}

	/**
	 * The small ones keep the name and stay in the world if the large one did.
	 */
	@ModifyArg(method = "setDead", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"), require = 0)
	private Entity keepName(Entity small) {
		return etfuturum$inheritName(small);
	}

	@Dynamic("Used by servers with Bukkit")
	@ModifyArg(method = "setDead", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;addEntity(Lnet/minecraft/entity/Entity;Lorg/bukkit/event/entity/CreatureSpawnEvent$SpawnReason;)Z", remap = false), index = 0, require = 0, expect = 0)
	private Entity keepNameWithBukkit(Entity small) {
		return etfuturum$inheritName(small);
	}

	@Unique
	private Entity etfuturum$inheritName(Entity small) {
		if (etfuturum$isModern() && small instanceof EntityLiving living) {
			if (hasCustomNameTag()) {
				living.setCustomNameTag(getCustomNameTag());
				living.setAlwaysRenderNameTag(getAlwaysRenderNameTag());
			}
			if (isNoDespawnRequired()) {
				living.func_110163_bv/*enablePersistence*/();
			}
		}
		return small;
	}

	@Inject(method = "makesSoundOnLand", at = @At("HEAD"), cancellable = true)
	private void alwaysLandLoudly(CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(true);
		}
	}

	/* Movement */

	@Override
	public boolean isAIEnabled() {
		return etfuturum$isModern() || super.isAIEnabled();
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
		//On land it only thinks of moving in every other tick
		boolean isMoving = (isSwimming || ridingEntity == null && ticksExisted % 2 == 0) && (!onGround || etfuturum$jump(isHurried, isSwimming));
		setAIMoveSpeed(isMoving ? (float) getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * (isSwimming ? 1.2F : 1) : 0);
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
		playSound((Class<?>) getClass() == EntityMagmaCube.class ? "mob.magmacube.jump" : getJumpSound(), getSoundVolume(), ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1) * (getSlimeSize() > 1 ? 0.8F : 1.4F));
		return true;
	}

	/**
	 * @return If it goes after something that it can hurt
	 */
	@Unique
	private boolean etfuturum$chooseDirection(boolean isSwimming) {
		EntityLivingBase target = getAttackTarget();
		if (target != null) {
			faceEntity(target, 10, 10);
			rotationPitch = 0;
			etfuturum$direction = rotationYaw;
			return canDamagePlayer();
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

	@Inject(method = "onCollideWithPlayer", at = @At("HEAD"), cancellable = true)
	private void hurtPlayer(EntityPlayer player, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			if (canDamagePlayer()) {
				etfuturum$hurt(player);
			}
			ci.cancel();
		}
	}

	@Override
	public void applyEntityCollision(Entity entity) {
		super.applyEntityCollision(entity);
		if (entity instanceof EntityIronGolem golem && etfuturum$isModern() && canDamagePlayer()) {
			etfuturum$hurt(golem);
		}
	}
}
