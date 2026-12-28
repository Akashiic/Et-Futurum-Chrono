package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.sound.CurrentMusic;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.client.audio.SoundPoolEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundManager.class)
public class MixinSoundManager {

	@Inject(method = "playSound", at = @At(value = "INVOKE", target = "play(Ljava/lang/String;)V", remap = false), require = 0)
	private void findMusic(CallbackInfo ci, @Local(argsOnly = true) ISound sound, @Local SoundPoolEntry entry) {
		CurrentMusic.onSoundStarted(sound, entry.getSoundPoolEntryLocation());
	}
}
