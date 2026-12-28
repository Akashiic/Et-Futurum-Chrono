package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import ganymedes01.etfuturum.entities.FluidPhysics;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Experience rises in water, flies to the middle of players instead of their eyes and bounces.
 */
@Mixin(EntityXPOrb.class)
public abstract class MixinEntityXPOrb extends Entity {

	@Unique
	private static final double ETFUTURUM$MAX_RISE = 0.06D;
	@Unique
	private static final double ETFUTURUM$EYES = 0.425D;
	@Unique
	private static final double ETFUTURUM$PLAYER_MIDDLE = 0.81D;
	@Unique
	private static final double ETFUTURUM$GRAVITY = 0.03D;

	private MixinEntityXPOrb(World world) {
		super(world);
	}

	/** The gravity is taken back instead of changed, because other mods change it too. */
	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;onUpdate()V", shift = At.Shift.AFTER))
	private void etfuturum$beforeGravity(CallbackInfo ci, @Share("speedBefore") LocalDoubleRef speedBefore) {
		speedBefore.set(motionY);
	}

	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", ordinal = 0), require = 0)
	private void etfuturum$rise(CallbackInfo ci, @Share("speedBefore") LocalDoubleRef speedBefore) {
		if (FluidPhysics.ownsWater() && FluidPhysics.getDepth(this, Material.water) > ETFUTURUM$EYES) {
			motionX *= 0.99D;
			motionZ *= 0.99D;
			motionY = Math.min(speedBefore.get() + 5.0E-4D, ETFUTURUM$MAX_RISE);
		}
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;getEyeHeight()F"), require = 0)
	private float etfuturum$flyToMiddle(EntityPlayer player, Operation<Float> original) {
		return etfuturum$getMiddle(player);
	}

	@Dynamic("With Bukkit, plugins can choose another entity")
	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getEyeHeight()F"), require = 0, expect = 0)
	private float etfuturum$flyToMiddleWithBukkit(Entity target, Operation<Float> original) {
		return target instanceof EntityPlayer ? etfuturum$getMiddle(target) : original.call(target);
	}

	@Unique
	private float etfuturum$getMiddle(Entity player) {
		return (float) (player.boundingBox.minY + ETFUTURUM$PLAYER_MIDDLE - player.posY);
	}

	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityXPOrb;moveEntity(DDD)V"), require = 0)
	private void etfuturum$rememberSpeed(CallbackInfo ci, @Share("speed") LocalDoubleRef speed) {
		speed.set(motionY);
	}

	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void etfuturum$bounce(CallbackInfo ci, @Share("speed") LocalDoubleRef speed) {
		if (onGround && speed.get() < -ETFUTURUM$GRAVITY) {
			motionY = -speed.get() * 0.4D;
		}
	}
}
