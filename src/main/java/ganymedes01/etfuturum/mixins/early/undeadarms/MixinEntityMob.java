package ganymedes01.etfuturum.mixins.early.undeadarms;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tells the client when a zombie or skeleton is about to attack, which it shows with its arms. It uses the flag that players have for using an item.
 */
@Mixin(EntityMob.class)
public abstract class MixinEntityMob extends EntityCreature {

	@Unique
	private static final int etfuturum$TICKS_UNTIL_ARMS_RISE = 5;
	@Unique
	private static final int etfuturum$TICKS_ARMS_REST = 10;

	@Unique
	private int etfuturum$ticksUntilArmsRise = etfuturum$TICKS_UNTIL_ARMS_RISE;

	protected MixinEntityMob(World world) {
		super(world);
	}

	@Inject(method = "onLivingUpdate", at = @At("HEAD"))
	private void etfuturum$showAnger(CallbackInfo ci) {
		boolean isZombie = (Object) this instanceof EntityZombie;
		if (worldObj.isRemote || !isZombie && !((Object) this instanceof EntitySkeleton)) {
			return;
		}
		boolean isAngry = getAttackTarget() != null;
		if (!isAngry) {
			etfuturum$ticksUntilArmsRise = etfuturum$TICKS_UNTIL_ARMS_RISE;
		} else if (isZombie && etfuturum$ticksUntilArmsRise > 0) {
			etfuturum$ticksUntilArmsRise--;
			isAngry = false;
		}
		if (getFlag(4) != isAngry) {
			setEating(isAngry);
		}
	}

	@Inject(method = "attackEntityAsMob", at = @At("HEAD"))
	private void etfuturum$restArms(Entity target, CallbackInfoReturnable<Boolean> cir) {
		etfuturum$ticksUntilArmsRise = etfuturum$TICKS_ARMS_REST;
	}
}
