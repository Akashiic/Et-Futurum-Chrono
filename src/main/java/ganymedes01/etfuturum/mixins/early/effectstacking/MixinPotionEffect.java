package ganymedes01.etfuturum.mixins.early.effectstacking;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.ducks.ILayeredEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A weaker effect that lasts longer waits until the stronger one ends.
 */
@Mixin(value = PotionEffect.class, priority = 1100)
public abstract class MixinPotionEffect implements ILayeredEffect {

	@Unique
	private static final String ETFUTURUM$HIDDEN_TAG = "etfuturum_hidden";
	@Unique
	private static final float ETFUTURUM$ABSORPTION_PER_LEVEL = 4;

	@Shadow
	private int potionID;
	@Shadow
	private int duration;
	@Shadow
	private int amplifier;
	@Shadow
	private boolean isAmbient;

	@Unique
	private PotionEffect etfuturum$hidden;

	@Override
	public PotionEffect etfuturum$getHidden() {
		return etfuturum$hidden;
	}

	@Override
	public void etfuturum$setHidden(PotionEffect effect) {
		etfuturum$hidden = effect;
	}

	@Inject(method = "combine", at = @At("HEAD"), cancellable = true)
	private void etfuturum$keepWeaker(PotionEffect other, CallbackInfo ci) {
		if (other.getPotionID() != potionID) {
			return;
		}
		boolean isLonger = duration < other.getDuration();
		boolean changed = false;
		if (other.getAmplifier() > amplifier) {
			if (!isLonger && duration > other.getDuration()) {
				PotionEffect self = etfuturum$copy();
				((ILayeredEffect) self).etfuturum$setHidden(etfuturum$hidden);
				etfuturum$hidden = self;
			}
			amplifier = other.getAmplifier();
			duration = other.getDuration();
			changed = true;
		} else if (isLonger) {
			if (other.getAmplifier() == amplifier) {
				duration = other.getDuration();
				changed = true;
			} else if (etfuturum$hidden == null) {
				etfuturum$hidden = new PotionEffect(potionID, other.getDuration(), other.getAmplifier(), other.getIsAmbient());
			} else {
				etfuturum$hidden.combine(other);
			}
		}
		if (changed || !other.getIsAmbient()) {
			isAmbient = other.getIsAmbient();
		}
		ci.cancel();
	}

	@Unique
	private PotionEffect etfuturum$copy() {
		return new PotionEffect(potionID, duration, amplifier, isAmbient);
	}

	/**
	 * Absorption is over when its last heart is gone, no matter how much time is left.
	 */
	@Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
	private void etfuturum$endAbsorption(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
		if (potionID == Potion.field_76444_x.id/*absorption*/ && !entity.worldObj.isRemote && entity.getAbsorptionAmount() <= 0) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "onUpdate", at = @At("RETURN"), cancellable = true)
	private void etfuturum$bringBackWeaker(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
		//The client is told by the server
		if (etfuturum$hidden == null || entity.worldObj.isRemote) {
			return;
		}
		for (PotionEffect effect = etfuturum$hidden; effect != null; effect = ((ILayeredEffect) effect).etfuturum$getHidden()) {
			((PotionEffectAccessor) effect).etfuturum$setDuration(effect.getDuration() - 1);
		}
		if (duration > 0 || cir.getReturnValueZ()) {
			return;
		}
		float absorption = entity.getAbsorptionAmount();
		PotionEffect weaker = etfuturum$hidden;
		duration = weaker.getDuration();
		amplifier = weaker.getAmplifier();
		isAmbient = weaker.getIsAmbient();
		etfuturum$hidden = ((ILayeredEffect) weaker).etfuturum$getHidden();
		if (duration <= 0) {
			return;
		}
		((EntityLivingBaseAccessor) entity).etfuturum$onChangedPotionEffect((PotionEffect) (Object) this, true);
		if (potionID == Potion.field_76444_x.id) {
			entity.setAbsorptionAmount(Math.min(absorption, ETFUTURUM$ABSORPTION_PER_LEVEL * (amplifier + 1)));
		}
		cir.setReturnValue(true);
	}

	//EndlessIDs replaces both of these from their start, so what they return can't be caught from inside
	@WrapMethod(method = "writeCustomPotionEffectToNBT")
	private NBTTagCompound etfuturum$writeHidden(NBTTagCompound tag, Operation<NBTTagCompound> original) {
		NBTTagCompound written = original.call(tag);
		if (etfuturum$hidden != null) {
			written.setTag(ETFUTURUM$HIDDEN_TAG, etfuturum$hidden.writeCustomPotionEffectToNBT(new NBTTagCompound()));
		}
		return written;
	}

	@WrapMethod(method = "readCustomPotionEffectFromNBT")
	private static PotionEffect etfuturum$readHidden(NBTTagCompound tag, Operation<PotionEffect> original) {
		PotionEffect effect = original.call(tag);
		if (effect != null && tag.hasKey(ETFUTURUM$HIDDEN_TAG)) {
			((ILayeredEffect) effect).etfuturum$setHidden(PotionEffect.readCustomPotionEffectFromNBT(tag.getCompoundTag(ETFUTURUM$HIDDEN_TAG)));
		}
		return effect;
	}
}
