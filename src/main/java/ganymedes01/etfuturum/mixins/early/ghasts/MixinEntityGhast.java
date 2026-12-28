package ganymedes01.etfuturum.mixins.early.ghasts;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ai.FlightPath;
import ganymedes01.etfuturum.entities.ai.PlayerSearch;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ghasts of other mods stay as they are.
 */
@Mixin(EntityGhast.class)
public abstract class MixinEntityGhast extends EntityFlying {

	@Unique
	private static final double etfuturum$RANGE = 100;
	@Unique
	private static final double etfuturum$HEIGHT_RANGE = 4;
	@Unique
	private static final int etfuturum$SEARCH_INTERVAL = 10;
	@Unique
	private static final int etfuturum$MEMORY = 60;
	@Unique
	private static final float etfuturum$VOLUME = 5;
	@Unique
	private static final double etfuturum$FIREBALL_ACCELERATION = 0.1D;

	@Shadow
	public double waypointX;
	@Shadow
	public double waypointY;
	@Shadow
	public double waypointZ;
	@Shadow
	private Entity targetedEntity;

	@Unique
	private int etfuturum$unseenTime;

	public MixinEntityGhast(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityGhast.class;
	}

	@Inject(method = "updateEntityActionState", at = @At("HEAD"))
	private void loseTarget(CallbackInfo ci) {
		if (targetedEntity == null || !etfuturum$isModern()) {
			return;
		}
		boolean isLost = targetedEntity.worldObj != worldObj || !targetedEntity.isEntityAlive() || targetedEntity instanceof EntityPlayer player && !PlayerSearch.isAttackable(player)
				|| getDistanceSqToEntity(targetedEntity) > etfuturum$RANGE * etfuturum$RANGE;
		if (!isLost && ticksExisted % etfuturum$SEARCH_INTERVAL == 0) {
			etfuturum$unseenTime = canEntityBeSeen(targetedEntity) ? 0 : etfuturum$unseenTime + etfuturum$SEARCH_INTERVAL;
			isLost = etfuturum$unseenTime > etfuturum$MEMORY;
		}
		if (isLost) {
			targetedEntity = null;
		}
	}

	/**
	 * Only notices players at about its own height, but then follows them to any other.
	 */
	@WrapOperation(method = "updateEntityActionState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getClosestVulnerablePlayerToEntity(Lnet/minecraft/entity/Entity;D)Lnet/minecraft/entity/player/EntityPlayer;"))
	private EntityPlayer findTarget(World world, Entity ghast, double range, Operation<EntityPlayer> original) {
		if (!etfuturum$isModern()) {
			return original.call(world, ghast, range);
		}
		if (targetedEntity instanceof EntityPlayer player) {
			return player;
		}
		if (rand.nextInt(etfuturum$SEARCH_INTERVAL) != 0) {
			return null;
		}
		etfuturum$unseenTime = 0;
		return PlayerSearch.findNearest(this, etfuturum$RANGE, player -> Math.abs(player.posY - posY) <= etfuturum$HEIGHT_RANGE && canEntityBeSeen(player));
	}

	@Inject(method = "isCourseTraversable", at = @At("HEAD"), cancellable = true)
	private void checkCourse(CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(FlightPath.isClear(this, waypointX - posX, waypointY - posY, waypointZ - posZ));
		}
	}

	/**
	 * Fireballs get a random spread when they are created, but ghasts aim exactly,
	 * and from where the fireball is, some blocks in front of them.
	 */
	@WrapOperation(method = "updateEntityActionState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
	private boolean aim(World world, Entity entity, Operation<Boolean> original) {
		if (entity instanceof EntityFireball fireball && targetedEntity != null && etfuturum$isModern()) {
			double x = targetedEntity.posX - entity.posX;
			double y = targetedEntity.boundingBox.minY + targetedEntity.height / 2 - entity.posY;
			double z = targetedEntity.posZ - entity.posZ;
			double scale = etfuturum$FIREBALL_ACCELERATION / Math.max(1.0E-4D, Math.sqrt(x * x + y * y + z * z));
			fireball.accelerationX = x * scale;
			fireball.accelerationY = y * scale;
			fireball.accelerationZ = z * scale;
		}
		return original.call(world, entity);
	}

	@Inject(method = "getSoundVolume", at = @At("HEAD"), cancellable = true)
	private void beQuieter(CallbackInfoReturnable<Float> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(etfuturum$VOLUME);
		}
	}
}
