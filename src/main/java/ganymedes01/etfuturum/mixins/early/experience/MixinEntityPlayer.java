package ganymedes01.etfuturum.mixins.early.experience;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.core.utils.ExperienceLevels;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {

	@Shadow
	public int experienceLevel;

	/**
	 * The first levels are easier to get, and the high ones are harder.
	 */
	@ModifyReturnValue(method = "xpBarCap", at = @At("RETURN"))
	private int etfuturum$getModernCap(int original) {
		return ExperienceLevels.isModern() ? ExperienceLevels.getCost(experienceLevel) : original;
	}
}
