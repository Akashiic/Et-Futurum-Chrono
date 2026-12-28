package ganymedes01.etfuturum.mixins.early.explosions;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ExplosionRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Servers and other mods change explosions too, so nothing here is required.
 */
@Mixin(Explosion.class)
public class MixinExplosion {

	@Shadow
	public Entity exploder;

	@Shadow
	public float explosionSize;
	@Shadow
	private World worldObj;

	/** Of the entity that is being hurt. */
	@Unique
	private double etfuturum$distance;
	@Unique
	private float etfuturum$exposure;

	/** The second one is of servers with Bukkit. */
	@ModifyExpressionValue(method = "doExplosionA", at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"),
			@At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;")}, require = 0)
	private List<Entity> etfuturum$leaveOut(List<Entity> entities) {
		List<Entity> hit = new ArrayList<>(entities);
		hit.removeIf(entity -> ExplosionRules.isIgnoredBy(entity, (Explosion) (Object) this, worldObj));
		return hit;
	}

	@WrapOperation(method = "doExplosionA", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getDistance(DDD)D"), require = 0)
	private double etfuturum$measureFromFeet(Entity entity, double x, double y, double z, Operation<Double> original) {
		double distance = original.call(entity, x, y + (entity instanceof EntityTNTPrimed ? entity.yOffset : 0), z);
		etfuturum$distance = distance / explosionSize;
		return distance;
	}

	/** So that the ghast or wither that has shot them, or who has sent them back, gets the blame. */
	@ModifyReturnValue(method = "getExplosivePlacedBy", at = @At("RETURN"))
	private EntityLivingBase etfuturum$blameShooter(EntityLivingBase source) {
		return source == null && exploder instanceof EntityFireball fireball ? fireball.shootingEntity : source;
	}

	/** Other TNT is pushed from its bottom, and everything else from its eyes. */
	@WrapOperation(method = "doExplosionA", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getEyeHeight()F"), require = 0)
	private float etfuturum$pushTnt(Entity entity, Operation<Float> original) {
		return entity instanceof EntityTNTPrimed ? -entity.yOffset : original.call(entity);
	}

	@WrapOperation(method = "doExplosionA", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockDensity(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/AxisAlignedBB;)F"), require = 0)
	private float etfuturum$seeThroughPlants(World world, Vec3 center, AxisAlignedBB box, Operation<Float> original) {
		return etfuturum$exposure = ExplosionRules.getExposure(world, center, box);
	}

	@WrapOperation(method = "doExplosionA", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"), require = 0)
	private boolean etfuturum$hurtLess(Entity entity, DamageSource source, float damage, Operation<Boolean> original) {
		return original.call(entity, source, ExplosionRules.getDamage(etfuturum$distance, etfuturum$exposure, explosionSize));
	}

	@WrapOperation(method = "doExplosionA", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentProtection;func_92092_a(Lnet/minecraft/entity/Entity;D)D"), require = 0)
	private double etfuturum$push(Entity entity, double strength, Operation<Double> original) {
		return strength * ExplosionRules.getPush(entity);
	}

	@WrapOperation(method = "doExplosionA", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", remap = false), require = 0)
	private Object etfuturum$pushPlayer(Map<Object, Object> pushes, Object player, Object push, Operation<Object> original) {
		if (player instanceof Entity entity && push instanceof Vec3 vec) {
			double strength = ExplosionRules.getPush(entity);
			push = Vec3.createVectorHelper(vec.xCoord * strength, vec.yCoord * strength, vec.zCoord * strength);
		}
		return original.call(pushes, player, push);
	}
}
