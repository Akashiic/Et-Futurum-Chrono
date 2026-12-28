package ganymedes01.etfuturum.mixins.early.dragon;

import ganymedes01.etfuturum.entities.dragon.DragonAccess;
import ganymedes01.etfuturum.entities.dragon.DragonBrain;
import ganymedes01.etfuturum.world.end.fight.EndDragonFight;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EntityDragon.class)
public abstract class MixinEntityDragon extends EntityLiving implements DragonAccess {

	private MixinEntityDragon(World world) {
		super(world);
	}

	@Shadow
	private void updateDragonEnderCrystal() {
	}

	@Shadow
	public EntityDragonPart[] dragonPartArray;

	@Shadow
	public EntityDragonPart dragonPartHead;

	@Unique
	private EntityDragonPart etfuturum$neck;

	@Shadow
	private void attackEntitiesInList(List<Entity> entities) {
	}

	@Shadow
	private boolean destroyBlocksInAABB(AxisAlignedBB box) {
		return false;
	}

	@Shadow
	private void createEnderPortal(int x, int z) {
	}

	@Shadow
	protected abstract boolean func_82195_e(DamageSource source, float amount);

	/** The last one, so that the others keep their numbers. */
	@Inject(method = "<init>", at = @At("RETURN"))
	private void addNeck(World world, CallbackInfo ci) {
		etfuturum$neck = new EntityDragonPart((EntityDragon) (Object) this, "neck", 0, 0);
		dragonPartArray = ArrayUtils.add(dragonPartArray, etfuturum$neck);
	}

	@Override
	public void etfuturum$updateCrystal() {
		updateDragonEnderCrystal();
	}

	@Override
	public EntityDragonPart etfuturum$getNeck() {
		return etfuturum$neck;
	}

	@Override
	public void etfuturum$bite(List<Entity> entities) {
		attackEntitiesInList(entities);
	}

	@Override
	public boolean etfuturum$destroyBlocks(AxisAlignedBB box) {
		return destroyBlocksInAABB(box);
	}

	@Override
	public void etfuturum$hurt(DamageSource source, float amount) {
		func_82195_e(source, amount);
	}

	@Override
	public float etfuturum$getYawVelocity() {
		return randomYawVelocity;
	}

	@Override
	public void etfuturum$setYawVelocity(float velocity) {
		randomYawVelocity = velocity;
	}

	@Override
	public void etfuturum$interpolate() {
		if (newPosRotationIncrements > 0) {
			double x = posX + (newPosX - posX) / newPosRotationIncrements;
			double y = posY + (newPosY - posY) / newPosRotationIncrements;
			double z = posZ + (newPosZ - posZ) / newPosRotationIncrements;
			rotationYaw += (float) (MathHelper.wrapAngleTo180_double(newRotationYaw - rotationYaw) / newPosRotationIncrements);
			rotationPitch += (float) ((newRotationPitch - rotationPitch) / newPosRotationIncrements);
			newPosRotationIncrements--;
			setPosition(x, y, z);
			setRotation(rotationYaw, rotationPitch);
		}
	}

	@Inject(method = "onLivingUpdate", at = @At("HEAD"), cancellable = true)
	private void followPhases(CallbackInfo ci) {
		DragonBrain brain = DragonBrain.get((EntityDragon) (Object) this);
		if (brain != null) {
			brain.tick();
			ci.cancel();
		} else {
			etfuturum$neck.setPosition(dragonPartHead.posX, dragonPartHead.posY, dragonPartHead.posZ);
		}
	}

	@Inject(method = "attackEntityFromPart", at = @At("HEAD"), cancellable = true)
	private void hurtByPhase(EntityDragonPart part, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		DragonBrain brain = DragonBrain.get((EntityDragon) (Object) this);
		if (brain != null) {
			cir.setReturnValue(brain.hurt(part, source, amount));
		}
	}

	/** The podium where it landed becomes the portal. */
	@Inject(method = "createEnderPortal", at = @At("HEAD"), cancellable = true)
	private void createPortalAtPodium(int x, int z, CallbackInfo ci) {
		DragonBrain brain = DragonBrain.get((EntityDragon) (Object) this);
		if (brain != null && (x != brain.getOriginX() || z != brain.getOriginZ())) {
			createEnderPortal(brain.getOriginX(), brain.getOriginZ());
			ci.cancel();
		}
	}

	@Inject(method = "onDeathUpdate", at = @At("HEAD"), cancellable = true)
	private void dieInFight(CallbackInfo ci) {
		if (EndDragonFight.tickDeath((EntityDragon) (Object) this)) {
			ci.cancel();
		}
	}

	@Override
	public void onDeath(DamageSource source) {
		DragonBrain brain = DragonBrain.get((EntityDragon) (Object) this);
		if (brain == null || !brain.survives(source)) {
			if (brain != null && source.getEntity() instanceof EntityPlayer player) {
				//Was some time ago if it had to fly to the ground
				attackingPlayer = player;
				recentlyHit = 100;
			}
			super.onDeath(source);
		}
	}
}
