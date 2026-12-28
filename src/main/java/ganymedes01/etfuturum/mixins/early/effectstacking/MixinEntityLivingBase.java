package ganymedes01.etfuturum.mixins.early.effectstacking;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The game takes the bonus of an effect away before it adds the new one, and health above the old maximum was lost in between.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

	@Shadow
	public abstract float getHealth();

	@Shadow
	public abstract float getMaxHealth();

	@Shadow
	public abstract void setHealth(float health);

	@WrapMethod(method = "onChangedPotionEffect")
	private void etfuturum$keepHealth(PotionEffect effect, boolean updateAttributes, Operation<Void> original) {
		float health = getHealth();
		original.call(effect, updateAttributes);
		if (updateAttributes && effect.getPotionID() == Potion.field_76434_w.id/*health boost*/ && health > getHealth()) {
			setHealth(Math.min(health, getMaxHealth()));
		}
	}
}
