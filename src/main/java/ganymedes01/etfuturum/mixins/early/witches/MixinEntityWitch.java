package ganymedes01.etfuturum.mixins.early.witches;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityWitch.class)
public abstract class MixinEntityWitch extends EntityMob {

	@Unique
	private static final Item[] etfuturum$DROPS = {Items.glowstone_dust, Items.sugar, Items.spider_eye, Items.glass_bottle, Items.gunpowder, Items.stick, Items.stick};
	/** How long it remembers what has hurt it. */
	@Unique
	private static final int etfuturum$BURN_MEMORY = 40;
	@Unique
	private static final double etfuturum$NEAR = 2;
	@Unique
	private static final float etfuturum$NEAR_SPEED = 0.45F;

	@Unique
	private int etfuturum$burnedUntil;

	protected MixinEntityWitch(World world) {
		super(world);
	}

	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityWitch;isBurning()Z"))
	private boolean rememberFire(boolean isBurning) {
		return isBurning || ticksExisted < etfuturum$burnedUntil && ModernMobs.isKnown(this);
	}

	@Inject(method = "applyPotionDamageCalculations", at = @At("HEAD"))
	private void noticeFire(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
		if (source.isFireDamage()) {
			etfuturum$burnedUntil = ticksExisted + etfuturum$BURN_MEMORY;
		}
	}

	/**
	 * They resist the sonic booms of wardens as much as magic.
	 */
	@ModifyExpressionValue(method = "applyPotionDamageCalculations", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;isMagicDamage()Z"))
	private boolean resistSonicBooms(boolean isMagic, DamageSource source) {
		return isMagic || source.getDamageType().equals("sonic_boom") && ModernMobs.isKnown(this);
	}

	/**
	 * It asks twice for swiftness, once is enough with this chance.
	 */
	@ModifyConstant(method = "onLivingUpdate", constant = @Constant(floatValue = 0.25F, ordinal = 0))
	private float hurryMore(float chance) {
		return ModernMobs.isKnown(this) ? 0.5F : chance;
	}

	@ModifyConstant(method = "onLivingUpdate", constant = @Constant(floatValue = 0.25F, ordinal = 1))
	private float hurryOnce(float chance) {
		return ModernMobs.isKnown(this) ? 0 : chance;
	}

	@WrapOperation(method = "attackEntityWithRangedAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityPotion;setThrowableHeading(DDDFF)V"))
	private void throwGently(EntityPotion potion, double x, double y, double z, float speed, float inaccuracy, Operation<Void> original) {
		boolean isNear = x * x + z * z <= etfuturum$NEAR * etfuturum$NEAR && ModernMobs.isKnown(this);
		original.call(potion, x, y, z, isNear ? etfuturum$NEAR_SPEED : speed, inaccuracy);
	}

	/**
	 * They always drop redstone, apart from the other things.
	 */
	@Inject(method = "dropFewItems", at = @At("HEAD"), cancellable = true)
	private void dropModernItems(boolean hitByPlayer, int looting, CallbackInfo ci) {
		if (!ModernMobs.isKnown(this)) {
			return;
		}
		int rolls = 1 + rand.nextInt(3);
		for (int i = 0; i < rolls; i++) {
			int count = rand.nextInt(3) + rand.nextInt(looting + 1);
			Item item = etfuturum$DROPS[rand.nextInt(etfuturum$DROPS.length)];
			if (count > 0) {
				dropItem(item, count);
			}
		}
		dropItem(Items.redstone, 4 + rand.nextInt(5) + rand.nextInt(looting + 1));
		ci.cancel();
	}
}
