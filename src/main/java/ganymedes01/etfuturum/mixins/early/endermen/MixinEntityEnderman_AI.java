package ganymedes01.etfuturum.mixins.early.endermen;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.IModernEnderman;
import ganymedes01.etfuturum.entities.ai.EndermanAnger;
import ganymedes01.etfuturum.entities.ai.EndermanBlocks;
import ganymedes01.etfuturum.entities.ai.EndermanTasks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Replaces the old kind of AI with tasks. Endermen of other mods stay as they are.
 */
@Mixin(EntityEnderman.class)
public abstract class MixinEntityEnderman_AI extends EntityMob implements IModernEnderman {

	@Unique
	private static final AttributeModifier etfuturum$ATTACKING = new AttributeModifier(UUID.fromString("7D2C6E0A-52F4-4C1B-9E0F-0A4B6F0C93E7"), "Modern attacking speed boost", 0.15D, 0).setSaved(false);
	/** How far they look for paths. They teleport to players that are farther away than half of it. */
	@Unique
	private static final AttributeModifier etfuturum$PATH_RANGE = new AttributeModifier(UUID.fromString("C1E1E9D3-9A57-4F0B-8C49-4B0C6C2B7E15"), "Modern path range", 16, 0).setSaved(false);
	@Unique
	private static final int etfuturum$STARE_SOUND_INTERVAL = 400;
	@Unique
	private static final int etfuturum$MIN_ATTACK_TIME = 600;
	@Unique
	private static final int etfuturum$TELEPORT_TRIES = 64;
	@Unique
	private static final float etfuturum$EYE_HEIGHT = 2.55F;
	@Unique
	private static final int etfuturum$TRAIL_POINTS = 16;
	@Unique
	private static final int etfuturum$TRAIL_PARTICLES = 8;

	@Unique
	private EndermanAnger etfuturum$anger;
	@Unique
	private int etfuturum$attackStart;
	@Unique
	private int etfuturum$nextStareSound;

	public MixinEntityEnderman_AI(World world) {
		super(world);
	}

	@Shadow
	private boolean shouldAttackPlayer(EntityPlayer player) {
		throw new AssertionError();
	}

	@Shadow
	protected abstract boolean teleportRandomly();

	@Shadow
	protected abstract boolean teleportToEntity(Entity entity);

	@Shadow
	public abstract void setScreaming(boolean screaming);

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityEnderman.class;
	}

	@Unique
	private EntityEnderman etfuturum$self() {
		return (EntityEnderman) (Object) this;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void addTasks(World world, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			etfuturum$anger = new EndermanAnger(etfuturum$self());
			getEntityAttribute(SharedMonsterAttributes.followRange).applyModifier(etfuturum$PATH_RANGE);
			EndermanTasks.addTo(etfuturum$self());
		}
	}

	@Override
	public boolean isAIEnabled() {
		return etfuturum$isModern() || super.isAIEnabled();
	}

	/* What the tasks need */

	@Override
	public boolean etfuturum$isStaredAtBy(EntityPlayer player) {
		return shouldAttackPlayer(player);
	}

	/**
	 * Players have to look at the eyes instead of the middle.
	 */
	@ModifyConstant(method = "shouldAttackPlayer", constant = @Constant(floatValue = 2))
	private float lookAtEyes(float divisor) {
		return etfuturum$isModern() ? height / etfuturum$EYE_HEIGHT : divisor;
	}

	@Override
	public boolean etfuturum$teleportRandomly() {
		return isEntityAlive() && teleportRandomly();
	}

	@Override
	public boolean etfuturum$teleportTo(Entity target) {
		return teleportToEntity(target);
	}

	@Override
	public void etfuturum$onStaredAt() {
		if (ticksExisted >= etfuturum$nextStareSound) {
			etfuturum$nextStareSound = ticksExisted + etfuturum$STARE_SOUND_INTERVAL;
			worldObj.playSoundEffect(posX, posY + etfuturum$EYE_HEIGHT, posZ, "mob.endermen.stare", 2.5F, 1);
		}
	}

	@Override
	public EndermanAnger etfuturum$getAnger() {
		return etfuturum$anger;
	}

	/* Targets */

	@Override
	public void setAttackTarget(EntityLivingBase newTarget) {
		super.setAttackTarget(newTarget);
		if (worldObj.isRemote || !etfuturum$isModern()) {
			return;
		}
		// events may have changed it
		boolean isAttacking = getAttackTarget() != null;
		etfuturum$attackStart = isAttacking ? ticksExisted : 0;
		setScreaming(isAttacking);
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		boolean isFast = speed.getModifier(etfuturum$ATTACKING.getID()) != null;
		if (isAttacking && !isFast) {
			speed.applyModifier(etfuturum$ATTACKING);
		} else if (!isAttacking && isFast) {
			speed.removeModifier(etfuturum$ATTACKING);
		}
	}

	/**
	 * Other mobs and mods only know the old kind of target.
	 */
	@Override
	public void setTarget(Entity newTarget) {
		if (etfuturum$isModern()) {
			setAttackTarget(newTarget instanceof EntityLivingBase living ? living : null);
		} else {
			super.setTarget(newTarget);
		}
	}

	@Override
	public Entity getEntityToAttack() {
		return etfuturum$isModern() ? getAttackTarget() : super.getEntityToAttack();
	}

	/**
	 * Players are the business of the tasks.
	 */
	@Unique
	private void etfuturum$loseTarget() {
		EntityLivingBase target = getAttackTarget();
		if (target != null && !(target instanceof EntityPlayer) && (target.worldObj != worldObj || getDistanceSqToEntity(target) > EndermanTasks.RANGE * EndermanTasks.RANGE)) {
			setAttackTarget(null);
		}
	}

	/* Ticks */

	@Inject(method = "onLivingUpdate", at = @At("HEAD"), cancellable = true)
	private void update(CallbackInfo ci) {
		if (!etfuturum$isModern()) {
			return;
		}
		ci.cancel();
		isJumping = false;
		if (worldObj.isRemote) {
			for (int i = 0; i < 2; i++) {
				worldObj.spawnParticle("portal", posX + (rand.nextDouble() - 0.5D) * width, posY + rand.nextDouble() * height - 0.25D, posZ + (rand.nextDouble() - 0.5D) * width,
						(rand.nextDouble() - 0.5D) * 2, -rand.nextDouble(), (rand.nextDouble() - 0.5D) * 2);
			}
		} else if (isEntityAlive()) {
			if (isWet()) {
				attackEntityFrom(DamageSource.drown, 1);
			}
			etfuturum$loseTarget();
			etfuturum$anger.update();
			etfuturum$fleeDaylight();
			EndermanBlocks.update(etfuturum$self());
		}
		super.onLivingUpdate();
	}

	@Unique
	private void etfuturum$fleeDaylight() {
		if (!worldObj.isDaytime() || ticksExisted < etfuturum$attackStart + etfuturum$MIN_ATTACK_TIME) {
			return;
		}
		float brightness = getBrightness(1);
		if (brightness > 0.5F && rand.nextFloat() * 30 < (brightness - 0.4F) * 2
				&& worldObj.canBlockSeeTheSky(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
			setAttackTarget(null);
			teleportRandomly();
		}
	}

	/**
	 * Nothing that flies ever hits them. Other damage without an attacker often makes them teleport.
	 */
	@Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
	private void dodge(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (worldObj.isRemote || isEntityInvulnerable() || !etfuturum$isModern()) {
			return;
		}
		if (ridingEntity == null && (source.isProjectile() || source.getSourceOfDamage() instanceof EntityPotion)) {
			for (int i = 0; i < etfuturum$TELEPORT_TRIES && isEntityAlive(); i++) {
				if (teleportRandomly()) {
					break;
				}
			}
			cir.setReturnValue(false);
			return;
		}
		boolean isHurt = super.attackEntityFrom(source, amount);
		if (!(source.getEntity() instanceof EntityLivingBase) && rand.nextInt(10) != 0) {
			etfuturum$teleportRandomly();
		}
		cir.setReturnValue(isHurt);
	}

	/* Teleporting */

	@Inject(method = "teleportTo", at = @At("HEAD"), cancellable = true)
	private void avoidBadGround(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern() && (ridingEntity != null || EndermanBlocks.isBadGround(worldObj, x, y, z))) {
			cir.setReturnValue(false);
		}
	}

	/**
	 * The particles of vanilla are only spawned on the server, where nobody sees them.
	 */
	@Inject(method = "teleportTo", at = @At("RETURN"))
	private void showTrail(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() || !etfuturum$isModern() || !(worldObj instanceof WorldServer world)) {
			return;
		}
		for (int i = 0; i < etfuturum$TRAIL_POINTS; i++) {
			double part = (double) i / (etfuturum$TRAIL_POINTS - 1);
			// the position of the last tick is still the old one
			world.func_147487_a/*spawnParticles*/("portal", prevPosX + (posX - prevPosX) * part, prevPosY + (posY - prevPosY) * part + height / 2, prevPosZ + (posZ - prevPosZ) * part,
					etfuturum$TRAIL_PARTICLES, width / 2, height / 4, width / 2, 0.1D);
		}
	}

	/* Carried blocks */

	@Unique
	private boolean etfuturum$staysForBlock() {
		return ConfigEntities.endermenKeepBlocks && etfuturum$isModern() && EndermanBlocks.isCarrying(etfuturum$self());
	}

	@Override
	protected boolean canDespawn() {
		return !etfuturum$staysForBlock() && super.canDespawn();
	}

	/**
	 * Those that don't despawn must not keep others from spawning.
	 */
	@Override
	public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
		return !(forSpawnCount && etfuturum$staysForBlock()) && super.isCreatureType(type, forSpawnCount);
	}

	@Inject(method = "dropFewItems", at = @At("RETURN"))
	private void dropBlock(boolean hitByPlayer, int looting, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			EndermanBlocks.dropCarried(etfuturum$self());
		}
	}

	@Inject(method = "writeEntityToNBT", at = @At("RETURN"))
	private void writeAnger(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			etfuturum$anger.writeToNBT(nbt);
		}
	}

	@Inject(method = "readEntityFromNBT", at = @At("RETURN"))
	private void readAnger(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			etfuturum$anger.readFromNBT(nbt);
		}
	}

	/**
	 * They like every place equally.
	 */
	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return etfuturum$isModern() && !worldObj.isRemote && ticksExisted > 0 ? 0 : super.getBlockPathWeight(x, y, z);
	}
}
