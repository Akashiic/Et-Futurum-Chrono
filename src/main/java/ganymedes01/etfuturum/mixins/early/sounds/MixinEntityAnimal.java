package ganymedes01.etfuturum.mixins.early.sounds;

import ganymedes01.etfuturum.core.handlers.MobSoundHandler;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAnimal.class)
public class MixinEntityAnimal {

	/**
	 * MCP name: {@code setInLove}
	 */
	@Inject(method = "func_146082_f", at = @At("TAIL"))
	private void playEatSound(EntityPlayer player, CallbackInfo ci) {
		MobSoundHandler.playEatSound((EntityAnimal) (Object) this);
	}
}
