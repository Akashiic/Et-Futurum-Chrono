package ganymedes01.etfuturum.mixins.early.effectstacking;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityLivingBase.class)
public interface EntityLivingBaseAccessor {

	@Invoker("onChangedPotionEffect")
	void etfuturum$onChangedPotionEffect(PotionEffect effect, boolean updateAttributes);
}
