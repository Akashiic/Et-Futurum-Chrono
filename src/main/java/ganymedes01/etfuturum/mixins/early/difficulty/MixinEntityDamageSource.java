package ganymedes01.etfuturum.mixins.early.difficulty;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * What a mob shoots or throws depends on the difficulty like its other hits.
 */
@Mixin(EntityDamageSource.class)
public class MixinEntityDamageSource {

	@ModifyReturnValue(method = "isDifficultyScaled", at = @At("RETURN"))
	private boolean scaleProjectilesOfMobs(boolean isScaled) {
		Entity attacker = ((DamageSource) (Object) this).getEntity();
		return isScaled || attacker instanceof EntityLivingBase && !(attacker instanceof EntityPlayer);
	}
}
